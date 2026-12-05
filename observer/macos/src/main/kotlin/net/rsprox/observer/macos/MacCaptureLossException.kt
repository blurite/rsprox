package net.rsprox.observer.macos

import java.io.IOException

/** The captured byte stream is incomplete or cannot be buffered without loss. */
public class MacCaptureLossException(
    message: String,
) : IOException(message)
