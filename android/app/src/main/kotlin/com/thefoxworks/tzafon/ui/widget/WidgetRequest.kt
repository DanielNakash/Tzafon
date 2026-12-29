package com.thefoxworks.tzafon.ui.widget

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * FR-WIDGET-2 — what a tap on the Today widget asks the app to do. It travels
 * as the intent's data URI, which also keeps each row's PendingIntent distinct.
 */
sealed interface WidgetRequest {
    val taskId: String? get() = null

    /** The header or the empty state: show Today. */
    data object Today : WidgetRequest

    /** A row: open the task. */
    data class Open(override val taskId: String) : WidgetRequest

    /** A checkbox whose Done needs "How much?", which only the app can ask. */
    data class MarkDone(override val taskId: String) : WidgetRequest

    fun toUri(): String = when (this) {
        Today -> "${BASE}today"
        is Open -> "${BASE}open/${URLEncoder.encode(taskId, "UTF-8")}"
        is MarkDone -> "${BASE}done/${URLEncoder.encode(taskId, "UTF-8")}"
    }

    companion object {
        private const val BASE = "tzafon://widget/"

        /** The request in an intent's data, or null when it isn't one of ours. */
        fun parse(uri: String?): WidgetRequest? {
            val path = uri?.takeIf { it.startsWith(BASE) }?.removePrefix(BASE) ?: return null
            if (path == "today") return Today
            val id = runCatching { URLDecoder.decode(path.substringAfter('/', ""), "UTF-8") }
                .getOrNull()?.takeIf { it.isNotBlank() } ?: return null
            return when (path.substringBefore('/')) {
                "open" -> Open(id)
                "done" -> MarkDone(id)
                else -> null
            }
        }
    }
}
