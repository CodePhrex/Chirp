# CHIRP Security and Privacy Requirements

**Status:** Requirements baseline; not a security certification.

## Objectives
- Only authenticated users access protected functions.
- Only authorized channel/party members receive protected media.
- Only the current floor holder transmits under channel policy.
- Private voice is described as end-to-end encrypted only after complete media/key implementation and review.
- Credentials and device secrets are protected at rest.
- Abuse, account compromise and membership revocation have defined response paths.

## Threat model
Consider malicious/compromised users, stolen devices, hijacked sessions, unauthorized channel access, replay/spoofing, SFU/TURN/backend compromise, malicious insiders, leaked invitations, denial of service, PTT flooding, dependency compromise and exposed deployment secrets.

E2EE cannot prevent a participant from recording audio externally or sharing what they hear.

## Transport and media encryption
- Use TLS for API and signaling.
- Use WebRTC secure transport (DTLS-SRTP) for media transport.
- Do not equate SFU transport encryption with E2EE.
- For E2EE, encrypt media at sender and decrypt only at authorized receiving clients using a reviewed media-frame encryption design, such as a compatible SFrame implementation.
- Authenticate key establishment and bind keys to verified identities/devices.
- Use established cryptographic libraries and protocols; never invent a cipher or key exchange.
- Evaluate MLS or another established group key-management protocol, subject to media-stack compatibility.

Before an E2EE release, verify that the SFU cannot access media plaintext or participant media keys, including through forwarding, recording, diagnostics and error handling.

## Key lifecycle
Specify and test device enrollment and identity verification; direct-session key establishment; group creation/member addition; member removal and key rotation; device revocation; reinstall/account recovery; multi-device identity; backup/export policy; forward secrecy and post-compromise recovery.

A removed member must not receive future group media keys. Define and disclose whether past messages/media remain accessible.

## Authentication and authorization
- Hash passwords with a current password-hashing scheme and safe parameters.
- Use short-lived access tokens and securely rotated refresh sessions.
- Support device/session revocation.
- Apply least privilege and role-based access control.
- Enforce channel/party membership server-side for every join and media-token issuance.
- Use short-lived, narrowly scoped media credentials.
- Rate-limit authentication, invitations, contact requests and transmission requests.
- Never trust client-supplied roles, subscription tier or membership claims.

## Android security
Use Android Keystore-backed storage for device secrets. Do not log tokens, keys, message contents or private audio metadata. Request microphone permission only when needed and explain why. Make active microphone use visible and user-controlled. Stop capture on release, session end, permission loss and lifecycle failure. Protect exported components and deep links.

## Privacy and data minimization
No automatic voice recording by default. Collect only necessary account, device, session and moderation data. Define retention for presence, logs, messages, reports and audit events. Provide presence privacy, discoverability controls and account deletion. Document metadata visible to the service even when audio is E2EE. Obtain explicit consent for optional location sharing or recording.

## Moderation
Provide block/report, member removal, invitation revocation, rate limits, audited moderator actions, escalation/appeal procedures, channel rules and an abuse-reporting policy. Do not silently record conversations for moderation.

## Secure operations
Keep secrets out of source control and build logs. Separate development/staging/production credentials. Patch dependencies and base images. Restrict database and Redis access. Encrypt backups and test restoration. Monitor authentication abuse, signaling anomalies and resource exhaustion. Document incident response and key-compromise procedures.

## Release security gates
Do not claim production E2EE until the protocol is documented; membership changes rotate/restrict keys correctly; unauthorized media subscription tests pass; SFU/backend plaintext access is evaluated; device revocation and recovery are tested; independent security review is completed; and user-facing claims are accurate.


## Authentication implementation notes

The initial API uses Argon2id for password hashing, HTTPS-required deployment, short-lived signed access tokens, rotating opaque refresh tokens stored as SHA-256 hashes, server-side provider token validation and provider-subject uniqueness. Google ID tokens must be verified for signature, issuer, audience and expiry. Facebook access tokens must be validated against the configured Meta app before accepting the Graph API subject. Telegram ID tokens must be validated against Telegram's published JWKS with issuer, audience and expiry checks.

Never silently merge an OAuth identity because its email matches an existing CHIRP account. Require an authenticated explicit link flow or account-recovery procedure. Provider secrets remain server-side; mobile builds contain public client IDs only. Telegram Login uses Authorization Code + PKCE when using the OIDC browser flow. Do not use Telegram's general MTProto account-login API as a third-party app sign-in shortcut.

Outstanding release gates: email verification and recovery; explicit provider link/unlink with reauthentication; CSRF/state/nonce/PKCE validation for browser handoffs; refresh-token replay detection and session-family revocation; device/session management; deletion; provider configuration review; dependency and penetration testing; abuse/rate-limit monitoring.
