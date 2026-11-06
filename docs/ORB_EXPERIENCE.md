# CHIRP Orb Experience Specification

**Status:** Approved product direction; implementation pending  
**Target phase:** G1 Android shell and identity, with live communication bindings added in G2/G3 and background notifications in G5.

## Purpose

The CHIRP Orb is a signature, animated in-app communication display and notification prompter. It communicates the app's current state at a glance, gives users a consistent visual anchor, and provides an accessible route into relevant communication actions. It is not merely a decorative microphone button.

## Visual direction

- Dimensional, glass-like orb with a luminous blue/cyan core and restrained outer energy rings.
- Premium dark-first styling consistent with CHIRP's design tokens.
- Subtle depth, glow, gradients and fluid motion; avoid excessive particles or visual noise.
- Keep the orb recognizable and consistent across Home and communication surfaces.
- Pair every color/animation state with text and/or an icon; color alone must never convey meaning.
- Scale gracefully across supported phone sizes, font scaling and display settings.

## State model

The UI must render from a single, explicit orb state model driven by application events. Suggested states:

| State | Visual behavior | User-facing meaning |
|---|---|---|
| IDLE | Slow, low-amplitude breathing pulse | CHIRP is ready |
| CONNECTING | Smooth rotating orbital ring | Connecting |
| LISTENING | Expanding, low-intensity concentric waves | Listening / receiving session audio |
| RECEIVING | Rhythmic light response synchronized to permitted audio-level metadata | Someone is speaking |
| REQUESTING_FLOOR | Small orbiting progress indicator | Requesting the talk floor |
| TRANSMITTING | Bright core and outward energy waves | Your microphone is live |
| BUSY | Brief restrained amber pulse, then stable busy treatment | Another person is speaking |
| NOTIFICATION | Short glow/bounce sequence, then return to prior state | New activity needs attention |
| ERROR | Controlled red/amber pulse with persistent text | Connection or microphone issue |
| PRIVATE_CONTEXT | Subtle protected/locked ring layered over the current communication state | Private channel/party context |

The state model must distinguish a session that is merely connected from one that is actively capturing or transmitting microphone audio. Never show TRANSMITTING until the backend has granted the speaking floor and the local audio pipeline confirms transmission is active.

## Notification prompter

The orb may show a concise prompt adjacent to or beneath it, for example:
- "Alex is calling."
- "You've been invited to a private party."
- "New activity in General."
- "Requesting the talk floor…"
- "You're live."
- "Reconnecting…"

Prompts must be actionable where appropriate. Tapping the orb opens or focuses the relevant CHIRP screen. A compact expanded panel may expose context-safe actions such as return to active session, mute/unmute when supported, open invitation, or dismiss a non-critical prompt. Destructive or privacy-sensitive actions require clear labels and confirmation where appropriate.

Notification priority, grouping, quiet hours and do-not-disturb behavior must be defined with the notification subsystem. Avoid repeatedly announcing the same event.

## Motion and performance

- Use native Jetpack Compose animation APIs for the first implementation.
- Use Canvas/draw primitives only where they materially improve the orb's visual quality.
- Keep animation state declarative and driven by a lifecycle-aware state holder (ViewModel/StateFlow or equivalent).
- Pause or reduce decorative animation when the UI is not visible, the app is backgrounded, or reduced-motion is enabled.
- Avoid continuous expensive particle simulations; prefer lightweight composited layers and bounded animation work.
- No animation may delay PTT release, mute, leave-session, or microphone-stop behavior.
- Audio-reactive visuals must consume safe level/envelope metadata only; do not retain or expose raw audio for animation.

## Accessibility and TalkBack

- Provide a meaningful accessible name and state description, such as "CHIRP communication status, transmitting".
- Announce meaningful state transitions, not animation frames or repeated pulse updates.
- Use polite announcements for routine status and higher-priority accessibility announcements only for urgent incoming-call or failure events, following Android accessibility guidance.
- Ensure all orb actions are independently reachable and operable with TalkBack, keyboard/switch access and large touch targets.
- Respect system font scaling, contrast settings and reduced-motion preferences.
- Provide non-visual equivalents for every visual notification and state.
- Do not make the orb itself the only way to reach a critical action.

## Android integration boundaries

- Initial delivery is an in-app Compose component on Home and active communication screens.
- Android notification channels and foreground-service notifications remain the reliable system-level surfaces when CHIRP is backgrounded.
- A floating orb over other apps is explicitly out of scope for the first release. System bubbles or overlay behavior would require a separate product decision, Android permission/platform review and security/privacy assessment.
- Push notifications are signaling/alerting only; they do not transport live voice.
- Microphone capture and foreground-service behavior remain governed by Android permissions and lifecycle policy.

## Proposed implementation contract

Create a small UI-facing state type (for example, `OrbState`) and a presentation model (for example, `OrbUiModel`) that contains:
- current communication state;
- optional short prompt;
- optional associated destination/action;
- privacy-context indicator;
- accessibility label/state description;
- whether animation should be reduced or paused.

Keep event-to-state mapping outside the composable. The composable renders state and emits explicit user intents; it must not own microphone, WebRTC, signaling, notification, or PTT-floor business logic.

## Acceptance criteria

1. Orb renders consistently on Home and active communication surfaces.
2. Every defined state has a distinct but restrained visual treatment and a readable text/icon equivalent.
3. State changes are driven by a testable state holder, not ad-hoc animation flags in UI.
4. TRANSMITTING is impossible before authoritative floor grant and confirmed local media transmission.
5. Notification prompts navigate to the correct destination and can be dismissed where safe.
6. TalkBack announces meaningful state changes once without announcing animation frames.
7. Reduced-motion and background lifecycle behavior are tested.
8. PTT stop/release and leave-session actions remain immediate regardless of animation state.
9. UI tests cover all states; accessibility checks cover labels, semantics, focus order and touch targets.
10. No floating-over-other-apps overlay is introduced without a separate approved design and platform review.

## Delivery sequence

- **G1:** Build the visual orb, state model, Home placement, static/demo states, accessibility semantics, reduced-motion handling and UI tests. Demo states must be clearly isolated from production communication events.
- **G2/G3:** Connect requesting/granted/transmitting/receiving/busy/connecting states to real PTT, WebRTC and channel/party events.
- **G5:** Connect background notification prompts and supported foreground-service status. Preserve Android system notification behavior when the in-app orb is not visible.


## Connection handshake animation extension

The connection lifecycle now has explicit presentation states: CONNECTING, AUTHENTICATING, ESTABLISHING, CONNECTED, COMPLETED and DISCONNECTED. The Orb renders a state-driven progress arc that advances as the connection stage changes. COMPLETED triggers a single expanding green completion halo; CONNECTED remains the stable post-completion state. State text and TalkBack descriptions remain available and reduced-motion suppresses animated progress/completion effects.

The Home screen includes a clearly labeled visual preview sequence. This preview is not a network operation and must never be wired to microphone or session claims. Production state changes must be emitted by the authentication/session/signaling services; never advance stages merely because a timer elapsed. Failure, timeout, cancellation and disconnect must transition to ERROR or DISCONNECTED based on actual operation results.

Acceptance: the stage order is covered by unit tests; every state has a non-color text equivalent; the completion halo only follows a confirmed success event in production; reduced-motion is respected; no visual transition delays disconnect, mute or microphone-stop.
