package me.parham1995.reloj.data

/** Seals bytes at rest. Tests pass their own, because Robolectric has no AndroidKeyStore. */
interface SecretBox {
    fun seal(plain: ByteArray): ByteArray

    /** Throws when [sealed] was not sealed by this box, or the key is gone. */
    fun open(sealed: ByteArray): ByteArray
}
