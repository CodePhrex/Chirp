# CHIRP Development Roadmap

**Current status:** Phase 0 — repository/product foundation.

A phase is complete only when acceptance criteria are demonstrated by tests or reproducible manual test records. Mock screens and placeholder services do not count as completed functionality.

## G0 — Repository and engineering foundation
Deliver product/architecture docs, Android Gradle foundation, backend TypeScript foundation, formatting/lint/test conventions, GitHub Actions CI, dependency/secret scanning and versioning conventions.

Acceptance: clean checkout builds in documented environment; CI runs on PRs; no credentials committed; setup is reproducible.

## G1 — Android shell, CHIRP Orb and identity
Deliver the official CHIRP logo/brand asset system and app icon; premium branded theme/component foundation; animated, non-blocking launch/splash experience; Home/Contacts/Channels/Parties/Profile shells; the animated CHIRP Orb and explicit UI state model; curated theme and licensed font-library foundations; TalkBack/reduced-motion support; registration/sign-in/recovery/profile APIs; session lifecycle and secure local storage. Authentication providers: email/password, Google, Facebook Login (Meta OAuth) and Telegram Login/OIDC. Implement backend token/callback validation, explicit secure provider linking/unlinking, duplicate-account prevention, session revocation and provider-credential isolation. Create the canonical user profile and permanent Chirp Number at registration; support profile photo, display name, username, optional general location, bio, profile visibility, created/administered channels and owned Chirp Codes. Chirp Codes are virtual CHIRP network identifiers, not physical RF frequencies; enforce unique server-side ownership and separate personal/channel namespaces.

Orb acceptance: all specified states render with accessible text/icon equivalents; prompts navigate correctly; TalkBack announces meaningful state changes once; reduced-motion and lifecycle behavior are respected; UI tests cover states; the orb cannot delay or block PTT stop/release. See [ORB_EXPERIENCE.md](ORB_EXPERIENCE.md).

General acceptance: navigation/auth work on physical Android device; loading/empty/offline/error states handled; UI tests cover primary flows.

## G2 — Direct one-to-one PTT
Deliver WebRTC client, signaling/session lifecycle, audio focus/routing, server-authoritative floor acquire/release, connection quality and speaker states.

## G2a — Contacts and Recent Chirps
Deliver searchable contact discovery, contact requests, QR/invite flows, favorites, presence preferences, block/report controls and direct-session entry points. Add a Recent Chirps timeline containing metadata-only session history, outcome states, duration, reconnect and deletion/clear-history controls.

Acceptance: contact actions are authorized server-side; blocked users cannot initiate or receive contact invitations; history reflects server-confirmed session outcomes, is scoped to the authenticated account and supports deletion; no voice is recorded by default.

Acceptance: two independent devices exchange live audio; simultaneous PTT requests resolve correctly; release/cancel/interruption/network loss stop or recover capture safely; latency/reliability are measured. Connect the orb to real requesting/granted/transmitting/receiving/busy/connecting events; do not use demo events in production.

## G2b — Signature Chirp™ invitations
Deliver the branded connection-request workflow: send invitation, push/in-app delivery, requester identity, Accept/Decline/Ignore actions, expiry, cancellation, duplicate suppression, per-contact mute, rate limits and abuse reporting. Create an original sound identity and pair it with the orb's incoming-invitation prompt. Notification actions revalidate server state. Acceptance joins/creates the authorized session but does not start microphone capture; the user must separately press to talk.

Acceptance: delivery and action lifecycle are tested across foreground/background states; expired, revoked, blocked and duplicate invitations cannot be accepted; OS notification restrictions are handled gracefully; audible alert is never guaranteed; legal trademark clearance is completed before commercial use of Signature Chirp branding.

## G3 — Channels and parties
Deliver public discovery/membership, private invitations/authorization, multi-user routing, party membership and moderator permissions.

Acceptance: authorized members communicate; unauthorized users cannot join/receive protected media; removal affects future access; floor policy handles concurrent requests. Connect private-context and channel/party activity prompts to verified service events.

## G4 — Security and privacy
Deliver documented media E2EE/key lifecycle, device identity/revocation, group key changes, audit/abuse-report flows and retention/deletion controls.

Acceptance: tests cover key rotation, revoked members, replay and unauthorized access; no private plaintext is exposed to SFU/backend when E2EE is claimed; independent security review before public E2EE marketing.

## G5 — Background operation and devices
Deliver supported Android foreground-service behavior, persistent communication notification, push signaling, Bluetooth/wired headset support, route changes and reconnection.

Acceptance: supported locked-screen/background scenarios work; OS restrictions are respected; route changes do not leave microphone capture running unexpectedly. Background prompts must use Android notification/foreground-service surfaces; do not depend on an in-app orb when the app is not visible.

