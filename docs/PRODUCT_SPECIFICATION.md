# CHIRP Product Specification

**Version:** 1.1 baseline  
**Status:** Product direction established; implementation pending  
**Platform:** Android first | **Business model:** Subscription | **Audience:** Public

## Vision
CHIRP brings the immediacy of a walkie-talkie to connected devices. A user chooses a person, channel or private party, presses and holds the talk control, speaks, and releases. The experience must be simple for everyday users while meeting the privacy, moderation and reliability needs of a public communication service.

## Goals
- Reliable, low-latency push-to-talk voice.
- Direct, group, public-channel and private-channel communication.
- Easy invitation-only parties.
- Clear presence, speaker and transmission states.
- A signature animated communication orb that displays live status and prompts users about important activity.
- Background receiving within Android lifecycle and foreground-service rules.
- Bluetooth and wired audio support.
- Subscription entitlements verified by the backend.
- Self-hostable backend with a path to managed hosting.

## Initial non-goals
- Emergency-services or public-safety replacement.
- Guaranteed operation without internet.
- Anonymous, unmoderated public voice rooms.
- Automatic recording or transcription.
- Full iOS, desktop and wearable clients.
- Custom cryptographic algorithms.
- A floating orb overlay above other apps in the first release.

## User roles
**Member:** manages profile and contacts, joins channels, participates in parties and uses direct PTT.  
**Channel owner/moderator:** configures access, manages members, applies moderation and sets transmission policies.  
**Platform administrator:** manages operations, subscriptions, abuse reports, policies and service health with audited, least-privileged access.

## Functional requirements

### Accounts, authentication and identity
Support account creation and sign-in with:
- Email address and password, including email verification and secure password recovery.
- Google sign-in.
- Facebook Login using Meta's supported OAuth flow.
- Telegram sign-in using Telegram's supported Login/OIDC flow and the required bot/application configuration.

All providers authenticate into one canonical CHIRP account. The backend validates provider tokens/callbacks, issuer, audience/client ID, signature, expiry, nonce/state and applicable PKCE protections before issuing CHIRP access/refresh sessions. Provider secrets remain server-side; never embed confidential client secrets in the Android application. Use short-lived access tokens, rotated/revocable refresh tokens, secure device storage, session/device management, logout, suspicious-login protections and account deletion.

Account linking is explicit and secure. A user already signed in may link or unlink Facebook, Telegram, Google or email credentials after re-authentication. When a provider identity appears to match an existing account, do not silently merge accounts or create a duplicate profile; require proof of control of the existing CHIRP account and a clear confirmation step. Do not assume Facebook and Telegram expose a verified email address. Use the provider's stable subject/user ID as the external identity key, scoped by provider, and keep it separate from editable CHIRP profile fields.

On first successful registration, create one canonical CHIRP profile and assign its permanent, globally unique Chirp Number. Provider display names, avatars and optional profile claims may prefill a profile only with user consent; users can edit them independently.

### User profile
Each account has a profile containing profile photo/avatar, display name, unique username, permanent Chirp Number, optional general location, editable bio, account creation date, presence/discoverability settings, created or administered channels, and owned Chirp Codes. Users control visibility independently for location, bio, presence, channels and code inventory (public, contacts-only or private where appropriate). Never expose precise device location by default.

### Chirp Codes
A Chirp Code is a persistent, unique CHIRP-network address mapped to an account or channel. It is a virtual routing/identity identifier within CHIRP's internet-based service, not a licensed RF frequency and does not authorize transmission over physical radio spectrum. Every account receives one permanent personal Chirp Number at registration. It remains linked to that account when username, display name, avatar or location changes.

The code registry is server-authoritative and enforces global uniqueness, ownership, namespace separation (personal vs channel), reserved ranges, abuse controls and auditable assignment. Codes are not silently reassigned after account deletion; define a retention/tombstone policy. Additional memorable/premium codes may be offered later as an optional entitlement or purchase, but do not allow paid codes to bypass contact consent, channel membership, blocking, moderation, privacy or subscription limits. A Chirp Code lookup reveals only information the owner's profile visibility settings permit.

