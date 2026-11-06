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

### Inline Chirp Code links in feed and chat

When a member includes a valid channel Chirp Code in a feed post or chat message, CHIRP automatically recognizes and renders the code as a styled, interactive channel reference rather than leaving it as plain text. The same parser and renderer must be reused across feed posts, direct messages, group messages and channel chat.

**Rendering and interaction**
- Detect only complete, syntactically valid channel-code tokens using the canonical, versioned Chirp Code format. Do not turn arbitrary words, personal Chirp Numbers or malformed strings into channel links.
- Render recognized channel codes as a branded inline chip or compact rich preview with a channel/link icon, resolved channel name and a clear tap affordance. Preserve surrounding message text, punctuation, line wrapping and accessibility reading order.
- Where message context and permissions allow, enrich the inline code with a compact preview (channel name, public/private indicator and availability). Do not reveal private channel metadata to unauthorized viewers.
- Tapping opens a channel preview/details surface. Show the channel identity, description and relevant access requirements before presenting the appropriate action: Join Channel for joinable public channels, Request Access or Enter Invitation for protected channels, or Open Channel for existing members.
- Joining is always an explicit user action. Resolving or tapping a code must never silently join a channel, start listening, open the microphone or begin transmitting.
- After successful server-authorized joining, navigate into the channel and update the selected communication destination. The user must separately initiate PTT.
- Invalid, deleted, unavailable, blocked, restricted and private-to-viewer codes receive safe fallback rendering and messaging. Do not expose whether a private channel exists when policy requires an indistinguishable response.
- Keep the original code text copyable and selectable. Support long-press copy/share where appropriate; shared codes must respect channel invitation and visibility policy.

**Server and security contract**
- The client parses candidate tokens locally for presentation, but the server is authoritative for normalization, code resolution, channel state, visibility, membership, invitation policy and join authorization.
- A Chirp Code is an address, not a bearer credential or membership token. Possession of a code never bypasses channel policy, blocking, moderation, subscription limits or owner approval.
- Resolve and authorize at tap/preview/join time; do not trust stale previews or cached membership. Rate-limit lookup and join attempts and apply anti-enumeration controls.
- Treat message text as untrusted input. Escape/render text safely, prevent arbitrary URL or deep-link execution, and only create app-internal channel actions from validated server-resolved destinations.
- If a message contains multiple valid codes, render each independently without duplicating previews or triggering automatic network joins.

**Acceptance criteria**
1. A valid channel Chirp Code posted in feed or chat is automatically styled and accessible as a tappable channel reference.
2. The same code-rendering component and normalization rules are used in feed, direct chat, group chat and channel chat.
3. Tapping opens a preview; joining requires a separate explicit action and server authorization.
4. Private-channel details are not exposed to unauthorized users; invalid/private/restricted outcomes follow the anti-enumeration policy.
5. Code lookup never activates microphone capture, listening or PTT.
6. Message text remains readable, copyable and safe when codes are adjacent to punctuation, repeated or malformed.
7. Unit/UI tests cover token parsing, multiple codes, punctuation, case/normalization, accessibility, unavailable codes, authorization failures and offline behavior.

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

## Brand identity and visual system
CHIRP must have a coherent, ownable identity across the Android app, website, store listing, notifications, social presence and promotional materials. Commission/design one official vector logo system: a distinctive geometric symbol inspired by sound, signal/frequency and a subtle bird-like gesture, paired with a custom or carefully selected CHIRP wordmark. This is a creative direction, not approval of a final logo. Do not use generic walkie-talkie clip art or imitate another brand.

Deliver official master logo, horizontal and stacked lockups, symbol-only app icon, monochrome/light/dark variants, minimum-size and clear-space rules, approved backgrounds, SVG source and raster exports. The symbol must remain recognizable at launcher and notification sizes. Keep the CHIRP Orb as a related product signature, not a replacement for the logo. Maintain a documented brand asset source of truth.

The Android app uses a branded design system: consistent navigation, component library, iconography, typography, spacing, motion, surfaces, empty/loading/error states and communication-state language. Preserve the approved premium Orb direction and integrate it with the rest of the interface rather than making unrelated screens look like separate apps.

