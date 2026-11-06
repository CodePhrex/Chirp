# CHIRP Orb Experience Specification

**Status:** OFFICIAL CHIRP BRAND STANDARD — user-approved liquid-droplet Orb; renderer implementation updated, CI and device visual verification pending  
**Target phase:** G1 Android shell and identity, with live communication bindings added in G2/G3 and background notifications in G5.

## Official brand approval and visual reference

The user has explicitly approved the generated CHIRP Orb concept artwork showing the glossy, high-tech blue/cyan liquid-droplet forms across idle, transmitting, receiving, active-connection, transition and relaxed states. This concept is the canonical visual reference for the CHIRP Orb and supersedes prior rigid/glass-sphere interpretations.

**Canonical appearance:** dark navy/near-black environment; deep cobalt-blue translucent liquid body; brilliant electric-cyan rim and internal highlights; glossy reflective/refraction-rich surface; smooth organic droplet silhouette at rest; expressive but controlled fluid deformation during two-way communication.

**Brand governance:**
- Treat this visual direction as official CHIRP branding across Home, feed/channel context, active communication screens, onboarding and future promotional/product imagery.
- Preserve the same material, lighting language, palette, silhouette character and fluid-motion vocabulary across all surfaces. Do not introduce alternate orb styles, unrelated colors, cartoon droplets or generic blob shapes.
- State-specific deformation may vary, but the Orb must remain recognizably the same CHIRP liquid entity and settle back to the approved natural resting form.
- The approved concept board is a visual reference, not a production-ready source asset. Do not crop a poster panel and represent it as the final reusable app asset. Create a clean standalone master Orb asset/render and implementation from this specification while matching the approved reference.
- Do not alter the approved design direction without explicit user approval.

## Purpose

The CHIRP Orb is a signature, animated in-app communication display and notification prompter. It communicates the app's current state at a glance, gives users a consistent visual anchor, and provides an accessible route into relevant communication actions. It is not merely a decorative microphone button.

## Official visual direction — high-tech liquid droplet

**The official CHIRP Orb direction is now a high-tech, water-droplet-like liquid form.** This supersedes the previous mostly rigid spherical/glass-orb treatment. The approved concept is a luminous, dimensional droplet with a glossy transparent/liquid-glass surface, deep blue/cyan inner energy, realistic refraction and restrained signal lighting. It must feel like intelligent fluid energy—not a cartoon water drop, generic blob, or unrelated redesign.

- **Natural/resting silhouette:** a balanced, smooth, near-spherical liquid droplet with subtle organic tension and a clean luminous contour. This is the Orb's calm home shape.
- **Transmission deformation:** while voice is actively moving through CHIRP, the liquid body visibly bends, contours, skews, compresses, stretches and ripples. Use controlled asymmetry and elastic surface tension; deformation should feel physically coherent and premium.
- **Two-way exchange:** receiving and transmitting should create responsive, alternating deformations. Incoming voice energy travels into/through the droplet; outgoing voice energy pushes outward. When both sides exchange rapidly, the Orb may flow continuously between the two responses rather than snapping between presets.
- **Pulse and surface detail:** use subtle internal light currents, refractive highlights, ripples, traveling wave fronts and occasional tiny liquid particles/splashes only when justified by signal intensity. Avoid visual noise and excessive detached particles.
- **Recovery:** when transmission/receiving activity ends, the liquid surface eases naturally back into its relaxed resting shape with damped oscillation. It must settle smoothly without a hard reset, abrupt morph or endless wobble.
- **Identity continuity:** preserve the approved CHIRP palette, dark-first premium styling, recognizable luminous core and signature Orb presence. The droplet deformation is an evolution of the official Orb, not a replacement with a different symbol.
- Pair every color/animation state with text and/or an icon; color and motion alone must never convey meaning.
- Scale gracefully across supported phone sizes, font scaling and display settings.

## Liquid motion choreography

Treat the Orb as a continuous fluid body with a stable resting form and state-driven deformation parameters. Do not simply swap among unrelated static shapes.

1. **Idle / relaxed:** slow, low-amplitude breathing; surface is smooth and stable.
2. **Connecting:** a subtle inward draw or gentle vertical elongation, with a controlled signal ripple indicating a connection attempt.
3. **Requesting floor:** small contained ripples gather toward the core; no claim of transmission yet.
4. **Transmitting:** the droplet compresses and stretches in a voice-responsive rhythm; luminous pressure waves travel outward from the core/surface. Amplitude follows safe audio-envelope metadata, not raw audio.
5. **Receiving:** incoming wave fronts travel inward; the contour flexes and rolls in response to permitted receive-level metadata.
6. **Back-and-forth exchange:** alternate and blend inward/outward wave energy. The body can lean, skew or form temporary fluid lobes in the direction of the active energy, with smooth interpolation rather than abrupt state cuts.
7. **Busy / interrupted:** motion is restrained and clearly distinct; settle or hold a low-energy contour rather than implying the local user is transmitting.
8. **Return to rest:** release deformation progressively using damped spring/easing behavior. The Orb returns to the exact natural relaxed silhouette and its idle breathing state.

Motion must be driven by verified communication/session events and safe audio-level envelopes. It must not invent activity, infer a live transmission from a pressed button, or make the animation a prerequisite for microphone start/stop. Use bounded deformation and frame work so the Orb remains stable on mid-range Android devices.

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

## Fluid animation implementation requirements

