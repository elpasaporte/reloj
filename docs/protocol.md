# Protocol

This file is the contract for the sender in pasaporte-android. The names are in `core/totp/src/main/kotlin/me/parham1995/reloj/totp/Accounts.kt` (`Protocol`, `AccountsPayload`); change both sides together.

The Data Layer delivers messages only between apps with the **same application id and the same signing certificate**. The watch app therefore uses pasaporte-android's application id, `me.parham1995.passwords` (`.debug` for debug builds), and its release build must be signed with pasaporte-android's release key. Google signs the installs from Google Play with a key of its own, so both apps must come from Google Play, or both from GitHub or tienda. The Kotlin package is `me.parham1995.reloj`.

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