## G6 — Subscription and monetization
Deliver Google Play Billing, backend purchase verification, entitlement state machine, renewal/grace/cancel/refund/expiration handling and paywall/subscription UI. Implement and load-test tier-based party room capacity, expanded private party/channel administration, clearly disclosed eligible featured placement on the Home discovery surface, premium color themes, licensed font collections and profile customization. Enforce all benefits server-side, publish exact limits before purchase, preserve moderation/privacy controls and label paid promotion transparently.

Acceptance: verified subscription state controls each entitlement on the server; upgrade/downgrade/expiry/refund and restore flows are tested; room limits are load-tested; featured placement is clearly disclosed and never exposes private spaces; themes/fonts preserve accessibility and licensed assets are documented.

Acceptance: client cannot grant premium entitlements; purchase lifecycle is verified server-side; entitlements recover after reinstall/device changes.

## G7 — Self-hosted deployment and operations
Deliver Docker Compose, installer/update/backup/restore/health scripts, TLS/TURN/media config, monitoring/logging and operations documentation.

Acceptance: clean host install succeeds; restore is demonstrated; health checks detect unavailable dependencies; upgrade/rollback tested.

## G8 — Public release
Deliver release APK/AAB, store listing/privacy disclosures, support and abuse-reporting channels, load/security/compatibility testing and production monitoring.

Acceptance: critical defects resolved; privacy/security claims match implementation; billing/moderation/deletion/support operational; release artifacts reproducible and securely signed.

## Change management
Keep phases in small PRs. Each PR states scope, tests, limitations, migration impacts and documentation updates. Tag releases only after release workflow and acceptance checks pass.


## G6a — Premium profiles, animated expression and broadcasting
Deliver Plus/Pro profile editors and curated layouts; licensed/approved profile assets; animated emoji/reaction packs; Pro custom animated emoji authoring and upload pipeline; server-authoritative entitlements; preview/reset/visibility controls; reduced-motion/static fallbacks; media validation and moderation.

Deliver multi-listener live broadcast sessions with broadcaster/listener roles, server-authoritative broadcast floor, audience authorization, moderator controls, capacity quotas, visible live indicators, block/report and operational metrics. Distinguish broadcasts from multi-speaker parties. No recording by default.

Acceptance: profile and emoji capabilities are tier-gated server-side; unsafe/oversized/unsupported uploads are rejected; accessibility and reduced-motion fallbacks work; broadcasts enforce audience and speaker roles, authorization, moderation and tested capacity; no recipient microphone starts automatically.

## G6b — Location-aware regions and Chirp Blast
Deliver opt-in approximate region suggestions and membership using coarse location/geospatial aggregation plus user-selected regions and preferences. Include region size, categories/interests, active/quiet hours, manual edit/pause/disable and permission-denied fallback. Deliver one-way user-initiated regional voice/text-audio Chirp Blasts with audience preview, server-side eligibility, recipient opt-out, block/mute exclusions, rate limits, cooldowns, duration/audience caps, reporting and moderation. Never expose precise recipient location or presence to senders; do not build individual tracking or sensitive-category targeting. Avoid background location unless separately justified, disclosed and policy-compliant. Clearly label sponsored/service broadcasts. This is not an emergency alert service.

Acceptance: permission and consent flows are tested; recipients can opt out and manage preferences; region membership does not expose precise location; delivery excludes opted-out/blocked/muted users; flood/spam simulations validate rate controls; location retention/deletion and disclosures are documented; manual-region operation works without location permission; blasts never open a recipient microphone.


## G1a — Virtual Frequency Band and Tune In interface
Define the versioned Virtual Frequency Band namespace, canonical human-readable Chirp Code format, normalization/checksum/error detection, reserved ranges, uniqueness/lifecycle rules and server-side registry. Build authenticated code lookup and destination descriptor APIs with privacy/anti-enumeration protections. Add a dedicated Tune In screen with manual entry, validation, destination preview and explicit next actions. Add a compact Tune In entry point on Home beside the Orb; display selected destination context without redesigning the approved Orb. Add private recent/favorite code history with deletion controls.

Acceptance: manual code entry resolves user/channel/party destinations supported by the API; invalid/private/restricted states are handled safely; code possession never grants access; join/connect and PTT require separate explicit authorized actions; microphone capture never begins from lookup; UI tests cover keyboard, paste, validation, offline, accessibility and Orb navigation.


### G1 profile identity extension — nationality and home-country flags

Add optional, self-declared nationality and home-country fields to the profile model and profile editor. Use a searchable country selector backed by a maintained country/flag dataset. Render the selected flags in the profile and compact user bar only when independently enabled by the member. Include accessible country-name labels, independent visibility settings, and set/change/clear flows. Do not infer values from location or identity-provider metadata, and do not treat flags as verification or eligibility signals.