### Contacts and direct communication
Provide a dedicated Contacts destination with searchable CHIRP identities, contact requests, favorites/pinned contacts, presence, and one-tap direct PTT. Users may add contacts by permitted username lookup, QR code or invitation link. Contact requests support send, accept, decline and cancellation. Users can block/report contacts and control discoverability and presence visibility. Contact profiles expose direct PTT and Signature Chirp invitation actions.

### Recent Chirps
Provide a dedicated Recent Chirps activity history for incoming and outgoing connection attempts and completed communication sessions. Each entry records the contact/channel/party identity, direction, timestamp, outcome (completed, missed, declined, unanswered, failed), and session duration when applicable. Entries support quick reconnect, opening the relevant contact/context, and deletion; users can clear their history. The initial implementation stores connection metadata only, not voice recordings or transcripts. Define retention and account-deletion behavior; sync history across devices only with authenticated authorization.

### Signature Chirp™ connection invitation
Signature Chirp is CHIRP's branded, recipient-visible request to connect—not an unsolicited microphone call and not a live audio transmission. From a contact profile, Recent Chirps entry or Home, a user can send a Signature Chirp invitation. The recipient receives an OS push notification/in-app prompt identifying the requester and offering Accept, Decline or Ignore. Acceptance creates/joins the authorized direct PTT session; only after explicit acceptance and a separate user-initiated press-to-talk action may microphone capture begin.

The signature includes a distinctive original CHIRP alert sound, notification presentation and matching orb prompt/state. Sound playback is subject to recipient device notification settings, channel importance, Do Not Disturb, volume and OS delivery behavior; the app must provide a visual/haptic alternative where permitted and must not promise audible delivery. Provide per-contact mute/block controls, global notification preferences, rate limits, cooldowns, duplicate suppression and abuse reporting. Do not repeatedly alert a recipient who has ignored or declined requests.

Trademark note: “Signature Chirp™” is a proposed product/feature mark, not a representation that trademark rights are registered or cleared. Conduct legal trademark clearance before commercial launch. Commission or create an original sound and document ownership/licensing; assess sound-mark registration separately with counsel.

### Push-to-talk
- Large press-and-hold control with accessible touch target.
- Request a server-authorized speaking floor before transmitting.
- Show requesting, granted, transmitting, busy, denied, reconnecting and receiving states.
- Optional haptic and audible feedback.
- Stop capture promptly on release, cancellation, permission loss or session termination.
- Prevent duplicate or stale transmission ownership.
- Recover safely after network interruption.

### CHIRP Orb and notification prompter
The CHIRP Orb is a signature, animated in-app visual display and notification prompter. It appears on Home and active communication screens, presenting a concise view of CHIRP's current communication state and relevant prompts.

Visual direction: premium, dimensional glass-like orb with a luminous blue/cyan core, restrained energy rings and fluid motion. The orb uses the CHIRP dark-first design system and remains visually recognizable throughout the app.

Required states: idle, connecting, listening, receiving, requesting floor, transmitting, busy, notification, error and private context. Each state has a distinct but restrained visual treatment and a readable text/icon equivalent. The UI must never rely on color or motion alone.

The orb may display concise actionable prompts for incoming calls, invitations, channel activity, transmission status and reconnection. Tapping opens the relevant screen; a compact expanded panel may expose context-appropriate actions. Background notifications remain available through Android's notification system.

Accessibility is mandatory: meaningful TalkBack label/state description, announcements for meaningful transitions only, reachable controls, large touch targets, reduced-motion support and non-visual equivalents. Animation frames must never be announced.

The orb is initially an in-app Compose component. A floating overlay above other apps is not part of the first release and requires a separate product/platform review.

See [ORB_EXPERIENCE.md](ORB_EXPERIENCE.md) for detailed state, motion, accessibility, integration and acceptance requirements.

### Channels
Public channels are discoverable and joinable under published policies. Private channels are hidden from public discovery and require invitation or authorization. Channel configuration includes name, description, category, owner, moderators, membership policy, participant limit, transmission policy, notification preferences and security mode.

### Private parties
Create temporary or persistent invitation-only groups; invite by in-app contact, one-time link or code; revoke invitations; remove members; transfer ownership; assign moderators; lock membership; close/archive parties; display participants and active speaker.

