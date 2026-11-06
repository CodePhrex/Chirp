# Android Build and Prototype Guide

## Current deliverable

The initial Android client foundation is a native Kotlin/Jetpack Compose application. It currently contains a premium CHIRP home screen and a visual orb prototype with selectable preview states.

**This is not yet a voice client.** It does not request microphone permission, capture audio, connect to a server, send notifications, or establish WebRTC sessions. The "Transmitting · Demo" state is explicitly labeled as a visual preview.

## Toolchain

- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21 and matching Compose compiler plugin
- Android SDK platform 35
- Minimum Android API 26

## Build locally

Open the repository in a current Android Studio release with Android SDK 35 installed. Configure Gradle to use JDK 17 and Gradle 8.9, then run:

```bash
gradle --no-daemon testDebugUnitTest
gradle --no-daemon lintDebug
gradle --no-daemon assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The debug application ID is `com.codephrex.chirp.debug`.

## Build through GitHub Actions

The workflow at `.github/workflows/android.yml` builds and tests on pushes to `main` and `feature/**`, and on pull requests targeting `main`.

After a successful run:
1. Open the repository's **Actions** tab.
2. Select the **Android CI** workflow run.
3. Download the `chirp-debug-apk` artifact.
4. Transfer the APK to an Android device and install it. Android may ask you to allow installation from the app used to open the APK.

The artifact is a development build and is not a signed production release.

## Orb preview controls

The Home screen includes a connection-sequence preview: Connecting → Authenticating → Establishing → Connected → Complete. It animates a state-driven progress arc and a completion halo, then settles into Connected. This is a visual preview only and does not start a network session. Additional state chips remain available for Ready, Listening, Receiving, Requesting, Transmitting Demo, Busy, New Activity, Connection Issue, Disconnected and Private Party.

A low-contrast CHIRP wordmark watermark sits behind the Orb. It is a temporary typographic treatment, not the final approved logo artwork. The reduced-motion switch freezes decorative and connection-transition motion. Validate announcements and focus order on a physical device with TalkBack enabled.

## Authentication API

A first server foundation lives under `server/`. It supports email/password registration and login plus server-side token validation endpoints for Google, Facebook and Telegram. The Android account screen is available from **My CHIRP → Sign in / Sign out**. Email/password calls the API when configured; session tokens are encrypted using Android Keystore-backed AES-GCM storage.

For local Gradle builds, add these non-secret properties to `~/.gradle/gradle.properties`:

```properties
CHIRP_API_BASE_URL=https://api.your-chirp-domain.example
CHIRP_GOOGLE_SERVER_CLIENT_ID=your-google-web-client-id
CHIRP_FACEBOOK_APP_ID=your-meta-app-id
CHIRP_FACEBOOK_CLIENT_TOKEN=your-meta-client-token
CHIRP_TELEGRAM_CLIENT_ID=your-telegram-login-client-id
CHIRP_TELEGRAM_REDIRECT_URI=chirp://auth/telegram/callback
```

Deploy the API and PostgreSQL using `server/README.md`, apply `server/migrations/001_auth.sql`, and configure the server-side secrets from `server/.env.example`. Never place provider client secrets or JWT signing secrets in the Android app or repository.

Google Credential Manager, Facebook Login SDK and Telegram OIDC Authorization Code + PKCE are now wired to the API client. They remain inactive until provider IDs/secrets and redirect configuration are registered and supplied through local Gradle properties/server environment. Provider secrets belong only on the server. Email verification, password reset and explicit provider linking/unlinking are still outstanding.

## Next implementation work

1. Add navigation, application-level state holder and real event mapping.
2. Implement authentication and backend connectivity.
3. Implement direct one-to-one WebRTC audio and authoritative PTT floor control.
4. Replace demo orb state selection with verified communication events.
5. Add Android notification channels and compliant background communication behavior.
6. Expand UI/instrumentation and accessibility tests on physical devices.
