package me.parham1995.reloj.totp

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The names the phone and the watch agree on in the Wearable Data Layer. The
 * README's "Protocol" section describes them for the sender's side; change both
 * together.
 */
object Protocol {
    /** Phone to watch: an [AccountsPayload] that replaces every account on the watch. */
    const val ACCOUNTS_PATH = "/reloj/v1/accounts"

    /** Watch to phone, empty: asks the phone to send its picked accounts again. */
    const val REQUEST_PATH = "/reloj/v1/request"

    /** Advertised by the watch app, so the phone finds the nodes to send to. */
    const val WATCH_CAPABILITY = "reloj_watch"

    /** Advertised by the phone app, so the watch finds the node to ask. */
    const val PHONE_CAPABILITY = "reloj_phone"

    const val VERSION = 1
}

/** One account the user picked on the phone: the name to show and its `otpauth://totp/` URI. */
@Serializable
data class Account(
    val name: String,
    val uri: String,
) {
    override fun toString(): String = "Account($name)"
}

/** The body of [Protocol.ACCOUNTS_PATH], as UTF-8 JSON. */
@Serializable
data class AccountsPayload(
    val v: Int,
    val accounts: List<Account>,
) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun encode(accounts: List<Account>): ByteArray =
            json.encodeToString(serializer(), AccountsPayload(Protocol.VERSION, accounts)).toByteArray(Charsets.UTF_8)

        /**
         * The accounts in [bytes]. Throws [IllegalArgumentException] for another
         * version or for any account whose URI is not a usable TOTP URI: a list
         * is taken whole or not at all, so the watch never shows half of a sync.
         */
        fun decode(bytes: ByteArray): List<Account> {
            val payload = json.decodeFromString(serializer(), bytes.toString(Charsets.UTF_8))
            require(payload.v == Protocol.VERSION) { "unsupported version ${payload.v}" }
            payload.accounts.forEach { account ->
                require(account.name.isNotBlank()) { "an account has no name" }
                requireNotNull(Totp.parse(account.uri)) { "not a TOTP URI: ${account.name}" }
            }
            return payload.accounts
        }
    }
}
