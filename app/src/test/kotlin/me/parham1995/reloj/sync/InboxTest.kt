package me.parham1995.reloj.sync

import android.util.AtomicFile
import com.google.common.truth.Truth.assertThat
import me.parham1995.reloj.data.AccountStore
import me.parham1995.reloj.data.ReversingBox
import me.parham1995.reloj.totp.Account
import me.parham1995.reloj.totp.AccountsPayload
import me.parham1995.reloj.totp.Protocol
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class InboxTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val store by lazy { AccountStore(AtomicFile(File(folder.root, "accounts.sealed")), ReversingBox()) }
    private val inbox by lazy { Inbox(store) }
    private val alice = Account("example.org/alice", "otpauth://totp/alice?secret=JBSWY3DPEHPK3PXP")
    private val bob = Account("example.net/bob", "otpauth://totp/bob?secret=KRSXG5A")

    @Test
    fun `a list replaces the accounts`() {
        assertThat(inbox.receive(Protocol.ACCOUNTS_PATH, AccountsPayload.encode(listOf(alice, bob)))).isTrue()
        assertThat(inbox.receive(Protocol.ACCOUNTS_PATH, AccountsPayload.encode(listOf(bob)))).isTrue()
        assertThat(store.accounts.value).containsExactly(bob)
    }

    @Test
    fun `a malformed list changes nothing`() {
        inbox.receive(Protocol.ACCOUNTS_PATH, AccountsPayload.encode(listOf(alice)))
        assertThat(inbox.receive(Protocol.ACCOUNTS_PATH, """{"v":9,"accounts":[]}""".toByteArray())).isFalse()
        assertThat(store.accounts.value).containsExactly(alice)
    }

    @Test
    fun `another path is not for the inbox`() {
        assertThat(inbox.receive(Protocol.REQUEST_PATH, AccountsPayload.encode(listOf(alice)))).isFalse()
        assertThat(store.accounts.value).isEmpty()
    }

    @Test
    fun `wipes the message once read`() {
        val data = AccountsPayload.encode(listOf(alice))
        inbox.receive(Protocol.ACCOUNTS_PATH, data)
        assertThat(data.all { it == 0.toByte() }).isTrue()
    }
}