Acceptance: both fields can be edited independently or left unset; privacy preferences are enforced by APIs and every profile/user-bar surface; hidden values do not leak; TalkBack exposes country names; no access, ranking or moderation decision depends on these fields.


## G1b — User bar, account hub and add-on library foundation
Build the persistent Home user bar navigation for Profile, Sign in/Sign out, User Preferences, Settings, Subscriptions and the built-in Add-on Library. Deliver destination shells and clear empty/loading/offline states; connect Profile to profile identity editing and country flags. Define a secure account/session lifecycle, preference storage/sync contract, add-on manifest/catalog schema, entitlement gates, compatibility checks, permission disclosures and install/update/disable/remove lifecycle. Keep add-ons sandboxed and prohibit executable code injection. Preserve the approved Orb artwork and behavior.

Acceptance: every user-bar destination is reachable and returns safely to Home; profile flag preferences remain independent; authentication and purchase controls do not claim success before backend/provider/store confirmation; add-ons disclose price, tier, permissions and compatibility; server-side entitlements gate paid capabilities; disabling/removing an add-on reverses its effects; UI and navigation tests cover all destinations.


## G1c — Contacts and Orb portrait focus
Build the Contacts destination and contact profile-photo model; implement authorized contact selection and a current Orb-focus state. Integrate selected portrait imagery into the existing Orb inner energy chamber using clipped rendering, subtle signal tint and the existing Orb pulse animation. Add photo-picker flow, fallback/removal/loading/error states, accessibility labels and reduced-motion behavior. Preserve the approved Orb artwork and all outer geometry. Connect contact discovery, invitations, profile visibility and photo synchronization to the authenticated backend before treating contacts as production-ready.

Acceptance: selecting an authorized contact displays their portrait within the Orb; portrait follows existing pulse treatment; removing/clearing selection restores the default Orb; no broad photo permission is required; hidden/blocked/deleted contacts cannot be surfaced; large or invalid images do not crash rendering; reduced-motion and TalkBack behavior are verified.


### G1c prototype increment — local contact carousel and Orb focus

Implemented on `feature/chirp-orb-experience`: multiple locally saved contact entries; circular photo/initial thumbnails; selection state; crossfade transition between contact-focused Orb compositions; system Photo Picker; photo replacement/clearing; contact removal; local persistence; downsampled image decoding; and accessibility announcement of the focused contact name.

This is a prototype increment, not completion of G1c. Remaining work includes authenticated contacts and invitations, backend profile-photo authorization/storage/sync, live caller and group participant focus, robust loading/unavailable-photo states, and automated UI/device verification. The existing Orb design and outer geometry must remain unchanged.


## G1d — Connection animation and authentication foundation

Implemented prototype increment: Orb states for CONNECTING → AUTHENTICATING → ESTABLISHING → CONNECTED → COMPLETED plus DISCONNECTED; state-driven progress arc; one-shot completion halo; accessible descriptions; reduced-motion behavior; Home visual sequence preview; subtle CHIRP wordmark watermark behind the Orb. Added Android email/password registration/login UI, encrypted session persistence using Android Keystore, and a TypeScript/Fastify API foundation for email/password plus server-side Google, Facebook and Telegram token validation.

Remaining before authentication is operational: deploy the API and PostgreSQL; configure HTTPS and CHIRP_API_BASE_URL; register and supply Google, Facebook and Telegram provider credentials/redirect settings; complete email verification, password recovery, explicit provider linking/unlinking and account/session controls; test all provider flows on physical devices and CI. The wordmark watermark is a temporary typographic brand treatment; replace it with the final approved CHIRP logo asset when supplied/approved.

## G1e — Interactive Chirp Code references in feed and chat

Implement a shared message-text parser and Compose renderer that detects valid channel Chirp Codes and styles them as tappable channel references in feed posts, direct messages, group messages and channel chat. Resolve codes through the authenticated server API; show a safe channel preview and explicit Join / Request Access / Open Channel actions. On authorized join, navigate into the channel and set it as the active destination. Preserve normal message text and copy behavior. No code lookup or link tap may start listening, open the microphone or transmit.

Acceptance: identical parser/renderer behavior across all message surfaces; valid codes are styled and accessible; malformed/personal codes are not incorrectly linked; private channel metadata is protected; joining requires explicit confirmation and server authorization; lookup is rate-limited and anti-enumeration protected; UI/unit tests cover punctuation, multiple codes, normalization, offline, stale previews and authorization failures.

**Dependency note:** the current Android prototype does not yet contain production feed/chat surfaces or a deployed channel registry/lookup/join API. Build the reusable renderer and message model as part of the feed/chat increment, and connect it to the authoritative channel services rather than simulating successful joins.

