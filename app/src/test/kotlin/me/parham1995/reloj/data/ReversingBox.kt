package me.parham1995.reloj.data

/** A stand-in for the Keystore: enough to show the file never holds the plain JSON. */
class ReversingBox : SecretBox {
    override fun seal(plain: ByteArray): ByteArray = MAGIC + plain.reversedArray()

    override fun open(sealed: ByteArray): ByteArray {
        require(sealed.take(MAGIC.size) == MAGIC.toList()) { "not sealed by this box" }
        return sealed.drop(MAGIC.size).reversed().toByteArray()
    }

    private companion object {
        val MAGIC = byteArrayOf(0x52, 0x4c)
    }
}
