# reloj

*Reloj* is Spanish for "watch". It is a Wear OS app that shows the TOTP codes of a [gopass](https://github.com/gopasspw/gopass) password store on the wrist, with a ring that counts down to the next code.

It is part of [elpasaporte](https://github.com/elpasaporte), the tools that bring one gopass store to every device. The watch never sees the store: [pasaporte-android](https://github.com/elpasaporte/pasaporte-android), the Android client on the phone, sends only the `otpauth://` URIs that the user picks, over the Wearable Data Layer. The watch keeps them sealed with an Android Keystore key.

## Status

The newest release is [v0.1.1](https://github.com/elpasaporte/reloj/releases). It runs on Wear OS 5 and newer.

## What it does

- Shows a list of the picked accounts, each with its current code (split in two halves, `123 456`) and a countdown ring with the seconds left.
- Reads RFC 6238 TOTP with SHA-1, SHA-256 and SHA-512, 6 to 9 digits and any period, from standard `otpauth://totp/` URIs.
- Keeps the accounts in one file in the app's no-backup folder, sealed with AES-256-GCM by a key that never leaves the watch's Keystore. Backup and device transfer are off.
- Blocks screenshots and the recents preview (`FLAG_SECURE`).
- Has an "Ask phone" button that asks pasaporte-android to send the accounts again.

It has no HOTP: a counter must be written back to the store after every use, and the watch never writes.

## Install

- **F-Droid**: add [tienda](https://github.com/elpasaporte/tienda), the El Pasaporte F-Droid repository, to a client on the watch. The app is listed as "Pasaporte"; on the watch it installs reloj.
- **APK**: download `reloj-X.Y.Z.apk` from the [releases](https://github.com/elpasaporte/reloj/releases) and install it with `adb install`.

## Use

On the phone, open pasaporte-android's **Settings → Watch**, pick the entries, and send them. The codes show on the watch. "Ask phone" on the watch makes the phone show a notification; unlock the phone and send again.

The messages between the phone and the watch are in [docs/protocol.md](docs/protocol.md).

## Build

The toolchain is the one of [pasaporte-android](https://github.com/elpasaporte/pasaporte-android): AGP 9 with its built-in Kotlin, JDK 17, Compose for Wear OS (`androidx.wear.compose` Material 3), ktlint and Android lint with warnings as errors, and Robolectric for the app's JVM tests.

```bash
just doctor    # check JDK 17 and the Android SDK
just sdk       # one time: install the SDK packages
just ci        # ktlint, Android lint, tests, debug and R8 release builds
just fmt       # format the Kotlin sources
just install   # debug build onto the connected watch
```

| Module | Kind | Holds |
| --- | --- | --- |
| `core/totp` | Kotlin JVM | RFC 6238, `otpauth://` parsing, the protocol and its payload codec |
| `app` | Wear OS application | the Compose screen, the sealed store, the Data Layer listener |

The release steps, the version codes and the SDK levels are in [docs/release.md](docs/release.md).

## License

[MIT](LICENSE).
