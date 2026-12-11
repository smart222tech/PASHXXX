# PASHXXX 0.7.0

Native Android TV / Fire TV application built with Kotlin, Jetpack Compose and AndroidX Media3.

## App identity

- Application ID: `com.smart222tech.pashxxx`
- Kotlin namespace: `com.smart222tech.pasha18tv`
- Version: `0.7.0` (versionCode `19`)
- Minimum Android: API 23
- Target Android: API 35
- Java / Kotlin target: 17

## Current functionality

- Native Compose TV interface with D-pad focus support.
- Existing AdultEmbed JSON catalogue, category browsing, favorites and embedded player (device playback still requires validation).
- Existing browser activity for user-selected HTTPS websites.
- 18+ confirmation gate before catalogue requests.
- Optional adult-section PIN. PIN is stored as a salted SHA-256 hash; it is not transmitted.
- Provider Manager with built-in provider registry and per-provider enable/disable state.
- JSON provider manifest import/export. Manifests require HTTPS URLs.
- Provider health checks with per-source timeout and latency tracking.
- SHA-256 verification support when an expected manifest checksum is supplied.
- Global domain-scoped search: a query is prepared separately for every enabled website and opened through DuckDuckGo.
- Playback URL validation before the existing embedded player is opened.

## Built-in web sources

The built-in list is intentionally reduced to 12 established website shortcuts: Pornhub, XVideos, xHamster, XNXX, RedTube, YouPorn, Tube8, SpankBang, Eporner, TnaFlix, Porn.com and Chaturbate.

The homepages of these 12 sites responded during an external reachability check. This does **not** prove that their videos play inside PASHXXX: these entries are browser shortcuts and domain-scoped search targets, not native content-provider adapters. Each site may require its own account, age/region verification or supported browser. Playback behavior is controlled by each website.

## Provider architecture

Source code is organized under:

```
app/src/main/java/com/smart222tech/pasha18tv/
  providers/
    ProviderModels.kt
    ProviderManifestParser.kt
    ProviderManager.kt
    GlobalSearchManager.kt
    PlaybackManager.kt
  security/
    AdultPinStore.kt
  SourcesActivity.kt
```

The provider manifest format is metadata-only. PASHXXX does not download or execute arbitrary provider code. Kodi Python add-ons and CloudStream `.cs3` extensions are not directly executable in this app; they require their respective runtimes or a separately implemented, compatible adapter.

## Important limitations

- Global search currently creates one domain-scoped search link per enabled website. It does not scrape or aggregate each website's internal search API results into native cards.
- The current AdultEmbed catalogue remains a separate existing API adapter. The provider interface and unified catalogue/playback migration are foundation work, not a completed replacement of every legacy code path.
- PlaybackManager currently validates HTTP(S) embed URLs; it does not yet resolve every provider to direct MP4/HLS/DASH streams or replace the existing WebView embed player with a universal Media3 pipeline.
- The age confirmation is a user self-attestation, not identity or legal-age verification. The optional PIN is a local access barrier, not proof of age.
- PASHXXX does not bypass DRM, login, paywalls, region restrictions, age verification, anti-bot controls or provider terms.

## Build

GitHub Actions workflow: **Build PASHXXX APK**.

The workflow uses JDK 17, builds the debug APK, verifies the package identity/version and APK archive, then uploads `PASHXXX-v0.7.0-debug` for 90 days.

The APK must be installed and tested on the Fire TV Stick 4K Max and Android phone before treating device compatibility as verified.
