import Fastify, { type FastifyRequest } from "fastify";
import cors from "@fastify/cors";
import rateLimit from "@fastify/rate-limit";
import { Pool } from "pg";
import argon2 from "argon2";
import { OAuth2Client } from "google-auth-library";
import { createRemoteJWKSet, jwtVerify, SignJWT } from "jose";
import { createHash, randomBytes, randomInt, randomUUID } from "node:crypto";
import { z } from "zod";

const env = (name: string, fallback = "") => process.env[name] ?? fallback;
const pool = new Pool({ connectionString: env("DATABASE_URL") });
const jwtSecret = new TextEncoder().encode(env("JWT_SECRET"));
if (jwtSecret.length < 32) throw new Error("JWT_SECRET must contain at least 32 bytes");
const accessTtl = Number(env("ACCESS_TOKEN_TTL_SECONDS", "900"));
const refreshDays = Number(env("REFRESH_TOKEN_TTL_DAYS", "30"));
const googleClient = new OAuth2Client();
const telegramJwks = createRemoteJWKSet(new URL("https://oauth.telegram.org/.well-known/jwks.json"));

type UserRow = {
  id: string;
  chirp_number: string;
  email: string | null;
  display_name: string;
  avatar_url: string | null;
};

type IdentityProfile = {
  provider: "google" | "facebook" | "telegram";
  subject: string;
  email?: string | null;
  emailVerified?: boolean;
  displayName: string;
  avatarUrl?: string | null;
};

const app = Fastify({ logger: true, trustProxy: true });
const origins = env("CORS_ORIGINS").split(",").map(v => v.trim()).filter(Boolean);
await app.register(cors, { origin: origins.length ? origins : false });
await app.register(rateLimit, { max: 12, timeWindow: "1 minute" });

function hashToken(value: string): string {
  return createHash("sha256").update(value).digest("hex");
}

function newRefreshToken(): string {
  return randomBytes(48).toString("base64url");
}

function newChirpNumber(): string {
  return `CH${randomInt(10_000_000, 99_999_999)}`;
}

async function issueSession(user: UserRow) {
  const sessionId = randomUUID();
  const refreshToken = newRefreshToken();
  const expiresAt = new Date(Date.now() + refreshDays * 24 * 60 * 60 * 1000);
  await pool.query(
    "INSERT INTO auth_sessions (id,user_id,refresh_token_hash,expires_at) VALUES ($1,$2,$3,$4)",
    [sessionId, user.id, hashToken(refreshToken), expiresAt]
  );
  const accessToken = await new SignJWT({ sid: sessionId, chirpNumber: user.chirp_number })
    .setProtectedHeader({ alg: "HS256" })
    .setSubject(user.id)
    .setIssuer("chirp-auth")
    .setAudience("chirp-android")
    .setIssuedAt()
    .setExpirationTime(`${accessTtl}s`)
    .sign(jwtSecret);
  return {
    accessToken,
    refreshToken,
    expiresIn: accessTtl,
    user: {
      id: user.id,
      chirpNumber: user.chirp_number,
      email: user.email,
      displayName: user.display_name,
      avatarUrl: user.avatar_url
    }
  };
}

async function createAccount(
  displayName: string,
  email: string | null,
  passwordHash: string | null,
  emailVerified = false
): Promise<UserRow> {
  for (let attempt = 0; attempt < 4; attempt++) {
    try {
      const result = await pool.query<UserRow>(
        `INSERT INTO users (chirp_number,email,email_verified,display_name,password_hash)
         VALUES ($1,$2,$3,$4,$5)
         RETURNING id,chirp_number,email,display_name,avatar_url`,
        [newChirpNumber(), email, emailVerified, displayName, passwordHash]
      );
      return result.rows[0];
    } catch (error: any) {
      if (error?.code === "23505" && error?.constraint === "users_email_lower_unique") throw error;
      if (error?.code === "23505" && attempt < 3) continue;
      throw error;
    }
  }
  throw new Error("Unable to allocate a unique CHIRP Number");
}