### Animated launch experience
Provide a branded animated splash/launch experience using the official symbol and wordmark, a short signal/soundwave reveal and a restrained orb-inspired motion accent. It must be brief, polished, skippable/finish promptly, respect Android's system splash-screen requirements, reduced-motion preferences and lifecycle behavior, and never delay access to the app or active incoming communication. Do not play audio automatically on launch. Avoid long blocking animations and do not use a splash screen as a substitute for a real loading state.

### Themes and color customization
Ship a carefully art-directed default CHIRP theme plus a curated set of named color themes. Users may select an accent palette and appearance (dark/light/system where supported); premium subscribers may unlock additional curated palettes and profile accent treatments. Themes must preserve semantic colors, contrast, transmission-state clarity and consistent component behavior. Do not let user-selected colors obscure busy/transmitting/error states. Persist preferences per account and sync them across devices when signed in.

### Typography and font library
Provide a curated, searchable font library for supported UI personalization surfaces such as profile display name, personal profile styling and channel/party artwork—not arbitrary replacement of system UI text where it harms readability or accessibility. Include a reliable default font stack, font previews, weights/styles, size controls within safe bounds and a clear reset option. Use only fonts with documented redistribution/embedding licenses; record font family, version, source and license in the repository. Support system font scaling, readable fallbacks, script coverage and TalkBack. Premium users may unlock additional approved font collections and profile treatments.

Suggested base palette:
- Midnight: #0B1220
- Surface: #111827
- Electric blue: #258CFF
- Cyan: #45D8F2
- Primary text: #F5F7FA
- Muted text: #8994A7

Color must not be the only transmission-state signal. Pair it with text, icons and accessibility semantics. Respect system font scaling and reduced motion.

## Subscription experience and premium entitlements
Subscriptions must provide understandable, enforceable benefits while preserving a useful free tier and fair access. All entitlements are defined and enforced by the backend; the client may display them but cannot grant them. Keep entitlement checks consistent across Android UI, API, channel/party creation, discovery and profile customization. Provide restore purchases, billing state, cancellation/expiry handling and transparent limits before users create content.

Proposed tier structure (capacity values and prices remain to be validated before launch):

| Benefit | Free | CHIRP Plus | CHIRP Pro |
|---|---|---|---|
| Direct PTT and basic contacts | Included | Included | Included |
| Public channel participation | Included | Included | Included |
| Party room capacity | Standard cap | Larger cap | Highest cap |
| Private party/channel tools | Basic | Expanded | Advanced administration |
| Home-screen exposure | Standard discovery | Eligible featured placement | Priority featured placement |
| Theme colors | Core palette | Expanded curated themes | Full premium theme collection |
| Font library | Core fonts | Expanded fonts | Full premium font collection |
| Profile customization | Basic | Additional accents/styles | Advanced profile styling |
| Chirp Code perks | One permanent personal number | Optional eligible code perks | Additional premium code options, subject to inventory |

Do not finalize numerical room limits, prices, placement frequency or code allowances until infrastructure cost, abuse risk, demand and store economics are modeled. Publish exact limits in-app before purchase. Larger rooms must be load-tested and moderated; subscription tier must not bypass channel owner permissions, blocking, safety rules or per-room caps.

### Featured exposure and discovery integrity
Premium home-screen exposure may include eligible public channels, parties or creator profiles in a clearly identified Featured area. Rank using relevance, quality, freshness, safety and user preferences; apply frequency caps and opt-out controls. If payment influences placement, label it clearly as promoted/featured. Never imply an item is organically popular when it is paid placement. Private channels/parties must never become visible through premium promotion. Users cannot purchase immunity from moderation or guaranteed audience/engagement.

### Subscription pricing
Current proposed prices are hypotheses only:
- Free: core communication, one permanent personal Chirp Number, basic profile and standard room capacity.
- CHIRP Plus: proposed $4.99/month or $49.99/year.
- CHIRP Pro: proposed $9.99/month or $99.99/year.
Validate pricing and included quotas before launch. Google Play Billing is the initial Android purchase channel. Backend entitlements must reflect verified purchase state, renewals, cancellations, refunds, grace periods and expiration. Never trust a client-supplied premium flag.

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


