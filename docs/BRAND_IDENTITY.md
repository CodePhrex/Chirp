# CHIRP Brand Identity and Trademark Artwork Standard

**Status:** OFFICIAL USER-APPROVED CHIRP BRAND STANDARD  
**Applies to:** Android launcher icon, adaptive icon, app splash screen, store listing artwork, website, social profiles and future CHIRP promotional materials.

## Official CHIRP icon family

The user has explicitly approved the CHIRP icon concepts generated on 2026-11-06. They are now the official visual direction for the CHIRP app icon family and brand artwork.

The approved icon language is:
- A luminous, high-tech blue liquid Orb with a glossy, translucent, refractive surface.
- Deep cobalt/navy body with brilliant electric-cyan and blue edge lighting.
- Fluid energy and elegant signal movement surrounding or within the Orb.
- Premium dark navy/near-black environment with controlled highlights.
- A distinctive CHIRP wordmark treatment where the composition includes the wordmark.

The approved icon family includes:
1. Primary rounded-square launcher icon: the CHIRP Orb as the central mark, with the approved CHIRP wordmark where legibility permits.
2. Compact circular/small-size mark: Orb-only treatment, without small text that would become illegible.
3. Adaptive launcher icon: foreground Orb artwork and a coordinated dark background, designed to remain legible under Android launcher masking.
4. Splash-screen identity: signature Orb as the hero visual, with CHIRP wordmark and approved dark blue/cyan environment.

## Brand governance

- These approved concepts are the canonical reference for CHIRP icon and splash artwork. Do not substitute generic spheres, unrelated droplets, alternate palettes, or a different visual identity without the user's explicit approval.
- Preserve the established liquid-droplet Orb design standard in `ORB_EXPERIENCE.md`. Icon artwork and in-app Orb rendering must feel like the same CHIRP entity.
- Keep the icon readable at small launcher sizes. Avoid relying on fine text, tiny particles, thin orbital lines or complex backgrounds for recognition.
- Create production-ready, standalone master assets from the approved concept direction. A promotional concept board/mockup is not itself a final launcher asset; do not crop the phone or icon panel out of a mockup and ship it as the app icon.
- Export Android adaptive foreground/background layers and legacy density assets from a clean master. Verify safe zones, launcher masks, transparency, contrast and small-size rendering.
- The five-second branded splash screen should feature the official signature Orb and wordmark. It must remain visible for a minimum of five seconds, then transition to the real app startup destination. It must not imply that a connection or authentication succeeded when it has not.
- Splash timing must not delay critical actions or interfere with authentication deep links, process restoration, accessibility, or Android startup requirements.

## Legal trademark note

This document records the user's approval of the CHIRP artwork as the official brand/trademark design standard for the project. It does not represent a trademark search, legal clearance, registration, or a determination of enforceable trademark rights. Before commercial launch, conduct appropriate name/logo clearance and consult qualified trademark counsel regarding filing and protection in intended markets.

## Implementation status

Approval of the artwork direction is complete. Production asset exports and Android integration are separate engineering deliverables and must not be reported as complete until committed, built, and verified.