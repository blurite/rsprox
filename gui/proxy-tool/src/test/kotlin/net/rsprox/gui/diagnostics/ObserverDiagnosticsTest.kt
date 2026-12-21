package net.rsprox.gui.diagnostics

import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.ObservedClientType
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

class ObserverDiagnosticsTest {
    @Test
    fun `skipped login reasons survive a later recording without exporting exception messages`() {
        val diagnostics = ObserverDiagnostics(ObservedClientType.RUNELITE, 123)
        val stage = ObservationStage.DECODING_SESSION
        for (kind in listOf(ObservationFailureKind.LOGIN_NO_MATCH, ObservationFailureKind.LOGIN_AMBIGUOUS)) {
            diagnostics.status(ObservationStatus.STARTING)
            val error = ObservationException(kind, stage, IllegalArgumentException("private login data"))
            diagnostics.diagnostic(ObservationDiagnostic.from(error, stage))
            diagnostics.status(ObservationStatus.LOGIN_SKIPPED)
        }
        diagnostics.status(ObservationStatus.RECORDING)
        val report = diagnostics.report()
        assertContains(report, "Current status: RECORDING")
        assertContains(report, "LOGIN_NO_MATCH · DECODING_SESSION")
        assertContains(report, "LOGIN_AMBIGUOUS · DECODING_SESSION")
        assertContains(report, "LOGIN_SKIPPED")
        assertFalse("private login data" in report)
    }
}
