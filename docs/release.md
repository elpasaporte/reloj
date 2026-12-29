# Release

A tag `vX.Y.Z` releases reloj. `just bump X.Y.Z` sets the version; commit it as `chore: release X.Y.Z`, then tag and push. The workflow `.github/workflows/release.yaml` builds the R8 release in a job without the key, signs it in a second one with pasaporte-android's release key, refuses to publish if the certificate is another one, and publishes `reloj-X.Y.Z.apk` and the same build as an Android App Bundle, `reloj-X.Y.Z.aab`, on a GitHub release. Google Play takes the bundle, on the Wear OS form factor of pasaporte-android's listing. [tienda](https://github.com/elpasaporte/tienda) lists it beside the phone app on its next run.

The key was made on 2026-12-29, after the first one leaked. `signing/pasaporte.lineage` is the first key's public statement that the new key follows it, so Android updates a release up to 0.1.1 in place. Google makes and keeps the key that signs Google Play installs, and our key is only the upload key there. The Data Layer drops messages between apps signed with different keys, so the phone and the watch must both use Google Play, or both use GitHub or tienda.

The version code is pasaporte-android's scheme (`major * 10000 + minor * 100 + patch`) plus 1,000,000,000: 0.1.0 is 1000000100. F-Droid lists the phone and the watch builds as one package, and this keeps every watch build above every phone build.

The SDK levels are in `build-logic/convention/src/main/kotlin/ProjectExtensions.kt`: compile 37.2, target 37, minimum 34 (Wear OS 5).
