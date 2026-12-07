# reloj

*Reloj* is Spanish for "watch". It is a Wear OS app that shows the TOTP codes of a [gopass](https://github.com/gopasspw/gopass) password store on the wrist, with a ring that counts down to the next code.

It is part of [elpasaporte](https://github.com/elpasaporte), the tools that bring one gopass store to every device. The watch never sees the store: [pasaporte-android](https://github.com/elpasaporte/pasaporte-android), the Android client on the phone, sends only the `otpauth://` URIs that the user picks, over the Wearable Data Layer. The watch keeps them sealed with an Android Keystore key.

## What it does

- Shows a list of the picked accounts, each with its current code (split in two halves, `123 456`) and a countdown ring with the seconds left.
- Reads RFC 6238 TOTP with SHA-1, SHA-256 and SHA-512, 6 to 9 digits and any period, from standard `otpauth://totp/` URIs.
- Keeps the accounts in one file in the app's no-backup folder, sealed with AES-256-GCM by a key that never leaves the watch's Keystore. Backup and device transfer are off.
- Blocks screenshots and the recents preview (`FLAG_SECURE`).
- Has an "Ask phone" button that asks pasaporte-android to send the accounts again.

It has no HOTP: a counter must be written back to the store after every use, and the watch never writes.

## Protocol

This section is the contract for the sender in pasaporte-android. The names are in `core/totp/src/main/kotlin/me/parham1995/reloj/totp/Accounts.kt` (`Protocol`, `AccountsPayload`); change both sides together.

The Data Layer delivers messages only between apps with the **same application id and the same signing certificate**. The watch app therefore uses pasaporte-android's application id, `me.parham1995.passwords` (`.debug` for debug builds), and its release build must be signed with pasaporte-android's release key. The Kotlin package is `me.parham1995.reloj`.

| Direction | Client | Path | Payload |
| --- | --- | --- | --- |
| phone to watch | `MessageClient` | `/reloj/v1/accounts` | UTF-8 JSON, below |
| watch to phone | `MessageClient` | `/reloj/v1/request` | empty |

| Capability | Advertised by | Used to |
| --- | --- | --- |
| `reloj_watch` | the watch app (`res/values/wear.xml`) | find the watches to send to |
| `reloj_phone` | pasaporte-android | find the phone that answers a request |

The accounts payload:

```json
{"v":1,"accounts":[{"name":"example.org/alice","uri":"otpauth://totp/Example:alice?secret=JBSWY3DPEHPK3PXP&issuer=Example"}]}
```

- `v` is the protocol version, `1`. The watch refuses any other version.
- `accounts` is the full list, in the order to show. It **replaces** every account on the watch; an empty list clears the watch. There is no partial update.
- `name` is the label shown on the watch, for example the store entry's name. It must not be blank.
- `uri` is the entry's `otpauth://totp/` URI as gopass keeps it.
- The watch takes the list whole or not at all: if one `uri` is not a usable TOTP URI, it keeps the accounts it had. Members it does not know are ignored, so a later sender can add some without a new version.

What the sender should do:

1. Let the user pick the accounts for the watch, and keep that choice on the phone.
2. Find the watches with `CapabilityClient.getCapability("reloj_watch", FILTER_REACHABLE)` and send the payload to each node with `MessageClient.sendMessage(node.id, "/reloj/v1/accounts", bytes)`. Send only to nodes with `isNearby`: a node that is not nearby is reached through Google's cloud, and the payload holds TOTP secrets.
3. Send again after the choice changes, after an entry with a picked account changes, and when a `/reloj/v1/request` message arrives. Send an empty list when the user turns the watch off.
4. Advertise `reloj_phone` and listen for `/reloj/v1/request` in a `WearableListenerService`.

A message is not stored by the Data Layer, and nothing is sent unless the user picked it. `DataClient` is not used, because a data item is kept and synced by Google Play services outside the app's own sealed storage.

## Build

The toolchain is the one of [pasaporte-android](https://github.com/elpasaporte/pasaporte-android): AGP 9 with its built-in Kotlin, JDK 17, Compose for Wear OS (`androidx.wear.compose` Material 3), ktlint and Android lint with warnings as errors, and Robolectric for the app's JVM tests.

```bash
just doctor    # check JDK 17 and the Android SDK
just sdk       # one time: install the SDK packages
just ci        # ktlint, Android lint, tests, debug and R8 release builds
just fmt       # format the Kotlin sources
just install   # debug build onto the connected watch
```

## Release

A tag `vX.Y.Z` releases reloj. `just bump X.Y.Z` sets the version; commit it as `chore: release X.Y.Z`, then tag and push. The workflow `.github/workflows/release.yaml` builds the R8 release with pasaporte-android's release key, refuses to publish if the certificate is another one, and publishes `reloj-X.Y.Z.apk` and the same build as an Android App Bundle, `reloj-X.Y.Z.aab`, on a GitHub release. Google Play takes the bundle, on the Wear OS form factor of pasaporte-android's listing. [tienda](https://github.com/elpasaporte/tienda) lists it beside the phone app on its next run.

The version code is pasaporte-android's scheme (`major * 10000 + minor * 100 + patch`) plus 1,000,000,000: 0.1.0 is 1000000100. F-Droid lists the phone and the watch builds as one package, and this keeps every watch build above every phone build.

The SDK levels are in `build-logic/convention/src/main/kotlin/ProjectExtensions.kt`: compile 37.2, target 37, minimum 34 (Wear OS 5).

## Modules

| Module | Kind | Holds |
| --- | --- | --- |
| `core/totp` | Kotlin JVM | RFC 6238, `otpauth://` parsing, the protocol and its payload codec |
| `app` | Wear OS application | the Compose screen, the sealed store, the Data Layer listener |

## License

[MIT](LICENSE).