async function resolveSocialIdentity(profile: IdentityProfile): Promise<UserRow> {
  const existing = await pool.query<UserRow>(
    `SELECT u.id,u.chirp_number,u.email,u.display_name,u.avatar_url
     FROM auth_identities i JOIN users u ON u.id=i.user_id
     WHERE i.provider=$1 AND i.provider_subject=$2`,
    [profile.provider, profile.subject]
  );
  if (existing.rowCount) return existing.rows[0];

  if (profile.email) {
    const emailMatch = await pool.query(
      "SELECT id FROM users WHERE LOWER(email)=LOWER($1) LIMIT 1",
      [profile.email]
    );
    if (emailMatch.rowCount) {
      const error: any = new Error("This email already belongs to a CHIRP account. Sign in to that account and link this provider from Security settings.");
      error.statusCode = 409;
      error.code = "ACCOUNT_LINK_REQUIRED";
      throw error;
    }
  }

  const client = await pool.connect();
  try {
    await client.query("BEGIN");
    const inserted = await client.query<UserRow>(
      `INSERT INTO users (chirp_number,email,email_verified,display_name,avatar_url)
       VALUES ($1,$2,$3,$4,$5)
       RETURNING id,chirp_number,email,display_name,avatar_url`,
      [newChirpNumber(), profile.email ?? null, Boolean(profile.email && profile.emailVerified), profile.displayName || "CHIRP Member", profile.avatarUrl ?? null]
    );
    const user = inserted.rows[0];
    await client.query(
      "INSERT INTO auth_identities (user_id,provider,provider_subject,provider_email) VALUES ($1,$2,$3,$4)",
      [user.id, profile.provider, profile.subject, profile.email ?? null]
    );
    await client.query("COMMIT");
    return user;
  } catch (error) {
    await client.query("ROLLBACK");
    throw error;
  } finally {
    client.release();
  }
}

async function authenticatedUser(request: FastifyRequest): Promise<{ userId: string; sessionId: string }> {
  const header = request.headers.authorization ?? "";
  const token = header.startsWith("Bearer ") ? header.slice(7) : "";
  if (!token) throw Object.assign(new Error("Authentication required"), { statusCode: 401 });
  const { payload } = await jwtVerify(token, jwtSecret, {
    issuer: "chirp-auth",
    audience: "chirp-android"
  });
  if (!payload.sub || typeof payload.sid !== "string") {
    throw Object.assign(new Error("Invalid session token"), { statusCode: 401 });
  }
  const session = await pool.query(
    "SELECT id FROM auth_sessions WHERE id=$1 AND user_id=$2 AND revoked_at IS NULL AND expires_at>NOW()",
    [payload.sid, payload.sub]
  );
  if (!session.rowCount) throw Object.assign(new Error("Session has expired or been revoked"), { statusCode: 401 });
  return { userId: payload.sub, sessionId: payload.sid };
}

const credentialsSchema = z.object({
  email: z.string().email().max(254),
  password: z.string().min(12).max(128)
});
const registerSchema = credentialsSchema.extend({
  displayName: z.string().trim().min(2).max(60)
});

app.get("/health", async () => ({ status: "ok", service: "chirp-auth-api" }));

app.post("/v1/auth/register", async (request, reply) => {
  const parsed = registerSchema.safeParse(request.body);
  if (!parsed.success) return reply.code(400).send({ error: "INVALID_INPUT", details: parsed.error.flatten() });
  const email = parsed.data.email.trim().toLowerCase();
  const passwordHash = await argon2.hash(parsed.data.password, { type: argon2.argon2id });
  try {
    const user = await createAccount(parsed.data.displayName, email, passwordHash);
    return reply.code(201).send(await issueSession(user));
  } catch (error: any) {
    if (error?.code === "23505") return reply.code(409).send({ error: "EMAIL_ALREADY_REGISTERED" });
    throw error;
  }
});

app.post("/v1/auth/login", async (request, reply) => {
  const parsed = credentialsSchema.safeParse(request.body);
  if (!parsed.success) return reply.code(400).send({ error: "INVALID_INPUT" });
  const result = await pool.query<UserRow & { password_hash: string | null }>(
    `SELECT id,chirp_number,email,display_name,avatar_url,password_hash
     FROM users WHERE LOWER(email)=LOWER($1) LIMIT 1`,
    [parsed.data.email.trim()]
  );
  const user = result.rows[0];
  if (!user?.password_hash || !(await argon2.verify(user.password_hash, parsed.data.password))) {
    return reply.code(401).send({ error: "INVALID_CREDENTIALS" });
  }
  return reply.send(await issueSession(user));
});

app.post("/v1/auth/google", async (request, reply) => {
  const body = z.object({ idToken: z.string().min(20), nonce: z.string().min(16) }).safeParse(request.body);
  if (!body.success || !env("GOOGLE_CLIENT_ID")) return reply.code(503).send({ error: "GOOGLE_AUTH_NOT_CONFIGURED" });
  const ticket = await googleClient.verifyIdToken({ idToken: body.data.idToken, audience: env("GOOGLE_CLIENT_ID") });
  const payload = ticket.getPayload();
  if (!payload?.sub || !payload.email || payload.email_verified !== true || payload.nonce !== body.data.nonce) {
    return reply.code(401).send({ error: "GOOGLE_ID_TOKEN_INVALID" });
  }
  const user = await resolveSocialIdentity({
    provider: "google",
    subject: payload.sub,
    email: payload.email,
    emailVerified: true,
    displayName: payload.name ?? payload.email,
    avatarUrl: payload.picture
  });
  return reply.send(await issueSession(user));
});