- Implement deformation as a small set of composited, GPU-friendly layers or a controlled custom shape/path; avoid expensive per-frame bitmap filters, unbounded particle systems or repeated large allocations.
- Interpolate between deformation targets continuously. Use spring/damped recovery for natural settling, with clamped amplitude and a deterministic resting shape.
- Drive outgoing and incoming energy from separate event/envelope inputs so the renderer can distinguish transmit from receive and blend rapid turn-taking.
- Keep the renderer presentation-only. Audio capture, WebRTC, signaling, floor control and authorization remain outside the Orb composable.
- When audio metadata is unavailable, use restrained state-based motion; never fabricate a detailed waveform or claim audio activity.
- Reduced-motion mode uses the natural droplet silhouette with minimal or no deformation and static text/icon status.
- Add screenshot/Compose UI previews for each canonical state plus rapid transmit/receive alternation and recovery-to-rest. Add deterministic motion tests for state transitions and ensure lifecycle/background pause behavior.
- Keep all existing immediate PTT release, mute, disconnect and leave-session guarantees. Fluid settling may stop immediately when safety-critical controls require it.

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


## Renderer implementation update (2026-11-06)\n\nThe renderer on `feature/orb-liquid-redesign` has been updated to better follow this approved specification: an asymmetric droplet with a narrowed liquid crown and weighted lower volume, deep translucent cobalt volume, refractive cyan current, layered specular reflections, a thin rim highlight, directional transmit/receive wave fronts, restrained connection progress, and spring-interpolated state recovery. Optional `transmitLevel` and `receiveLevel` inputs accept bounded 0–1 safe envelope metadata; without metadata the renderer remains restrained and state-driven. The composable remains presentation-only and does not control microphone or floor authority.\n\nThis is an implementation iteration, not a claim of pixel-perfect matching to the approved concept board. CI, screenshot review across canonical states, reduced-motion checks and mid-range Android performance validation must pass before the renderer is marked complete.\n\n## Connection handshake animation extension

The connection lifecycle now has explicit presentation states: CONNECTING, AUTHENTICATING, ESTABLISHING, CONNECTED, COMPLETED and DISCONNECTED. The Orb renders a state-driven progress arc that advances as the connection stage changes. COMPLETED triggers a single expanding green completion halo; CONNECTED remains the stable post-completion state. State text and TalkBack descriptions remain available and reduced-motion suppresses animated progress/completion effects.

The Home screen includes a clearly labeled visual preview sequence. This preview is not a network operation and must never be wired to microphone or session claims. Production state changes must be emitted by the authentication/session/signaling services; never advance stages merely because a timer elapsed. Failure, timeout, cancellation and disconnect must transition to ERROR or DISCONNECTED based on actual operation results.

Acceptance: the stage order is covered by unit tests; every state has a non-color text equivalent; the completion halo only follows a confirmed success event in production; reduced-motion is respected; no visual transition delays disconnect, mute or microphone-stop.


## Official Orb category system (2026-11-06)

CHIRP supports an extensible Orb family. Water / Liquid Drop remains the default and primary brand identity. Other categories are selectable per contact; each keeps the shared CHIRP cobalt/cyan palette, translucent material, refractive highlights, accessibility semantics, and the same state-driven communication choreography.

| Category | Initial selectable designs | Visual language |
|---|---|---|
| Water | Liquid Drop, Wave Form | Droplets, fluid contours and layered waves |
| Fire | Flame Core, Smoke Spiral | Flame silhouette, vapor trails and rising smoke |
| Hypercube | Tesseract, Frequency Grid | Nested dimensional geometry and frequency lattice |
| Plasma | Plasma Core, Magnetic Field | Charged core, electrical arcs and magnetic structures |
| Wind | Wind Vortex, Air Ribbon | Atmospheric vortex and flowing ribbons |
| Crystal | Prism, Crystal Shards | Faceted refractive forms and geometric fragments |

### Personalization and persistence

- Each contact stores a stable `orbStyleId`; missing or unknown IDs resolve safely to `liquid_drop`, preserving compatibility with existing saved contacts.
- Users select a category and an individual design within it independently for each contact.
- Existing per-contact color, size and wallpaper customization remains available.
- Style selection changes presentation only; it does not change microphone, PTT, floor-control, signaling or session behavior.
- New categories and styles are additive and must not change existing contacts' default.

### Category-family acceptance criteria

1. Each category has a distinct silhouette or geometric language, not merely a recolor.
2. Every design responds to the same communication states and recovery behavior.
3. Transmit waves remain outward and receive energy inward across all categories.
4. Reduced-motion, TalkBack descriptions and contact customization continue to work.
5. Unknown persisted style IDs fall back to Water / Liquid Drop without data loss.
6. CI and screenshot review must verify all six categories before the category renderer is considered production-complete.


## Signature Orb visibility and profile simplification (2026-11-06)

- The Water / Liquid Drop signature is the unconditional home-screen fallback, including when no contact is selected.
- The droplet occupies a larger share of its home-screen canvas, with a brighter refractive shoulder, stronger specular highlight and a more legible cobalt depth gradient.
- Contact-selected Orb variants remain supported; Liquid Drop is the default when the saved style is absent or invalid.
- Profile identity uses one optional self-declared nationality flag. The redundant Home Country field has been removed from the profile editor and user bar. Existing stored home-country preferences are ignored; they do not affect the retained nationality value.
- Visual acceptance requires a clearly visible asymmetrical droplet at idle on a clean dark background, without requiring a selected contact, plus distinct transmit/receive/connecting states.
