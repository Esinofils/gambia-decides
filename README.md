# Gambia Decides 2026 (Android app)

This app shows live results from the 2026 Gambian presidential election on your Android phone.

**Results come from [The Standard](https://standard.gm/election-results).** The app reads the same public results data as The Standard's live results page. It checks for new results every minute while it's open, and whenever you tap Refresh.

**These are not official IEC results.** Provisional results come from The Standard's reporters at counting centres and may change. Final results are declared by the Independent Electoral Commission (IEC).

This app is independent. It is not made by, or affiliated with, The Standard or the IEC.

## Download

1. Open the [latest release](https://github.com/Esinofils/gambia-decides/releases/latest) on your Android phone.
2. Under **Assets**, tap **GambiaDecides.apk** to download it.
3. Open the downloaded file. If Android says your browser or Files app isn't allowed to install apps, tap **Settings**, turn on **Allow from this source**, go back, and tap **Install**. If Play Protect warns you, choose **Install anyway**. You'll see this because the app isn't from the Play Store.

The app needs Android 7.0 or newer and an internet connection. If the connection drops, it shows the last results it downloaded and labels them "Offline".

## For developers

- The results screen is `app/src/main/assets/index.html`.
- The feed address is `FEED` in `app/src/main/java/gm/gambiadecides/MainActivity.java`. If The Standard moves the feed, the app shows "Offline" until that address is updated.
- Every push to `main` builds a test APK, which you can download from the Actions tab. Publishing a GitHub release builds the APK and attaches it to that release.
- The fonts (Archivo and Inter, SIL Open Font License) are downloaded from npm during the GitHub build and aren't stored in the repository. Local builds without them fall back to the phone's system font.
- To build locally, open this folder in Android Studio and choose **Build → Build APK(s)**.
- Releases (v1.2 onwards) are signed with a permanent key stored in the repository's Actions secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_PASSWORD`), so new versions install straight over old ones. Builds without the secrets fall back to a temporary debug key and are for testing only.
- Certificate SHA-256 fingerprint: `CF:3D:B3:46:85:86:49:86:30:A2:F4:DD:53:66:34:BC:A4:7B:E6:77:9C:18:9A:4F:A3:57:76:9A:16:D6:1C:AB`
