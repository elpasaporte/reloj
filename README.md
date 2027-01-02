# reloj

<p align="center">
  <img src=".github/assets/banner.webp" alt="reloj: a panda shows a big round watch with a countdown ring" width="880">
</p>

<p align="center">
  <a href="https://github.com/elpasaporte/reloj/actions/workflows/ci.yaml"><img src="https://img.shields.io/github/actions/workflow/status/elpasaporte/reloj/ci.yaml?branch=main&style=flat-square&label=ci" alt="ci"></a>
  <a href="https://github.com/elpasaporte/reloj/releases/latest"><img src="https://img.shields.io/github/v/release/elpasaporte/reloj?style=flat-square&color=0891b2" alt="release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-6366f1?style=flat-square" alt="license"></a>
  <a href="https://elpasaporte.github.io"><img src="https://img.shields.io/badge/part_of-El_Pasaporte-312e81?style=flat-square" alt="El Pasaporte"></a>
</p>

*Reloj* is Spanish for "watch". reloj shows your one-time codes on a Wear OS watch, with a ring that counts down to the next code.

- ⌚ **On your wrist**: each account with its code in two halves, `123 456`, and the seconds left.
- 🔒 **Sealed**: the accounts are encrypted with a key that never leaves the watch.
- 🙈 **No screenshots**, no backup, and no preview in the recent apps.
- 📱 **You choose** which accounts go to the watch. It never sees your passwords.

It is part of [El Pasaporte](https://github.com/elpasaporte), the tools around one [gopass](https://github.com/gopasspw/gopass) password store.

```mermaid
flowchart LR
  S[(your store)] --> P[pasaporte-android]
  P -->|only the codes you pick| W[reloj on the watch]
  W -. Ask phone .-> P
  classDef own fill:#6366f1,stroke:#312e81,color:#fff
  classDef store fill:#0891b2,stroke:#164e63,color:#fff
  class P,W own
  class S store
```

## 📦 Install

You need a watch with Wear OS 5 or newer, and [pasaporte-android](https://github.com/elpasaporte/pasaporte-android) on the phone.

- **F-Droid**: add [tienda](https://github.com/elpasaporte/tienda), the El Pasaporte F-Droid repository, to a client on the watch. The app is listed as "Pasaporte"; on the watch it installs reloj.
- **APK**: download `reloj-X.Y.Z.apk` from the [releases](https://github.com/elpasaporte/reloj/releases) and install it with `adb install`.

## 🚀 Use

1. On the phone, open **Settings → Watch** in pasaporte-android.
2. Pick the entries, and send them. The codes show on the watch.

To send them again, tap **Ask phone** on the watch. The phone shows a notification; unlock the phone and send.

## 🔢 Which codes it knows

It reads standard `otpauth://totp/` URIs (RFC 6238) with SHA-1, SHA-256 and SHA-512, 6 to 9 digits and any period. It has no HOTP: a counter must be written back to the store after every use, and the watch never writes.

## 🛠️ Development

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

The messages between the phone and the watch are in [docs/protocol.md](docs/protocol.md). The release steps, the version codes and the SDK levels are in [docs/release.md](docs/release.md).

## License

[MIT](LICENSE). The illustration in the banner was made with an image model.
