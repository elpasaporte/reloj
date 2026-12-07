package me.parham1995.reloj.totp

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class AccountsPayloadTest {
    private val accounts =
        listOf(
            Account("example.org/alice", "otpauth://totp/Example:alice?secret=JBSWY3DPEHPK3PXP"),
            Account("example.net/bob", "otpauth://totp/bob?secret=KRSXG5A&digits=8&algorithm=SHA256"),
        )

    private fun decode(json: String) = AccountsPayload.decode(json.toByteArray())

    @Test
    fun `round-trips a list in its order`() {
        assertThat(
            AccountsPayload.decode(AccountsPayload.encode(accounts)),
        ).containsExactlyElementsIn(accounts).inOrder()
    }

    @Test
    fun `writes the documented shape`() {
        val json = AccountsPayload.encode(accounts.take(1)).toString(Charsets.UTF_8)
        assertThat(json).isEqualTo(
            """{"v":1,"accounts":[{"name":"example.org/alice","uri":"otpauth://totp/Example:alice?secret=JBSWY3DPEHPK3PXP"}]}""",
        )
    }

    @Test
    fun `an empty list clears the watch`() {
        assertThat(decode("""{"v":1,"accounts":[]}""")).isEmpty()
    }

    @Test
    fun `ignores members it does not know`() {
        val decoded =
            decode(
                """{"v":1,"sent":"later","accounts":[{"name":"a","uri":"otpauth://totp/a?secret=JBSWY3DP","icon":"x"}]}""",
            )
        assertThat(decoded.single().name).isEqualTo("a")
    }

    @Test
    fun `refuses another version, a bad URI or a blank name, whole`() {
        assertThrows(IllegalArgumentException::class.java) { decode("""{"v":2,"accounts":[]}""") }
        assertThrows(IllegalArgumentException::class.java) {
            decode(
                """{"v":1,"accounts":[{"name":"a","uri":"otpauth://totp/a?secret=JBSWY3DP"},{"name":"b","uri":"otpauth://hotp/b?secret=JBSWY3DP"}]}""",
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            decode("""{"v":1,"accounts":[{"name":" ","uri":"otpauth://totp/a?secret=JBSWY3DP"}]}""")
        }
        assertThrows(IllegalArgumentException::class.java) { decode("not json") }
    }

    @Test
    fun `never prints a secret`() {
        assertThat(accounts.first().toString()).doesNotContain("JBSWY3DP")
    }
}
