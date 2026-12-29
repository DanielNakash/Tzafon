package com.thefoxworks.tzafon.domain.action

import com.thefoxworks.tzafon.domain.model.Task
import java.time.LocalDate
import java.time.ZoneId

/**
 * What is on Today, in order (FR-TODAY-1/2, DM-FOCUS). The Today tab and the
 * home-screen widget both read this, so they can't disagree (FR-WIDGET-1.1).
 */
data class TodayLists(
    val focus: List<Task>,
    val also: List<Task>,
    val done: List<Task>,
) {
    val openCount: Int get() = focus.size + also.size
    val doneCount: Int get() = done.size
    val totalCount: Int get() = openCount + doneCount

    companion object {
        fun of(tasks: List<Task>, today: String, zone: ZoneId): TodayLists {
            val day = LocalDate.parse(today)
            val dayStart = day.atStartOfDay(zone).toInstant().toEpochMilli()
            val dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
            val (focus, also) = tasks.filter { ActionLogic.isTodayTask(it, today) }
                .partition { ActionLogic.isFocusToday(it, today) }
            return TodayLists(
                focus = ActionLogic.todayOrder(focus),
                also = ActionLogic.todayOrder(also),
                done = tasks.filter { ActionLogic.isDoneToday(it, today, dayStart, dayEnd) }
                    .sortedByDescending { it.completedAt ?: 0 },
            )
        }
    }
}
