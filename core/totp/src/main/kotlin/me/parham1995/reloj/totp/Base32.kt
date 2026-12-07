package me.parham1995.reloj.totp

import java.io.ByteArrayOutputStream

/** RFC 4648 base32, forgiving of the spaces, lower case and missing padding people paste. */
internal object Base32 {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    private const val BITS_PER_CHAR = 5
    private const val BITS_PER_BYTE = 8
    private const val BYTE_MASK = 0xff

    fun decode(text: String): ByteArray {
        val clean = text.uppercase().filterNot { it == ' ' || it == '-' || it == '=' }
        require(clean.isNotEmpty()) { "empty secret" }
        val out = ByteArrayOutputStream()
        var buffer = 0
        var bits = 0
        clean.forEach { char ->
            val value = ALPHABET.indexOf(char)
            require(value >= 0) { "not base32" }
            buffer = (buffer shl BITS_PER_CHAR) or value
            bits += BITS_PER_CHAR
            if (bits >= BITS_PER_BYTE) {
                out.write(buffer shr (bits - BITS_PER_BYTE) and BYTE_MASK)
                bits -= BITS_PER_BYTE
            }
        }
        return out.toByteArray()
    }
}
