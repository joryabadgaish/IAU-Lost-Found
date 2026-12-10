# Package C – Maps setup (do this once on each machine)

1. Google Cloud Console → create/choose a project → enable **Maps SDK for Android** (billing may be required).
2. Credentials → Create API key → restrict it:
   - Application restriction: **Android apps** (package `com.example.iaulostfound` + your debug SHA-1)
   - API restriction: **Maps SDK for Android**
3. Open `local.properties` (project root, it is git-ignored) and add one line:

       MAPS_API_KEY=YOUR_KEY_HERE

4. File → Sync Project with Gradle Files, then run on an emulator image **with Google Play** (or a real phone) with internet.

Never commit the key. Do not reuse the lecture key.
Debug SHA-1: Gradle panel → app → Tasks → android → signingReport.

## Files changed in this step
- app/build.gradle.kts, gradle/libs.versions.toml  (play-services-maps + key placeholder)
- app/src/main/AndroidManifest.xml                 (INTERNET, ACCESS_NETWORK_STATE, API key meta-data)
- res/layout/activity_collection_points.xml        (map, search, controls, info area, loading bar)
- res/values/strings_maps.xml                      (new strings)
- res/values/strings_package_c.xml                 (3 strings reworded)
- CollectionPointsActivity.java                    (rewritten)
- CollectionPointsAdapter.java                     (+ onSelect, row click)
- CollectionPoint.java                             (test coordinates moved next to the campus)