## Premium profiles, animated expression and broadcasting (product expansion)

This section extends and, where tier details differ, supersedes earlier profile-customization and subscription-table language above.

### Customized profiles
CHIRP Plus and CHIRP Pro include expanded profile customization. Plus unlocks a larger curated set of profile layouts, cover/background treatments, accent palettes, approved typography, badges and decorative elements. Pro includes the complete premium design library and advanced composition controls, including richer profile sections and additional visual effects. Profile customization must not obscure identity, Chirp Number, safety controls, block/report actions or accessibility labels. Users can preview changes, reset to a standard layout and control who can view their profile. Profile assets are scanned and constrained for file type, size, animation duration and safety; no executable or remotely hosted arbitrary profile code is allowed.

### Custom animated emojis and reactions
Plus includes expanded curated CHIRP animated emoji/reaction packs. Pro additionally unlocks creation and customization tools for user-authored animated emoji, subject to supported formats, file-size/frame/duration limits, content moderation, reporting and rights ownership. Users must have permission to upload and distribute submitted artwork. Animated assets must have static/fallback representations, respect reduced-motion settings and avoid flashing patterns that may trigger photosensitive reactions. Emoji animation must never delay PTT controls or obscure communication state. Server-side entitlements govern creation, upload, distribution and pack access.

### Live broadcasting
CHIRP supports live broadcast sessions in which an authorized broadcaster transmits voice to multiple listeners. Broadcasting is distinct from ordinary multi-speaker parties: the broadcaster has a controlled live microphone floor while listeners receive audio; moderators may grant/revoke speaking privileges according to room policy. Broadcasts can be public, channel-scoped or invitation/permission restricted. The server authorizes broadcaster roles, listener access, concurrency and tier limits. Provide visible live/broadcast indicators, audience counts where appropriate, mute/leave controls, moderator intervention, block/report, abuse response and rate limits. Do not imply a broadcast is private merely because it is unlisted. No recording by default; recording or replay requires a separate explicit consent, disclosure and retention design.

Plus and Pro may receive larger broadcast audience/room quotas and expanded host/moderation tools. Pro may receive the highest validated audience quotas and advanced broadcast controls. Exact limits are launch-time configuration values based on load testing, infrastructure cost and abuse risk—not hard-coded client assumptions. Paid status never bypasses audience consent, channel permissions, safety controls or moderation.

### Regional Chirp Blast
A Chirp Blast is a user-initiated, short-form voice or text/audio announcement delivered to eligible CHIRP users in a selected approximate region. It is not an emergency alert system, a guaranteed-delivery service or an unrestricted open microphone. The sender must review the destination region and estimated eligible audience before sending. Recipients receive a clearly identified regional-blast notification and can listen, dismiss, mute the sender/category or report it. A blast never opens the recipient microphone or starts a two-way session.

**Automatic region model:** CHIRP may suggest and maintain approximate regions using location permission, coarse location signals, user-selected home/work/interest areas and personal settings. Regions should be practical named zones or server-defined geospatial cells/geofences with configurable boundaries and minimum audience thresholds. Users can choose region size, categories/interests, active hours, quiet hours, travel behavior and whether to participate in regional discovery/blasts. Users can manually select, edit, pause or disable regions. If location permission is denied or unavailable, use manually selected regions or disable automatic region assignment without blocking core CHIRP functionality.

**Privacy requirements:** request location permission only when the feature is explained and needed; prefer coarse location and on-device/geospatial aggregation; never expose a recipient's precise coordinates, live location, home address or individual movement to senders or other users. Do not display a recipient list that reveals who is physically present. Do not use background location unless a separately reviewed, clearly disclosed feature genuinely requires it and platform policy permits it. Define retention limits for location-derived region membership, secure access, deletion and opt-out. Do not infer sensitive attributes or create sensitive-category regions. Region assignment must not be used to track individuals.

