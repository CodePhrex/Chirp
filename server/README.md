# CHIRP Authentication API

Initial TypeScript/Fastify authentication service for the CHIRP Android client.

## Implemented API foundation

- Email/password registration and login using Argon2id password hashes.
- Google ID-token verification on the server.
- Facebook access-token validation against Meta's token-debugging endpoint and Graph API.
- Telegram OpenID Connect ID-token signature/issuer/audience/expiry validation.
- Stable provider subject IDs; no automatic account merge based only on matching email.
- CHIRP Number assignment on account creation.
- Short-lived access JWTs and rotating opaque refresh tokens stored only as SHA-256 hashes.
- Session revocation and rate limiting.

## Setup

1. Install Node.js 22+ and PostgreSQL 16+.
2. Create a database and apply `migrations/001_auth.sql`.
3. Copy `.env.example` to `.env` and configure secrets/provider IDs.
4. Run `npm install`, `npm run typecheck`, then `npm run dev`.
5. Configure HTTPS and provider redirect/client settings before exposing the API.

Never commit `.env`, OAuth client secrets, signing secrets or service credentials.

## Routes

- `GET /health`
- `POST /v1/auth/register`
- `POST /v1/auth/login`
- `POST /v1/auth/google` — verified Google ID token
- `POST /v1/auth/facebook` — Facebook user access token, verified server-side
- `POST /v1/auth/telegram/exchange` — Telegram Authorization Code + PKCE exchange and ID-token verification
- `POST /v1/auth/telegram` — direct Telegram OIDC ID-token validation
- `POST /v1/auth/refresh` — refresh-token rotation
- `POST /v1/auth/logout` — revoke refresh session

## Provider setup still required

- Google: configure the Android Credential Manager flow with the server/web OAuth client ID. Send the returned ID token to this API; never trust a client-supplied Google user ID.
- Facebook: configure the Meta app ID, app secret and Android package/key hashes; send the SDK access token to this API for server validation.
- Telegram: create a bot with @BotFather, configure the Telegram Login OIDC client ID/secret and allowed redirect URI, then complete Authorization Code + PKCE and validate the returned ID token here.

Provider secrets remain server-side. A provider email matching an existing account does not silently link accounts; explicit authenticated linking/recovery is a separate flow.

## Not yet release complete

Email verification, password reset/recovery, explicit provider link/unlink endpoints, account deletion, device management, fraud controls and production deployment/monitoring remain required. Do not market this as production-ready until those are implemented and security-tested.
