package me.parham1995.reloj.totp

import java.net.URI
import java.net.URLDecoder
import java.nio.ByteBuffer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * A time-based one-time password (RFC 6238), configured by an
 * `otpauth://totp/...` URI in the format authenticator apps and gopass write.
 *
 * Only TOTP. HOTP needs a counter written back to the store after every use,
 * and the watch never writes to the store.
 */
class Totp private constructor(
    private val secret: ByteArray,
    val digits: Int,
    val periodSeconds: Long,
    val algorithm: Algorithm,
    val issuer: String?,
    val account: String?,
) {
    enum class Algorithm(
        internal val mac: String,
    ) {
        SHA1("HmacSHA1"),
        SHA256("HmacSHA256"),
        SHA512("HmacSHA512"),
    }

    /** The code for the period that holds [epochMillis]. */
    fun code(epochMillis: Long): String {
        val counter = Math.floorDiv(epochMillis, MILLIS_PER_SECOND) / periodSeconds
        // A local name: inside `apply`, `algorithm` would be Mac's own property.
        val name = algorithm.mac
        val mac = Mac.getInstance(name).apply { init(SecretKeySpec(secret, name)) }
        val hash = mac.doFinal(ByteBuffer.allocate(Long.SIZE_BYTES).putLong(counter).array())
        val offset = hash.last().toInt() and LOW_NIBBLE
        val binary = ByteBuffer.wrap(hash, offset, Int.SIZE_BYTES).int and Int.MAX_VALUE
        return (binary % POWERS[digits]).toString().padStart(digits, '0')
    }

    /** Seconds until [code] changes, from [periodSeconds] down to 1. */
    fun secondsRemaining(epochMillis: Long): Long =
        periodSeconds - Math.floorDiv(epochMillis, MILLIS_PER_SECOND) % periodSeconds

    /** The part of the period that is left, from 1 down to just above 0, for a countdown ring. */
    fun fractionRemaining(epochMillis: Long): Float {
        val periodMillis = periodSeconds * MILLIS_PER_SECOND
        return (periodMillis - Math.floorMod(epochMillis, periodMillis)).toFloat() / periodMillis
    }

    companion object {
        private const val MILLIS_PER_SECOND = 1000L
        private const val LOW_NIBBLE = 0x0f
        private const val DEFAULT_DIGITS = 6
        private const val DEFAULT_PERIOD = 30L
        private val DIGITS = 6..9
        private val POWERS = IntArray(DIGITS.last + 1) { exponent -> (1..exponent).fold(1) { power, _ -> power * 10 } }

        /** Null when [uri] is not a TOTP URI this can use. */
        fun parse(uri: String): Totp? =
            runCatching {
                // Pasted secrets often keep the spaces they were shown with.
                val parsed = URI(uri.trim().replace(" ", "%20"))
                if (parsed.scheme?.lowercase() != "otpauth" || parsed.host?.lowercase() != "totp") return null
                val query =
                    parsed.rawQuery
                        .orEmpty()
                        .split('&')
                        .filter { '=' in it }
                        .associate { part ->
                            val (key, value) = part.split('=', limit = 2)
                            key.lowercase() to URLDecoder.decode(value, Charsets.UTF_8)
                        }
                val label = parsed.path.orEmpty().removePrefix("/")
                val digits = query["digits"]?.toInt() ?: DEFAULT_DIGITS
                require(digits in DIGITS) { "digits out of range" }
                val period = query["period"]?.toLong() ?: DEFAULT_PERIOD
                require(period > 0) { "period out of range" }
                Totp(
                    secret = Base32.decode(query.getValue("secret")),
                    digits = digits,
                    periodSeconds = period,
                    algorithm =
                        when (query["algorithm"]?.uppercase()) {
                            null, "SHA1" -> Algorithm.SHA1
                            "SHA256" -> Algorithm.SHA256
                            "SHA512" -> Algorithm.SHA512
                            else -> error("unknown algorithm")
                        },
                    issuer = query["issuer"]?.ifEmpty { null } ?: label.substringBefore(':', "").ifEmpty { null },
                    account = label.substringAfter(':').ifEmpty { null },
                )
            }.getOrNull()

        /** A code split in two halves for reading at a glance: `123 456`, `1234 5678`. */
        fun group(code: String): String {
            val half = (code.length + 1) / 2
            return code.take(half) + " " + code.drop(half)
        }
    }
}
