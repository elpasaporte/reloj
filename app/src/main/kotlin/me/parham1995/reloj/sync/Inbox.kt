package me.parham1995.reloj.sync

import me.parham1995.reloj.data.AccountStore
import me.parham1995.reloj.totp.AccountsPayload
import me.parham1995.reloj.totp.Protocol

/** Takes a Data Layer message apart from the service that receives it, so tests can feed it. */
class Inbox(
    private val store: AccountStore,
) {
    /** True when [data] replaced the accounts; a malformed list leaves them as they were. */
    fun receive(
        path: String,
        data: ByteArray,
    ): Boolean {
        if (path != Protocol.ACCOUNTS_PATH) return false
        val accounts =
            try {
                AccountsPayload.decode(data)
            } catch (_: IllegalArgumentException) {
                return false
            } finally {
                data.fill(0)
            }
        store.replace(accounts)
        return true
    }
}