**Delivery and abuse controls:** region membership and eligibility are evaluated server-side at send time using privacy-preserving region membership. Apply per-user and per-region rate limits, cooldowns, maximum audience thresholds, anti-spam scoring, block/mute exclusions, sender reputation, moderation/report handling and optional recipient approval settings. Support only bounded message duration and payload size. Prevent repeated blasts, automated harassment and region flooding. Users can disable all regional blasts, limit them to contacts/followed channels, or select categories. Clearly distinguish organic, sponsored and official/service broadcasts; paid placement must be labeled and cannot target sensitive traits or reveal private location data. No emergency/public-safety claims.

**Tier direction:** Free users may receive regional blasts according to their opt-in settings and may have a conservative send allowance if the feature is enabled for the free tier. Plus receives expanded blast allowances, more saved regions and additional audience/format options. Pro receives the highest validated allowances, advanced region/interest controls and eligible broadcast/host tools. Exact caps, audience thresholds and pricing entitlements require capacity, abuse and legal review before launch. Subscription does not buy access to users who opted out or bypass recipient preferences.

### Premium entitlement summary (superseding profile/broadcast rows above)
- **Free:** basic profile; standard party/broadcast participation limits; regional blast reception only when opted in; no advanced profile editor or custom emoji authoring.
- **CHIRP Plus:** expanded profile customization; curated animated emoji packs; larger party and broadcast capacity; expanded host tools; expanded regional blast sending allowances and saved-region options.
- **CHIRP Pro:** advanced/customizable profile layouts; custom animated emoji creation and customization; highest validated party/broadcast capacity; advanced broadcast moderation/controls; highest validated regional blast allowances and region configuration tools.

All premium capabilities remain subject to server-authoritative entitlements, user preferences, channel/party permissions, moderation and safety limits. Publish exact quotas and audience caps before purchase; do not promise unlimited reach.

### Acceptance criteria for these features
1. Plus/Pro profile entitlements are enforced by the backend; users can preview, save, reset and control visibility of custom profiles.
2. Animated emoji packs and custom uploads obey licensing, validation, size/duration, moderation, fallback and reduced-motion requirements.
3. Broadcast roles, listener authorization, floor control, capacity limits and moderation are server-enforced and load-tested.
4. Regional regions can be suggested automatically only with appropriate permission/consent; users can edit, pause, manually select or disable them.
5. A regional blast reveals no recipient's precise location or presence to the sender; opted-out, blocked and muted recipients are excluded.
6. Blast audience estimates, send limits, cooldowns, reporting and abuse controls are tested under simulated spam/flood conditions.
7. No blast or broadcast starts a recipient microphone; no recording occurs by default.
8. Location retention, deletion, permission-denied behavior and privacy disclosures are documented and tested before launch.


## Virtual Frequency Band and manual Chirp Code tuning

CHIRP provides a proprietary **Virtual Frequency Band**: a logical, internet-based addressing and discovery layer that gives users a familiar radio-style tuning experience. It is not a physical RF frequency, radio transmitter, licensed spectrum allocation or guarantee of interoperability with conventional walkie-talkies. All sessions remain authenticated CHIRP network sessions transported over internet connectivity.

### Band and code model
- Define a versioned CHIRP Band namespace and documented code format. The format must be human-readable, easy to speak/type, typo-resistant and extensible. Do not expose database IDs or sequential account IDs as codes.
- Chirp Codes resolve server-side to a permitted destination type: personal user identity, public/private channel, party or regional/interest destination where supported.
- Personal Chirp Number is permanent and unique. Additional codes may be aliases or separately owned codes subject to namespace, reservation, lifecycle and entitlement rules. A code is an address, not an authorization token.
- A successful lookup returns only permitted public metadata. Joining or transmitting requires separate server-side authorization, membership, contact consent and moderation checks.
- Reserve code ranges for system/service destinations and future compatibility. Define normalization, case rules, separators, checksum/error detection, collision handling, tombstones, reassignment policy, rate limiting and audit events.
- A code may resolve to unavailable, private, blocked, invalid, expired, restricted or active destinations. Error responses must avoid leaking private account existence or location.

