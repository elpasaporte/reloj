package me.parham1995.reloj.data

import android.util.AtomicFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.parham1995.reloj.totp.Account
import me.parham1995.reloj.totp.AccountsPayload

/**
 * The accounts the phone sent, sealed by [box] in [file]. The file holds the
 * same JSON the phone sends, so one codec reads both.
 */
class AccountStore(
    private val file: AtomicFile,
    private val box: SecretBox,
) {
    private val state = MutableStateFlow(load())

    val accounts: StateFlow<List<Account>> = state.asStateFlow()

    /** Replaces every account; an empty list deletes the file. */
    @Synchronized
    fun replace(accounts: List<Account>) {
        if (accounts.isEmpty()) {
            file.delete()
        } else {
            val plain = AccountsPayload.encode(accounts)
            val sealed =
                try {
                    box.seal(plain)
                } finally {
                    plain.fill(0)
                }
            val stream = file.startWrite()
            try {
                stream.write(sealed)
                file.finishWrite(stream)
            } catch (e: java.io.IOException) {
                file.failWrite(stream)
                throw e
            }
        }
        state.value = accounts
    }

    /** What the file holds, or nothing when it is missing or cannot be opened. */
    private fun load(): List<Account> {
        if (!file.baseFile.exists()) return emptyList()
        return runCatching {
            val plain = box.open(file.readFully())
            try {
                AccountsPayload.decode(plain)
            } finally {
                plain.fill(0)
            }
        }.getOrDefault(emptyList())
    }
}
