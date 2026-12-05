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
- To build locally, open this folder in Android Studio and choose **Build → Build APK(s)**.
- Releases are signed with a temporary debug key that changes with every build. To install a newer release, people need to uninstall the old version first. Setting up a permanent signing key would remove this step.