app.post("/v1/auth/facebook", async (request, reply) => {
  const body = z.object({ accessToken: z.string().min(20) }).safeParse(request.body);
  if (!body.success || !env("FACEBOOK_APP_ID") || !env("FACEBOOK_APP_SECRET")) {
    return reply.code(503).send({ error: "FACEBOOK_AUTH_NOT_CONFIGURED" });
  }
  const appToken = `${env("FACEBOOK_APP_ID")}|${env("FACEBOOK_APP_SECRET")}`;
  const debugUrl = new URL("https://graph.facebook.com/debug_token");
  debugUrl.searchParams.set("input_token", body.data.accessToken);
  debugUrl.searchParams.set("access_token", appToken);
  const debugResponse = await fetch(debugUrl);
  if (!debugResponse.ok) return reply.code(401).send({ error: "FACEBOOK_TOKEN_INVALID" });
  const debug = await debugResponse.json() as { data?: { app_id?: string; is_valid?: boolean; user_id?: string } };
  if (!debug.data?.is_valid || debug.data.app_id !== env("FACEBOOK_APP_ID") || !debug.data.user_id) {
    return reply.code(401).send({ error: "FACEBOOK_TOKEN_INVALID" });
  }
  const profileUrl = new URL("https://graph.facebook.com/me");
  profileUrl.searchParams.set("fields", "id,name,email,picture.type(large)");
  profileUrl.searchParams.set("access_token", body.data.accessToken);
  const profileResponse = await fetch(profileUrl);
  if (!profileResponse.ok) return reply.code(401).send({ error: "FACEBOOK_PROFILE_UNAVAILABLE" });
  const profile = await profileResponse.json() as { id?: string; name?: string; email?: string; picture?: { data?: { url?: string } } };
  if (!profile.id || profile.id !== debug.data.user_id) return reply.code(401).send({ error: "FACEBOOK_SUBJECT_MISMATCH" });
  const user = await resolveSocialIdentity({
    provider: "facebook",
    subject: profile.id,
    email: profile.email ?? null,
    emailVerified: false,
    displayName: profile.name ?? "CHIRP Member",
    avatarUrl: profile.picture?.data?.url ?? null
  });
  return reply.send(await issueSession(user));
});

app.post("/v1/auth/telegram/exchange", async (request, reply) => {
  const body = z.object({
    code: z.string().min(8),
    codeVerifier: z.string().min(43).max(128),
    nonce: z.string().min(16),
    redirectUri: z.string().url()
  }).safeParse(request.body);
  if (!body.success || !env("TELEGRAM_CLIENT_ID") || !env("TELEGRAM_CLIENT_SECRET") || !env("TELEGRAM_REDIRECT_URI")) {
    return reply.code(503).send({ error: "TELEGRAM_AUTH_NOT_CONFIGURED" });
  }
  if (body.data.redirectUri !== env("TELEGRAM_REDIRECT_URI")) {
    return reply.code(400).send({ error: "TELEGRAM_REDIRECT_URI_MISMATCH" });
  }
  const form = new URLSearchParams({
    grant_type: "authorization_code",
    code: body.data.code,
    redirect_uri: body.data.redirectUri,
    client_id: env("TELEGRAM_CLIENT_ID"),
    code_verifier: body.data.codeVerifier
  });
  const credentials = Buffer.from(`${env("TELEGRAM_CLIENT_ID")}:${env("TELEGRAM_CLIENT_SECRET")}`).toString("base64");
  const tokenResponse = await fetch("https://oauth.telegram.org/token", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      "Authorization": `Basic ${credentials}`
    },
    body: form
  });
  if (!tokenResponse.ok) return reply.code(401).send({ error: "TELEGRAM_CODE_EXCHANGE_FAILED" });
  const tokens = await tokenResponse.json() as { id_token?: string };
  if (!tokens.id_token) return reply.code(401).send({ error: "TELEGRAM_ID_TOKEN_MISSING" });
  const { payload } = await jwtVerify(tokens.id_token, telegramJwks, {
    issuer: "https://oauth.telegram.org",
    audience: env("TELEGRAM_CLIENT_ID")
  });
  if (typeof payload.sub !== "string" || payload.nonce !== body.data.nonce) {
    return reply.code(401).send({ error: "TELEGRAM_ID_TOKEN_INVALID" });
  }
  const user = await resolveSocialIdentity({
    provider: "telegram",
    subject: payload.sub,
    email: null,
    displayName: typeof payload.name === "string" ? payload.name : (typeof payload.preferred_username === "string" ? payload.preferred_username : "CHIRP Member"),
    avatarUrl: typeof payload.picture === "string" ? payload.picture : null
  });
  return reply.send(await issueSession(user));
});

