# CHIRP Technical Architecture

**Status:** Proposed baseline; validate dependencies, licenses and capabilities before implementation.

## Principles
- Separate control plane from media plane.
- Keep identity, authorization, channel policy and billing in CHIRP backend services.
- Use a proven WebRTC media stack rather than writing a media server.
- Keep PTT floor ownership authoritative and atomic.
- Build modular native Kotlin features.
- Treat encryption, key management and membership changes as first-class architecture concerns.

## System context
Android clients connect to the CHIRP API and WebSocket signaling service. The API validates identity and authorization, reads durable state from PostgreSQL, and uses Redis for ephemeral presence and coordination. Signaling coordinates session setup and PTT events. Clients establish WebRTC media paths through ICE/TURN to an SFU. The SFU routes media; it is not the authority for CHIRP membership or speaking permissions.

## Android
Baseline: Kotlin, Jetpack Compose, Gradle Kotlin DSL, Coroutines/Flow, AndroidX, WebRTC SDK selected after compatibility testing, Android Keystore and a supported push provider.

Suggested modules:
- app: application composition and navigation.
- core:common: shared types/utilities.
- core:design: tokens/components/themes.
- core:network: API and WebSocket clients.
- core:database: local persistence/cache.
- core:security: secure storage and crypto integration.
- core:audio: audio routing and media lifecycle.
- feature:auth, home, contacts, channels, parties, communication and profile.

Model PTT as an explicit state machine. Do not scatter microphone start/stop calls across UI composables.

## Backend
TypeScript/Node.js is the proposed baseline. Start with a modular service boundary rather than premature microservices.

Domains: authentication/sessions; users/contacts; channels/memberships; parties/invitations; signaling/sessions; transmission arbitration; subscriptions/entitlements; notifications; moderation/audit.

PostgreSQL is the durable source of truth. Redis supports ephemeral presence, rate limits, distributed coordination and short-lived transmission leases. Redis must not become the only record of durable membership or billing state.

## Media and signaling
Proposed baseline: WebRTC with an SFU such as LiveKit, pending validation of exact SDK/server versions, self-hosting, licensing and E2EE integration. Use WebSocket signaling, ICE connectivity, TURN fallback, Opus as the initial voice codec candidate, and short-lived media credentials issued only after backend authorization.

WebRTC transport encryption to an SFU is not automatically end-to-end encryption. Private E2EE requires a separate media-frame encryption and key-management design.

## PTT floor control
The backend is authoritative. A client requests the floor with a unique request ID. The server atomically grants a short-lived lease, rejects competing requests or applies a documented queue/priority policy, and publishes state changes.

Lease requirements: atomic acquisition, unique owner/session binding, expiration/renewal, explicit release, disconnect cleanup, idempotent requests, auditable moderator override and protection against stale clients releasing another user's lease.

A Redis atomic operation or Lua script can coordinate leases. Persist necessary audit events in PostgreSQL.

## Data model
Core entities: User, Device, Session, Contact, ContactRequest, Block, Channel, ChannelMembership, ChannelRole, Party, PartyMembership, Invitation, CommunicationSession, TransmissionLease, Message, Subscription, Entitlement, ModerationReport and AuditEvent.

Use stable IDs, timestamps, foreign keys and explicit lifecycle states. Minimize personal data.

## API boundaries
Initial REST groups: /auth, /users, /contacts, /channels, /parties, /sessions, /transmissions, /invitations, /messages, /subscriptions, /notifications and /admin.

Realtime events: presence.updated; channel.joined/channel.left; party.invited; transmission.requested/granted/denied/started/ended; speaker.changed; session.disconnected.

All payloads require schema validation, authenticated identity, authorization and replay/idempotency consideration.

## Android background lifecycle
Background receive and active microphone transmission are distinct capabilities. Implement required foreground-service types, runtime permissions and visible notifications for supported Android versions. Follow current Android restrictions for microphone foreground services, background starts and boot behavior. Do not promise always-on reception where OS/device policy prevents it. Push notifications wake or inform the client; they do not carry live audio.

## Deployment topology
Initial self-hosted topology: TLS reverse proxy, API/signaling, PostgreSQL, Redis, SFU, TURN, metrics/logging and scheduled backups. Scale API and media independently. Media bandwidth, TURN relay ratio, concurrent rooms and geographic distribution drive cost.

## Architecture decision records
Create an ADR before locking: SFU choice; E2EE media protocol and key management; group key management and membership-change behavior; identity provider/account recovery; subscription verification; push provider/background strategy; data retention and moderation evidence. Record alternatives, security, cost, licensing and operational burden.
