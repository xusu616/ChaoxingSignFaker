package org.aquamarine5.brainspark.chaoxingsignfaker.signer

object ChaoxingSignCodeHookBridge {
    @JvmStatic
    fun apiVersion(): Int = 1

    @JvmStatic
    @Suppress("UNUSED_PARAMETER")
    fun isEnabled(kind: String): Boolean = false

    @JvmStatic
    @Suppress("UNUSED_PARAMETER")
    fun report(kind: String, stage: String) = Unit
}
