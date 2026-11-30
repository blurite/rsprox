package net.rsprox.observer.macos

import java.io.IOException

public class MacPermissionException(
    public val helperMissing: Boolean,
    message: String,
) : IOException(message)
