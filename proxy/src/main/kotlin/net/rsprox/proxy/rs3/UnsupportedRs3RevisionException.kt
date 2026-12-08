package net.rsprox.proxy.rs3

/** An unsupported protocol variant is a compatibility failure, not a client-launch crash. */
public class UnsupportedRs3RevisionException(
    public val revision: Rs3ProtocolRevision,
) : IllegalArgumentException(description(revision)) {
    public val summary: String = summary(revision)

    private companion object {
        fun summary(revision: Rs3ProtocolRevision): String {
            val channel = if (revision.obfuscationVersion == 0) "live" else "beta"
            val variant = if (revision.obfuscationVersion == 0) "" else " (variant ${revision.obfuscationVersion})"
            return "Unsupported RS3 $channel revision ${revision.wireRevision}$variant."
        }

        fun description(revision: Rs3ProtocolRevision): String {
            val beta = revision.obfuscationVersion != 0
            val channel = if (beta) "beta" else "live"
            val supported =
                Rs3ProtocolRevision.supportedRevisions
                    .filter { (it.obfuscationVersion != 0) == beta }
                    .joinToString { supported ->
                        if (beta) {
                            "${supported.wireRevision} (variant ${supported.obfuscationVersion})"
                        } else {
                            supported.wireRevision.toString()
                        }
                    }
            return "${summary(revision)} Supported RS3 $channel revisions: $supported. " +
                "Check for an RSProx update before retrying."
        }
    }
}
