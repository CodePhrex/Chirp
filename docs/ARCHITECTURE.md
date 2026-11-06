# CHIRP Technical Architecture

**Status:** Proposed baseline; validate dependencies, licenses and capabilities before implementation.

## Principles
- Separate control plane from media plane.
- Keep identity, authorization, channel policy and billing in CHIRP backend services.
- Use a proven WebRTC media stack rather than writing a media server.
- Keep PTT floor ownership authoritative and atomic.
- Build modular native Kotlin features.
- Treat encryption, key management and membership changes as first-class architecture concerns.
- Keep visual communication state declarative and separate from audio/media business logic.

## System context
Android clients connect to the CHIRP API and WebSocket signaling service. The API validates identity and authorization, reads durable state from PostgreSQL, and uses Redis for ephemeral presence and coordination. Signaling coordinates session setup and PTT events. Clients establish WebRTC media paths through ICE/TURN to an SFU. The SFU routes media; it is not the authority for CHIRP membership or speaking permissions.

## Android
Baseline: Kotlin, Jetpack Compose, Gradle Kotlin DSL, Coroutines/Flow, AndroidX, WebRTC SDK selected after compatibility testing, Android Keystore and a supported push provider.

Suggested modules:
- app: application composition and navigation.
- core:common: shared types/utilities.
- core:design: tokens/components/themes, including the CHIRP Orb visual component.
- core:network: API and WebSocket clients.
- core:database: local persistence/cache.
- core:security: secure storage and crypto integration.
- core:audio: audio routing and media lifecycle.
- feature:auth, home, contacts, channels, parties, communication and profile.

Model PTT as an explicit state machine. Do not scatter microphone start/stop calls across UI composables.

### CHIRP Orb presentation architecture
The CHIRP Orb is an in-app Jetpack Compose presentation component and notification prompter. It is driven by an explicit UI state model exposed by a lifecycle-aware state holder (for example, ViewModel + StateFlow).

The state holder maps application events to presentation states such as IDLE, CONNECTING, LISTENING, RECEIVING, REQUESTING_FLOOR, TRANSMITTING, BUSY, NOTIFICATION, ERROR and PRIVATE_CONTEXT. The composable renders state and emits user intents only. It must not own microphone capture, WebRTC, signaling, notification delivery or PTT-floor business logic.

The UI model may include the current state, concise prompt, optional destination/action, privacy-context indicator, accessibility label/state description and reduced-motion/visibility flags. The UI must not infer TRANSMITTING from a button press: that state requires authoritative floor grant and confirmation that the local media pipeline is actively transmitting.

Use Compose animation primitives first; use Canvas only for effects that need custom rendering. Pause or reduce decorative animation when the surface is not visible or reduced motion is enabled. Animation must never delay microphone stop, PTT release or leave-session actions.

TalkBack semantics announce meaningful state transitions once, not animation frames. Every state must also have a text/icon equivalent; color and motion alone are insufficient. The orb is not the sole access path for critical actions.

The first release places the orb inside Home and active communication screens. Background alerts use Android notification channels and compliant foreground-service notifications. A floating orb over other apps is out of scope unless separately approved and reviewed for Android system-bubble/overlay permissions and privacy implications.

See [ORB_EXPERIENCE.md](ORB_EXPERIENCE.md) for the visual state contract, notification behavior and acceptance criteria.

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
Create an ADR before locking: SFU choice; E2EE media protocol and key management; group key management and membership-change behavior; identity provider/account recovery; subscription verification; push provider/background strategy; data retention and moderation evidence.
