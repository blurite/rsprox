package net.rsprox.observer.linux.internal

import java.io.IOException

internal class LinuxCaptureLossException(
    message: String,
) : IOException(message)