### Presence and notifications
Presence states include online, offline, away, busy and do-not-disturb. Live transmitting/receiving indicators are session-scoped. Push notifications are for signaling and invitations, not voice transport. Notification delivery is best-effort and respects Android notification permission, channel settings, DND and user preferences. Signature Chirp invitations use a dedicated notification category/channel with requester identity and safe actions. Sensitive preview content is configurable. Notification actions must revalidate invitation status and authorization on the server.

### Messaging
Text messaging may accompany direct sessions, channels and parties. Voice remains primary. Retention, deletion and reporting policies must be documented before public launch.

### Audio and devices
Microphone permission, audio focus, speaker/earpiece/wired/Bluetooth routing, echo cancellation, noise suppression where supported, clear mute/audio-route status and safe handling of route changes.

### Moderation and safety
Block/report flows; member removal and access restriction; rate limits; published channel rules; abuse response process. No automatic recording by default. Recording requires explicit consent, visible indicators, retention controls and legal review.

## Information architecture
Six primary destinations: Home, Contacts, Recent Chirps, Channels, Parties and Profile. Home provides active communication, the CHIRP Orb, prominent PTT, a compact recent-activity preview and a Signature Chirp entry point. Communication screens prioritize the talk control, speaker identity, connection quality and a clear leave action.

## Design system
Premium dark-first visual system with restrained electric-blue/cyan accents, readable typography, consistent spacing, rounded surfaces and high-contrast states.

Suggested tokens:
- Midnight: #0B1220
- Surface: #111827
- Electric blue: #258CFF
- Cyan: #45D8F2
- Primary text: #F5F7FA
- Muted text: #8994A7

Color must not be the only transmission-state signal. Pair it with text, icons and accessibility semantics. Respect system font scaling and reduced motion.

## Subscription model
Proposed prices are hypotheses, not final pricing:
- **Free:** account, direct PTT, public-channel participation, basic contacts and limited party creation.
- **Chirp Plus:** proposed $4.99/month or $49.99/year; expanded private channels/parties and customization.
- **Chirp Pro:** proposed $9.99/month or $99.99/year; higher capacity and advanced channel/administration features.

Google Play Billing is the initial Android purchase channel. Backend entitlements must reflect verified purchase state, renewals, cancellations, refunds, grace periods and expiration. Never trust a client-supplied premium flag.

## Non-functional targets
Initial targets to validate: PTT grant acknowledgment under 300 ms p95 on healthy supported networks; end-to-end audio latency target under 500 ms p95; safe reconnect after temporary network loss; server-side authorization for protected actions; no microphone capture outside a user-authorized session; no private media plaintext at relay/backend when E2EE is claimed. These are targets, not guarantees.

## MVP acceptance criteria
1. Users can register/sign in with email, Google, Facebook or Telegram; the backend validates provider identities and issues CHIRP sessions.
2. Users can securely link/unlink providers without duplicate accounts or changing their permanent Chirp Number.
3. New accounts receive a permanent unique Chirp Number; profile fields and visibility controls work as specified.
4. Users can view their created/administered channels and owned Chirp Codes subject to privacy rules.
5. Two independent Android devices authenticate and exchange live direct PTT audio.
6. Users can search/add contacts, manage requests, favorites and blocking, and start a direct session.
7. Recent Chirps accurately records session metadata and outcomes, supports reconnect and deletion, and never records audio by default.
8. Signature Chirp invitations notify the intended recipient with requester identity and Accept/Decline/Ignore actions; acceptance is explicit and never starts microphone capture by itself.
9. Speaking floor is server-authoritative and concurrent requests are handled correctly.
10. Users create/join channels and exchange audio with authorized members.
11. Private party invitations and membership revocation work.
12. Unauthorized users cannot subscribe to protected media.
13. Private media encryption and key lifecycle are implemented and reviewed before any E2EE claim.
14. Background behavior complies with Android permissions and service requirements.
15. Purchases are verified by the backend.
16. The CHIRP Orb renders all defined states, supports TalkBack and reduced motion, and does not interfere with immediate PTT stop/release.
17. Automated tests, release builds and deployment documentation pass.
