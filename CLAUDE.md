# CLAUDE.md

Guidance for Claude Code working in this repository.

## What this is

A Wear OS app that shows TOTP codes. pasaporte-android on the phone sends the `otpauth://` URIs the user picked over the Wearable Data Layer; the watch seals them with a Keystore key. The protocol is in `docs/protocol.md`, and its names are in `core/totp/.../Accounts.kt`.

The build setup is copied from [pasaporte-android](https://github.com/elpasaporte/pasaporte-android): JDK 17 only, AGP 9 built-in Kotlin, never apply `org.jetbrains.kotlin.android`, warnings are errors, the SDK levels only in `build-logic/convention/src/main/kotlin/ProjectExtensions.kt` (and the `justfile`, `docs/release.md` when they change).

## Commands — always `just`

```bash
just ci     # ktlint, android lint, tests, debug and release builds
just test
just fmt
```

## Rules that matter

- **The application id is pasaporte-android's**, `me.parham1995.passwords` (debug: `.debug`), and the release key must be pasaporte-android's. The Data Layer drops messages between apps whose id or certificate differ. The namespace and Kotlin package stay `me.parham1995.reloj`.
- **The version code is pasaporte-android's plus 1,000,000,000** (`just bump` computes it). tienda fails its run when a watch build is not above every phone build.
- **A release needs pasaporte-android's key.** The release workflow pins its certificate's SHA-256 (the one in tienda's `AllowedAPKSigningKeys`) and refuses an APK or a bundle (`.aab`, for Google Play) signed with any other. The key was made on 2026-12-29, after the first one leaked; `signing/pasaporte.lineage`, the same file as in pasaporte-android, lets Android update an older release in place. On Google Play the key is only the upload key, so the phone and the watch must get their apps from the same place.
- **The protocol is a contract with another repository.** Change a path, a capability or the payload only together with `docs/protocol.md` and with a new `Protocol.VERSION`; pasaporte-android sends it.
- **A list is taken whole or not at all.** `AccountsPayload.decode` refuses the payload if one account is bad; do not add a "skip the bad ones" fallback.
- **The watch never writes to the store** and has no HOTP.
- **Secrets stay sealed.** Accounts are written only through `AccountStore` with a `SecretBox`; plain bytes are wiped after use; `Account.toString` never prints the URI. No logging of a payload. Tests pass a fake box because Robolectric has no AndroidKeyStore.
- **Keep Android out of `core/totp`.** Robolectric runs at SDK 34 (`app/src/test/resources/robolectric.properties`).
- **Public repository.** Never commit a key, a real secret or URI, a keystore, or a log from a real watch.
