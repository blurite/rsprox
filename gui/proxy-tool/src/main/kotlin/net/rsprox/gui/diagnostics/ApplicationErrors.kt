package net.rsprox.gui.diagnostics

import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.LogEvent
import org.apache.logging.log4j.core.Logger
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.core.appender.AbstractAppender
import org.apache.logging.log4j.core.config.Property
import java.time.Instant

internal object ApplicationErrors {
    val history = ErrorHistory()
    private val logger = LogManager.getLogger(ApplicationErrors::class.java) as Logger

    fun install() {
        val defaultContext = LogManager.getContext(false) as LoggerContext
        for (context in setOf(defaultContext, logger.context)) {
            attachErrorLogAppender(context, history)
        }
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            report("Uncaught ${error.javaClass.simpleName} on thread ${thread.name}", error)
            previous?.uncaughtException(thread, error)
        }
    }

    fun report(
        message: String,
        error: Throwable,
    ) {
        logger.error(message, error)
    }
}

internal fun attachErrorLogAppender(
    context: LoggerContext,
    history: ErrorHistory,
) {
    val configuration = context.configuration
    val appender =
        object : AbstractAppender("RSProxErrorHistory", null, null, true, Property.EMPTY_ARRAY) {
            override fun append(event: LogEvent) {
                history.record(
                    Instant.ofEpochMilli(event.timeMillis),
                    event.level.name(),
                    event.loggerName.orEmpty(),
                    event.threadName.orEmpty(),
                    event.message?.formattedMessage.orEmpty(),
                    event.thrown,
                )
            }
        }
    appender.start()
    configuration.addAppender(appender)
    configuration.rootLogger.addAppender(appender, Level.ERROR, null)
    for (logger in configuration.loggers.values.filterNot { it.isAdditive }) {
        logger.addAppender(appender, Level.ERROR, null)
    }
    context.updateLoggers()
}
