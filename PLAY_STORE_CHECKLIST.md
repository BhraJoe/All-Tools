# Google Play Release Checklist

1. Generate an upload keystore and keep it securely backed up.
2. Add signing values to a local `keystore.properties` or Android Studio signing configuration.
3. Set a release store in `app/build.gradle` and never commit passwords or keystore files.
4. Replace `versionCode` and `versionName` for each release.
5. Update AdMob test IDs to production IDs.
6. Add the AdMob app ID to `AndroidManifest.xml` and initialize the SDK.
7. Add a final privacy policy URL and in-app policy URL.
8. Test signing, install, file sharing, camera permissions and PDF/image operations on physical devices.
9. Capture portrait and landscape screenshots and a feature graphic.
10. Generate and upload an AAB to an internal Play Console track.
11. Complete App Content declarations, data safety, target audience and ads declarations.
12. Confirm camera, storage and file access disclosures match actual behavior.
13. Run a Play pre-launch report and fix crashes and accessibility warnings.
