# Gambia Decides 2026 (Android app)

This app tracks results from the 2026 Gambian presidential election. It starts from The Standard's live results as of 19:51 GMT on 5 December 2026. You can then enter results for each constituency as they come in. Your entries are saved on the phone.

## Get the APK without installing anything (GitHub)

1. Create a new repository on github.com and upload every file in this folder, including the hidden `.github` folder. In the web uploader, drag the whole unzipped folder in.
2. Open the **Actions** tab. The **Build APK** workflow starts by itself after the upload. If it doesn't, choose it and tap **Run workflow**.
3. When it finishes after about 3–5 minutes, open the run and download **GambiaDecides-apk** under *Artifacts*. Unzip it to get `app-debug.apk`.
4. On your Pixel, open the APK. Android will ask you to allow installs from that app (for example Chrome or Files). Allow it, then tap **Install**.

## Or build it in Android Studio

Open this folder in Android Studio, let it sync, then use **Build > Build App Bundle(s) / APK(s) > Build APK(s)**, or press Run with your phone connected.

## Notes

- The app does not update by itself. Figures change only when you enter them.
- Kombo East and Old Yundum are read-only. The Standard published their votes only as part of the Brikama region total, so editing them would count votes twice.
- To update the starting figures, edit `app/src/main/assets/index.html`.
- This is a debug build, which is fine for personal use. Publishing on Google Play needs a signed release build.
- The app is independent and is not made by The Standard or the IEC.