app.post("/v1/auth/telegram", async (request, reply) => {
  const body = z.object({ idToken: z.string().min(20) }).safeParse(request.body);
  if (!body.success || !env("TELEGRAM_CLIENT_ID")) return reply.code(503).send({ error: "TELEGRAM_AUTH_NOT_CONFIGURED" });
  const { payload } = await jwtVerify(body.data.idToken, telegramJwks, {
    issuer: "https://oauth.telegram.org",
    audience: env("TELEGRAM_CLIENT_ID")
  });
  const subject = typeof payload.sub === "string" ? payload.sub : "";
  if (!subject) return reply.code(401).send({ error: "TELEGRAM_ID_TOKEN_INVALID" });
  const user = await resolveSocialIdentity({
    provider: "telegram",
    subject,
    email: null,
    displayName: typeof payload.name === "string" ? payload.name : (typeof payload.preferred_username === "string" ? payload.preferred_username : "CHIRP Member"),
    avatarUrl: typeof payload.picture === "string" ? payload.picture : null
  });
  return reply.send(await issueSession(user));
});

app.post("/v1/auth/refresh", async (request, reply) => {
  const body = z.object({ refreshToken: z.string().min(40) }).safeParse(request.body);
  if (!body.success) return reply.code(400).send({ error: "INVALID_INPUT" });
  const oldHash = hashToken(body.data.refreshToken);
  const client = await pool.connect();
  try {
    await client.query("BEGIN");
    const result = await client.query<{ id: string; user_id: string }>(
      `SELECT id,user_id FROM auth_sessions
       WHERE refresh_token_hash=$1 AND revoked_at IS NULL AND expires_at>NOW()
       FOR UPDATE`,
      [oldHash]
    );
    if (!result.rowCount) {
      await client.query("ROLLBACK");
      return reply.code(401).send({ error: "REFRESH_TOKEN_INVALID" });
    }
    const current = result.rows[0];
    const nextRefresh = newRefreshToken();
    const nextHash = hashToken(nextRefresh);
    const nextExpiry = new Date(Date.now() + refreshDays * 24 * 60 * 60 * 1000);
    await client.query(
      "UPDATE auth_sessions SET refresh_token_hash=$1,expires_at=$2 WHERE id=$3",
      [nextHash, nextExpiry, current.id]
    );
    const userResult = await client.query<UserRow>(
      "SELECT id,chirp_number,email,display_name,avatar_url FROM users WHERE id=$1",
      [current.user_id]
    );
    await client.query("COMMIT");
    const user = userResult.rows[0];
    const accessToken = await new SignJWT({ sid: current.id, chirpNumber: user.chirp_number })
      .setProtectedHeader({ alg: "HS256" }).setSubject(user.id).setIssuer("chirp-auth")
      .setAudience("chirp-android").setIssuedAt().setExpirationTime(`${accessTtl}s`).sign(jwtSecret);
    return reply.send({
      accessToken, refreshToken: nextRefresh, expiresIn: accessTtl,
      user: { id: user.id, chirpNumber: user.chirp_number, email: user.email, displayName: user.display_name, avatarUrl: user.avatar_url }
    });
  } catch (error) {
    await client.query("ROLLBACK");
    throw error;
  } finally {
    client.release();
  }
});

app.post("/v1/auth/logout", async (request, reply) => {
  const body = z.object({ refreshToken: z.string().min(40) }).safeParse(request.body);
  if (!body.success) return reply.code(400).send({ error: "INVALID_INPUT" });
  await pool.query(
    "UPDATE auth_sessions SET revoked_at=NOW() WHERE refresh_token_hash=$1 AND revoked_at IS NULL",
    [hashToken(body.data.refreshToken)]
  );
  return reply.code(204).send();
});

app.get("/v1/auth/me", async (request, reply) => {
  const session = await authenticatedUser(request);
  const result = await pool.query<UserRow>(
    "SELECT id,chirp_number,email,display_name,avatar_url FROM users WHERE id=$1",
    [session.userId]
  );
  if (!result.rowCount) return reply.code(404).send({ error: "USER_NOT_FOUND" });
  const user = result.rows[0];
  return reply.send({ id: user.id, chirpNumber: user.chirp_number, email: user.email, displayName: user.display_name, avatarUrl: user.avatar_url });
});

app.setErrorHandler((error: any, _request, reply) => {
  app.log.error(error);
  const status = Number(error.statusCode) || 500;
  reply.code(status).send({ error: error.code ?? "INTERNAL_ERROR", message: status >= 500 ? "An unexpected server error occurred." : error.message });
});

const port = Number(env("PORT", "8080"));
await app.listen({ host: env("HOST", "0.0.0.0"), port });