### Manual code entry and Orb integration
Provide manual Chirp Code entry as a first-class navigation action. Recommended UI: the Home/Orb screen includes a compact **Tune / Enter Code** control that opens a dedicated **Tune In** page or bottom sheet. The dedicated page is preferred for the full workflow and accessibility; the Orb remains the visual communication/status centerpiece rather than becoming a crowded keypad.

Tune In screen requirements:
- Large, clearly labeled code input with numeric/alphanumeric keyboard appropriate to the canonical code format.
- Paste, clear, submit, input normalization and inline format validation.
- Optional scan/QR entry and recent/favorite codes in a later iteration.
- Display resolved destination name, type, avatar/icon and public description only after authorized lookup.
- Explicit actions appropriate to destination: View Profile, Request/Join Channel, Join Party, Listen/Connect, or Send Contact Request. Do not automatically open microphone or begin transmitting on code entry.
- Clear states: empty, invalid format, not found/indistinguishable private destination, access required, blocked/restricted, offline, resolving, available and connected.
- Recent code history and favorites are private to the account, removable by the user and synced only under authenticated access.
- TalkBack labels, large touch targets, system font scaling, reduced-motion support and clear focus/error behavior.

Orb Home integration:
- Add a visible Tune In / keypad affordance near the Orb and primary PTT action.
- Tapping it opens the dedicated Tune In workflow; show the currently selected destination/code in the Orb context when applicable.
- Preserve the Orb's approved visual design and existing communication-state hierarchy. Do not make the orb itself a tiny text field or require typing into an animated element.
- Active transmission still requires explicit press-and-hold PTT after destination selection and authorization.

### Network behavior and authorization
The client submits a normalized code to an authenticated lookup API. The server resolves the code within the active CHIRP Band version, applies visibility and anti-enumeration policy, and returns a minimal destination descriptor plus permitted next actions. A separate join/connect request checks current authorization and obtains a session token/lease. Never treat possession or knowledge of a Chirp Code as permission to join, listen or transmit. Re-check access when membership, blocking, subscription or moderation state changes. Cache only safe public descriptors with bounded TTL; never cache authorization as durable truth.

### Acceptance criteria
1. A user can open Tune In from Home/Orb and enter a valid Chirp Code manually.
2. Input validation and normalization match the documented versioned code specification.
3. Lookup resolves supported destination types without exposing private identity/location data.
4. Knowledge of a code alone never bypasses contact, channel, party, block, moderation or subscription permissions.
5. User must explicitly select an action and explicitly press PTT; code entry never activates microphone capture.
6. Invalid, unavailable, private and restricted outcomes are safe, understandable and do not enable account enumeration.
7. Favorites/recent codes support user-controlled deletion and authenticated synchronization.
8. Orb integration preserves accessibility and the approved visual hierarchy.


### Nationality and home-country profile flags

Allow each member to optionally select and display two distinct country flags:
- **Nationality flag:** the nationality or national identity the member chooses to represent.
- **Home-country flag:** the country the member considers home.

These are self-declared profile attributes. Do not infer them from GPS, IP address, SIM/carrier, language, payment method, identity-provider claims or account registration location. Do not treat a flag as proof of citizenship, legal residence, immigration status or eligibility.

**Selection and editing**
- Provide a searchable country selector with official country names, flag artwork and ISO 3166-1 alpha-2 codes. Use a maintained, licensed country/flag dataset and document its source and update process.
- Store nationality and home country as separate optional fields. Support a not-set state; do not force either selection.
- Users may edit either value at any time. Do not assume nationality and home country must match.
- The data model should allow multiple nationality selections in a future-compatible way, while the initial UI may expose one primary nationality flag. Do not silently discard additional nationality data if multi-nationality support is later enabled.

**Display and privacy**
- Display enabled flags in the profile and a compact flag indicator in the user bar beside the avatar or username, with clear accessible labels such as “Nationality: Canada” and “Home country: Jamaica.”
- Provide independent visibility controls for nationality and home-country flags, including hide/show options. Respect the same privacy rules in search results, contact lists, channels, broadcasts and other user bars; hidden values must not leak through secondary surfaces or APIs.
- Never use flags to infer ethnicity, political views or other sensitive attributes, to rank users, or to determine access, moderation, discovery or subscription eligibility.
- Flags are decorative identity preferences, not verification badges. Do not use official seals or other government insignia as substitutes for country flags.
- Provide TalkBack descriptions and text labels; do not rely on flag imagery alone because flags may be difficult to distinguish or may render inconsistently.

