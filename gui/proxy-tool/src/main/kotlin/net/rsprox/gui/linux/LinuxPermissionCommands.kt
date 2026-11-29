package net.rsprox.gui.linux

import net.rsprox.observer.linux.LinuxPtracePolicy

internal object LinuxPermissionCommands {
    const val CONFIG_FILE = "/etc/sysctl.d/99-rsprox-observer.conf"
    const val SETTING = "${LinuxPtracePolicy.KEY}=0"

    fun enable(permanent: Boolean): String =
        if (permanent) {
            "sudo sh -c 'umask 022; set -C; echo $SETTING > $CONFIG_FILE' &&\n" +
                "sudo sysctl -w $SETTING"
        } else {
            "sudo sysctl -w $SETTING"
        }

    fun restore(
        originalScope: Int,
        permanent: Boolean,
    ): String =
        (if (permanent) "sudo rm $CONFIG_FILE\n" else "") +
            "sudo sysctl -w ${LinuxPtracePolicy.KEY}=$originalScope"

    // Fixed script and fixed system-tool argument only; no user-supplied paths or shell text.
    // Refuse conflicting files, create without overwriting, and undo a new file if applying fails.
    val permanentScript: String =
        """
        set -eu
        PATH=/usr/sbin:/usr/bin:/sbin:/bin
        export PATH
        config='$CONFIG_FILE'
        setting='$SETTING'
        created=0
        trap 'if [ "${'$'}created" = 1 ]; then rm -f -- "${'$'}config"; fi' EXIT
        trap 'exit 1' HUP INT TERM
        if [ -L "${'$'}config" ] || [ -e "${'$'}config" ]; then
            if [ -L "${'$'}config" ] || [ ! -f "${'$'}config" ] ||
                [ "${'$'}(cat "${'$'}config")" != "${'$'}setting" ]; then
                printf '%s\n' 'RSProx will not overwrite the existing sysctl configuration file.' >&2
                exit 1
            fi
        else
            (umask 022; set -C; printf '%s\n' "${'$'}setting" > "${'$'}config")
            created=1
        fi
        "${'$'}1" -w "${'$'}setting"
        created=0
        """.trimIndent()
}
