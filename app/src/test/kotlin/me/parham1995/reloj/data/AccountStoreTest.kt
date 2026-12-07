package me.parham1995.reloj.data

import android.util.AtomicFile
import com.google.common.truth.Truth.assertThat
import me.parham1995.reloj.totp.Account
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class AccountStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "accounts.sealed") }
    private val accounts = listOf(Account("example.org/alice", "otpauth://totp/alice?secret=JBSWY3DPEHPK3PXP"))

    private fun store() = AccountStore(AtomicFile(file), ReversingBox())

    @Test
    fun `starts empty`() {
        assertThat(store().accounts.value).isEmpty()
    }

    @Test
    fun `keeps the accounts sealed across a restart`() {
        store().replace(accounts)
        assertThat(file.readText(Charsets.ISO_8859_1)).doesNotContain("JBSWY3DPEHPK3PXP")
        assertThat(store().accounts.value).isEqualTo(accounts)
    }

    @Test
    fun `an empty list deletes the file`() {
        val store = store()
        store.replace(accounts)
        store.replace(emptyList())
        assertThat(file.exists()).isFalse()
        assertThat(store.accounts.value).isEmpty()
    }

    @Test
    fun `a file it cannot open reads as empty`() {
        file.writeBytes(byteArrayOf(1, 2, 3))
        assertThat(store().accounts.value).isEmpty()
    }
}
