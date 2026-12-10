# PASHXXX

Native Android TV / Google TV video application built with Kotlin, Jetpack Compose and AndroidX Media3.

## Current native catalogue foundation: 0.5.3 (versionCode 11)

- PASHXXX launcher identity and application ID: `com.smart222tech.pashxxx`.
- Native Compose catalogue layout with selectable Home / Catalogue / Favorites sections, video-card, details and Media3 playback foundations.
- D-pad-focusable sidebar items with an animated, high-contrast focus outline.
- Android TV / Google TV launcher entry point and landscape-first layout.
- Explicit empty-catalogue state until an authorized metadata and playback feed is configured.
- No fake sample videos or fabricated stream URLs.

## Important integration requirement

A real catalogue needs a provider/API/feed that explicitly permits displaying its posters and descriptions and playing its media URLs. The current catalogue repository is intentionally empty. The browser activity and its menu entry have been removed. The app uses a native Android TV interface with Home, Catalogue, Favorites and Settings. The catalogue remains empty until an authorized metadata and playback feed is configured.

The app will not scrape sites, bypass DRM, authentication, paywalls, age checks, region restrictions, anti-bot controls or provider terms. Only lawful, authorized sources and user-provided media URLs should be integrated.

## Build

GitHub Actions workflow: **Build PASHXXX APK** (artifact: `PASHXXX-v0.5.3-debug`, retained for 90 days).

The workflow verifies the APK archive and checks the embedded application ID, version name and version code before uploading it.

- Application ID: `com.smart222tech.pashxxx`
- Kotlin namespace (kept stable for Activity compatibility): `com.smart222tech.pasha18tv`
- Version: `0.5.3` (versionCode 11)
- Minimum Android: API 23
- Target Android: API 35
- JDK: 17


## Live catalogue (0.5.4)

- Connects to the AdultEmbed public JSON catalogue for live video metadata, posters and category taxonomy.
- Includes catalogue search, category filters, local favorites and an internal full-screen embedded player.
- The app applies an 18+ confirmation before requesting catalogue data.
- Playback uses the provider's embed player; this is not a direct Media3 stream. Availability and embed behavior depend on the provider.


Player test build: navigation auto-hide and HTML5 fullscreen support.

Build retry.


Build validation: browser address field uses a single-line maxLines setting.

## Additional source entry points

- **Pornhub** opens the official website in the built-in TV browser. Access remains subject to the app's existing 18+ confirmation and the website's own regional, account, and age checks.
- **Dobbelina Repository** opens the upstream GitHub repository page in the TV browser so its repository metadata and add-on packages can be inspected.
- **Kodi** launches the installed Kodi app when present. Kodi add-ons themselves still require Kodi's runtime; PASHXXX does not execute Kodi Python add-ons natively.
- The TV browser accepts D-pad pointer navigation and uses the app's built-in 18+ gate.
