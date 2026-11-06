# CHIRP

**Instant communication. Your people. Your channels.**

CHIRP is an Android-first, internet-connected push-to-talk platform designed for fast, simple and secure voice communication. Users can communicate one-to-one, join public channels, create private channels and host invitation-only parties.

> Product name: **CHIRP**  
> GitHub repository: **CodePhrex/Chirp**  
> Initial platform: **Android**  
> Business model: **Subscription**  
> Audience: **Public**

## Product direction

- Premium, modern and easy-to-navigate Android experience.
- Hold-to-talk voice communication with clear transmission and speaker states.
- Signature animated **CHIRP Orb** as the visual communication display and notification prompter.
- Direct one-to-one communication, public/private channels and private parties.
- Server-authoritative push-to-talk floor control.
- Privacy-first design and a deliberate end-to-end encryption architecture for private voice.
- Self-hostable backend with a path to managed cloud hosting.
- Subscription entitlements verified by the backend.

## Current project status

The repository now contains the initial native Android/Jetpack Compose app foundation and an animated CHIRP Orb visual prototype. The orb supports preview states, accessibility state semantics and a reduced-motion control. This is a UI prototype only: authentication, backend connectivity, microphone capture, live PTT, WebRTC, push notifications and production media services are not implemented.

See [the roadmap](docs/ROADMAP.md) for implementation gates and acceptance criteria.

## Android prototype

The first native Android app foundation lives in `app/`. See [Android build guide](docs/ANDROID_BUILD.md) for the toolchain, local build commands and GitHub Actions APK artifact instructions. The visual orb states are previews only and do not represent live audio.

## Documentation

| Document | Purpose |
|---|---|
| [Product specification](docs/PRODUCT_SPECIFICATION.md) | Product scope, personas, features and release requirements |
| [Architecture](docs/ARCHITECTURE.md) | Android, backend, signaling and media architecture |
| [CHIRP Orb experience](docs/ORB_EXPERIENCE.md) | Animated orb states, prompts, accessibility and delivery criteria |
| [Security](docs/SECURITY.md) | Threat model, encryption requirements and privacy controls |
| [Deployment](docs/DEPLOYMENT.md) | Self-hosted infrastructure and operational plan |
| [Roadmap](docs/ROADMAP.md) | Development phases and definition of done |

## Proposed technology baseline

- **Android:** Kotlin, Jetpack Compose, Coroutines and AndroidX.
- **Backend:** TypeScript and Node.js.
- **Data:** PostgreSQL and Redis.
- **Real-time media:** WebRTC with an SFU such as LiveKit, subject to an implementation spike.
- **Connectivity:** ICE and TURN using a managed or self-hosted TURN service.
- **Infrastructure:** Docker Compose for the initial self-hosted deployment.
- **CI:** GitHub Actions for Android/backend checks, security scanning and build artifacts.

Technology choices are proposed baselines. Versions, licenses, encryption compatibility and operational costs must be verified before production adoption.

## Product principles

1. Voice is the primary interaction; messaging is complementary.
2. PTT must be obvious, responsive and safe to operate.
3. The CHIRP Orb communicates status but never replaces accessible text, system notifications or explicit controls.
4. The server is authoritative for identity, permissions and speaking-floor ownership.
5. Private voice must not be described as end-to-end encrypted until the complete media/key-management design is implemented and independently reviewed.
6. No voice recording by default.
7. Background microphone use must be explicit, visible and compliant with Android platform requirements.
8. Build working, testable increments; do not treat mock screens as completed functionality.

## Initial development gates

1. Repository and build foundation.
2. Android design system, CHIRP Orb, navigation and authentication.
3. Direct one-to-one PTT between independent devices.
4. Multi-user channels and private parties.
5. Encryption, key lifecycle and security review.
6. Background operation, notifications and Bluetooth.
7. Google Play Billing and server-side entitlement verification.
8. Production deployment, observability and release readiness.

## Repository layout target

```text
android/          Native Android application and feature modules
backend/          API, identity, signaling and business services
admin/            Future web administration console
infrastructure/   Media, database, cache, TURN and observability
deployment/       Installation, update, backup and health scripts
docs/             Product and engineering documentation
.github/          CI, security and release workflows
```

The layout will be introduced incrementally as implementation begins; the presence of a directory in this diagram does not imply that its functionality already exists.

## Development status and contribution

Changes should be delivered in small, reviewable pull requests. Every feature must include appropriate tests and update the relevant documentation. Do not commit credentials, signing keys, private media keys, production tokens or populated environment files. Use `.env.example` for variable names and safe placeholders only.

## License

License selection is pending. Do not assume this project is open source or redistribute it until a license is added.