**Acceptance criteria**
1. A member can set, change or clear nationality and home-country values independently.
2. Either value may remain unset, and each has an independent visibility preference.
3. Profile and user-bar displays show only values the member has chosen to disclose.
4. Hidden values are omitted from all relevant API responses and secondary UI surfaces.
5. Country names and ISO codes remain consistent across the selector, profile and user bar.
6. The feature does not infer or verify citizenship/residence and does not use flags for access or ranking decisions.


### CHIRP user bar and account hub

The persistent Home user bar is the entry point to account identity, preferences, membership and optional extensions. It must remain visually subordinate to the approved CHIRP Orb and preserve the existing premium dark-first design language.

The user bar opens these destinations:
- **Profile:** avatar, display name, username, bio, Chirp Number, nationality and home-country flags, profile visibility.
- **Sign in / Sign out:** supported identity-provider sign-in, linked accounts, active sessions, secure sign-out and session revocation.
- **User preferences:** presence, notifications, privacy/discoverability, audio routing, region and Chirp Blast preferences.
- **Settings:** appearance, accessibility/reduced motion, permissions, security, support and app information.
- **Subscriptions:** Free/Plus/Pro comparison, current entitlement, purchase, restore, renewal and cancellation guidance.
- **Add-on library:** browsable catalog of optional themes, profile layouts, animated emoji/reaction packs, audio packs and creator/broadcast enhancements.

Add-ons must declare compatibility, entitlement tier, price or free status, permissions, data use, version and publisher. Install/enable/disable/update/remove lifecycle must be explicit. No add-on may inject executable code, bypass permissions, access private data outside its declared scope, alter PTT authorization or replace/redesign the trademarked Orb. Paid add-ons require transparent pricing and server-side entitlement validation. Users retain control over notifications, data and purchased entitlements subject to store rules.

Prototype screens may preview these destinations, but must label unavailable account, billing, server and add-on lifecycle actions as not yet connected. Never simulate successful authentication or purchases.


### Contact portraits fused into the CHIRP Orb

The Orb may visually focus on a selected contact using that contact's approved profile photo. The portrait is integrated into the existing Orb energy chamber—not displayed as a detached avatar or replacement graphic—and participates in the Orb's established breathing/pulse animation, lighting, glass treatment and signal-state color response.

- Contacts have profile photos, display names and stable account identities. Users can choose a contact as the current Orb focus.
- Clip portrait imagery to a circular/soft-glass viewport within the Orb's inner chamber. Blend with subtle energy tint, edge illumination and the existing nucleus/ring effects while keeping the person's face recognizable.
- Preserve the trademarked Orb's outer geometry, telemetry rings, satellites, proportions, palette logic and state hierarchy. The portrait is a content layer, not a redesign.
- The Orb must support no-photo fallback, loading/error fallback, image replacement/removal, aspect-ratio cropping and safe decoding of large images.
- Portrait selection is explicit and permission-scoped. Use Android's system photo picker; do not request broad media-library access for a single selection.
- Only show a contact photo to users authorized to view that contact's profile. Respect profile visibility, blocks and account deletion. Do not use a portrait to infer identity or sensitive traits.
- Provide accessible text identifying the focused contact; do not rely on the image alone. Reduced-motion mode must use a static portrait treatment without pulsing/rotation effects.
- Contact photo data and selection must eventually sync through the authenticated profile/contact service; local prototype persistence is not the production source of truth.

**Acceptance criteria:** selecting a contact photo renders it inside the existing Orb chamber; the portrait follows the Orb's pulse/energy treatment; removing it restores the original Orb; the original Orb structure remains intact; large/invalid images fail safely; reduced-motion and TalkBack remain supported; access checks prevent unauthorized portrait display.


### Contact carousel and animated Orb focus behavior

