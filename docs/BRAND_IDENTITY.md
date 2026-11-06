# CHIRP Brand Identity and Trademark Artwork Standard

**Status:** OFFICIAL USER-APPROVED CHIRP BRAND STANDARD

## Official CHIRP icon family

The user explicitly approved the CHIRP icon concepts generated on 2026-11-06. They are the official visual direction for the CHIRP app icon family and brand artwork.

- Primary launcher identity: luminous high-tech blue liquid Orb on a deep navy field.
- Compact mark: Orb-only treatment with no illegible small text.
- Android adaptive icon: the signature Orb as foreground artwork over a coordinated dark navy background.
- Splash identity: signature Orb, CHIRP wordmark and electric-cyan loading progression.

## Visual governance

- Preserve the glossy, translucent, refractive liquid material; deep cobalt/navy body; brilliant electric-cyan/blue highlights; premium dark environment.
- Keep the icon recognizable at small sizes. Do not rely on tiny typography, particles or thin details.
- The icon and splash must match the approved liquid-droplet Orb identity in `ORB_EXPERIENCE.md`.
- The approved promotional concept board is a reference, not a production asset. Do not crop its phone or icon panel and ship it.
- Any simplified vector fallback must preserve the liquid-Orb silhouette and must not be described as the final high-fidelity master artwork.
- Do not introduce alternate palettes, generic spheres, cartoon droplets or unrelated symbols without explicit user approval.

## Splash behavior

- Display the signature Orb, CHIRP wordmark, tagline and a visible loading progression bar.
- Keep the branded splash visible for a minimum of five seconds on a normal cold launch.
- Show truthful local startup phases (for example local profile/preferences, workspace preparation and UI readiness).
- Do not claim server connectivity, authentication, account sync, microphone readiness or live voice unless those operations actually complete.
- The splash must not interfere with auth callbacks, accessibility, process restoration or safety-critical communication controls.

## Legal trademark note

This records the user's approval of the artwork as CHIRP's official brand design standard. It is not a trademark search, legal clearance, registration or determination of enforceable trademark rights. Before commercial launch, conduct name/logo clearance and consult qualified trademark counsel about filing in intended markets.

## Implementation status (2026-11-06)

- Brand direction approved.
- Initial vector Orb launcher mark and Android adaptive icon resource added.
- Compose splash experience added with a five-second minimum and visible progress.
- Home header, primary surfaces and navigation colors refreshed to the official navy/cyan language.
- The current in-app `ChirpOrb` renderer still needs its separate liquid-deformation implementation to match the approved high-fidelity reference. The vector launcher is a simplified initial app mark, not the final standalone master artwork.
- Build and device verification remain pending.