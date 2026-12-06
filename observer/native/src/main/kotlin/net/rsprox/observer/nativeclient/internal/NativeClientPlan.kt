package net.rsprox.observer.nativeclient.internal

internal data class NativeClientPlan(
    val initializationRva: Int,
    val initializationPrefix: ByteArray,
)
