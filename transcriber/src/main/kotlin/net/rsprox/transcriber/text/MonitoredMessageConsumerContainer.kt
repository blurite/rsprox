package net.rsprox.transcriber.text

import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.property.RootProperty
import net.rsprox.transcriber.MessageConsumerContainer

public class MonitoredMessageConsumerContainer(
    private val root: TextMessageConsumerContainer,
    private val monitor: SessionMonitor<*>,
) : MessageConsumerContainer {
    internal val retainedTranscriptMonitor: RetainedTranscriptMonitor? =
        (monitor as? RetainedTranscriptMonitor)?.takeIf { it.retainsTranscript }

    internal val needsLegacyTranscript: Boolean
        get() {
            return root.hasConsumers || retainedTranscriptMonitor?.needsLegacyTranscript != false
        }

    override fun publish(
        formatter: PropertyTreeFormatter,
        cycle: Int,
        property: RootProperty,
    ) {
        root.publish(formatter, cycle, property)
        monitor.onTranscribe(cycle, property)
    }

    override fun close() {
        root.close()
    }
}