The Home surface includes a horizontally browsable contact-photo strip. Each saved contact is represented by a circular profile-photo thumbnail (or an initial fallback), display name and clear selected state. Selecting a contact crossfades the existing Orb composition to that contact's portrait; the portrait is rendered inside the Orb's inner energy chamber and remains part of its pulse/energy treatment. The Orb's outer geometry and approved visual identity remain unchanged.

The Android prototype supports locally saved contact entries, photo selection through the system Photo Picker, selecting an Orb focus, replacing/clearing a selected contact photo and removing a contact. Images are decoded with downsampling to reduce memory pressure. Contact metadata and photo URI references are stored locally for this prototype only.

Production requirements remain: authenticated contact discovery and requests, stable server identities, server-authorized profile-photo access, profile visibility/block/deletion enforcement, account-bound photo storage and synchronization, offline/loading/error states, and a real-time caller/group participant focus source. A locally saved entry is not yet a verified CHIRP account contact.


### Connection-stage animation and account authentication implementation

The Home Orb now has explicit visual stages for Connecting, Authenticating, Establishing, Connected, Complete and Disconnected. A luminous progress arc advances with stage changes and a short completion halo marks the completion stage. The Home includes a labeled preview sequence for visual review only. Production session/auth events—not elapsed timers—must drive these states.

The repository now includes an initial TypeScript/Fastify authentication API foundation with email/password registration and login, Argon2id password hashing, server-side Google ID-token verification, Facebook access-token validation, Telegram OIDC ID-token validation, stable provider-subject mapping, permanent CHIRP Number assignment, short-lived access tokens, rotating refresh tokens and session revocation. Android now has an email/password registration/login screen and encrypted local session storage backed by Android Keystore.

**Provider implementation status:** Android Google Credential Manager sign-in, Facebook Login SDK sign-in and Telegram OIDC Authorization Code + PKCE browser handoff are now connected to server token-validation/exchange endpoints. They require registered provider credentials, exact redirect configuration and a deployed HTTPS API. Email verification, password recovery, explicit provider link/unlink, device management and account deletion remain outstanding. Do not describe the authentication system as production-ready until these flows and security tests are complete.


### Home screen — Main Activity Feed directly beneath the Orb

The Home screen must include the primary **Main Activity Feed immediately below the official CHIRP Orb**. This is a core Home-screen region, not a separate tab or a screen users must navigate away to find.

- Preserve the hierarchy: CHIRP header/user bar → Orb and current contact focus/status → **Main Activity Feed directly beneath the Orb**.
- The feed is the central stream for relevant activity from the user's CHIRP circle: contact updates, channel/party activity, invitations, replies/reactions and other supported social/communication events.
- Feed entries should show clear author identity, avatar/flag where visibility permits, event/content, timestamp and relevant action affordances. Support text posts and interactive Chirp Code references; valid channel codes render as branded clickable references and open a safe preview before any explicit join/request action.
- Provide a clear composer entry point for the user's own update/post. Publishing must have an explicit action and truthful success/error/offline states.
- Support loading, empty, refresh, pagination, offline, deleted/expired content, blocked/muted users and moderation/report states. Do not fabricate activity or display prototype placeholders as live network events.
- Respect account privacy, audience selection, blocks, mutes, visibility and server authorization. Private channel/party metadata must never leak into a feed item visible to unauthorized users.
- Keep the Orb visually dominant and preserve its approved liquid-droplet identity. Feed cards begin directly below it, use the existing premium dark CHIRP visual language, and remain readable on compact phone screens. Avoid placing another large hero/header between the Orb and feed.
- The first implementation may use clearly labeled local/demo data only if the UI identifies it as preview content. Production feed delivery requires authenticated backend event/post APIs, pagination, authorization and moderation controls.

**Acceptance criteria:** Home visibly renders the Main Activity Feed immediately below the Orb; the feed scrolls naturally with the Home content; feed actions do not disrupt Orb/PTT controls; empty/loading/offline/error states are distinct; interactive Chirp Codes resolve only through authorized APIs and never auto-join or activate the microphone; accessibility and compact-screen layouts are verified.
