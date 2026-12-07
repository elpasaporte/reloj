package me.parham1995.reloj.totp

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TotpTest {
    // RFC 6238 appendix B: the ASCII seeds "1234567890..." of 20, 32 and 64 bytes, in base32.
    private val sha1 = "otpauth://totp/rfc?secret=GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ&digits=8"
    private val sha256 =
        "otpauth://totp/rfc?secret=GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZA&digits=8&algorithm=SHA256"
    private val sha512 =
        "otpauth://totp/rfc?digits=8&algorithm=SHA512&secret=" +
            "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNA"

    // Time in seconds, then the SHA-1, SHA-256 and SHA-512 codes, as the RFC lists them.
    private val vectors =
        listOf(
            listOf(59L, "94287082", "46119246", "90693936"),
            listOf(1_111_111_109L, "07081804", "68084774", "25091201"),
            listOf(1_111_111_111L, "14050471", "67062674", "99943326"),
            listOf(1_234_567_890L, "89005924", "91819424", "93441116"),
            listOf(2_000_000_000L, "69279037", "90698825", "38618901"),
            listOf(20_000_000_000L, "65353130", "77737706", "47863826"),
        )

    @Test
    fun `matches the RFC 6238 test vectors`() {
        val generators = listOf(sha1, sha256, sha512).map { Totp.parse(it)!! }
        vectors.forEach { row ->
            val millis = (row[0] as Long) * 1000
            generators.forEachIndexed { index, totp ->
                assertThat(totp.code(millis)).isEqualTo(row[index + 1])
            }
        }
    }

    @Test
    fun `reads the defaults, the issuer and the account`() {
        val totp = Totp.parse("otpauth://totp/Example:Alice%20Smith?secret=jbsw y3dp ehpk 3pxp")!!
        assertThat(totp.issuer).isEqualTo("Example")
        assertThat(totp.account).isEqualTo("Alice Smith")
        assertThat(totp.digits).isEqualTo(6)
        assertThat(totp.periodSeconds).isEqualTo(30)
        assertThat(totp.algorithm).isEqualTo(Totp.Algorithm.SHA1)
        assertThat(totp.code(0)).hasLength(6)
    }

    @Test
    fun `the issuer parameter wins over the label`() {
        val totp = Totp.parse("otpauth://totp/Old:alice?secret=JBSWY3DPEHPK3PXP&issuer=New%20Name&period=60")!!
        assertThat(totp.issuer).isEqualTo("New Name")
        assertThat(totp.periodSeconds).isEqualTo(60)
    }

    @Test
    fun `counts down to the next period`() {
        val totp = Totp.parse(sha1)!!
        assertThat(totp.secondsRemaining(59_000L)).isEqualTo(1)
        assertThat(totp.secondsRemaining(60_000L)).isEqualTo(30)
        assertThat(totp.fractionRemaining(60_000L)).isEqualTo(1f)
        assertThat(totp.fractionRemaining(75_000L)).isEqualTo(0.5f)
    }

    @Test
    fun `rejects what it cannot use`() {
        assertThat(Totp.parse("otpauth://hotp/x?secret=JBSWY3DP&counter=1")).isNull()
        assertThat(Totp.parse("https://example.org")).isNull()
        assertThat(Totp.parse("otpauth://totp/x")).isNull()
        assertThat(Totp.parse("otpauth://totp/x?secret=")).isNull()
        assertThat(Totp.parse("otpauth://totp/x?secret=not-base32!")).isNull()
        assertThat(Totp.parse("otpauth://totp/x?secret=JBSWY3DP&digits=5")).isNull()
        assertThat(Totp.parse("otpauth://totp/x?secret=JBSWY3DP&period=0")).isNull()
        assertThat(Totp.parse("otpauth://totp/x?secret=JBSWY3DP&algorithm=MD5")).isNull()
    }

    @Test
    fun `groups a code in two halves`() {
        assertThat(Totp.group("123456")).isEqualTo("123 456")
        assertThat(Totp.group("12345678")).isEqualTo("1234 5678")
        assertThat(Totp.group("1234567")).isEqualTo("1234 567")
    }
}
