package com.thefoxworks.tzafon.ui.widget

import com.thefoxworks.tzafon.AppContainer
import com.thefoxworks.tzafon.domain.action.TodayLists
import com.thefoxworks.tzafon.domain.dates.Dates
import com.thefoxworks.tzafon.domain.model.Goal
import com.thefoxworks.tzafon.domain.model.Habit
import com.thefoxworks.tzafon.domain.model.Task
import com.thefoxworks.tzafon.domain.status.AmountPrompt
import com.thefoxworks.tzafon.ui.components.DueIndicator
import com.thefoxworks.tzafon.ui.components.dueIndicator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.ZoneId

/** One open task on the widget. */
data class WidgetRow(
    val id: String,
    val title: String,
    /** the cue and the habit, as on the Today row; null when it has neither */
    val meta: String?,
    val due: DueIndicator,
    /** marking it done asks "How much?", so its checkbox opens the app */
    val needsAmount: Boolean,
)

/** FR-WIDGET-1 — everything the Today widget draws. */
data class TodayWidgetModel(
    val signedIn: Boolean,
    val today: String,
    val palette: String,
    val focus: List<WidgetRow> = emptyList(),
    val also: List<WidgetRow> = emptyList(),
    val doneCount: Int = 0,
    val totalCount: Int = 0,
) {
    val isEmpty: Boolean get() = focus.isEmpty() && also.isEmpty()

    companion object {
        fun of(
            signedIn: Boolean,
            today: String,
            palette: String,
            tasks: List<Task>,
            habits: List<Habit>,
            goals: List<Goal>,
            zone: ZoneId = ZoneId.systemDefault(),
        ): TodayWidgetModel {
            // FR-WIDGET-1.5 — signed out, no task leaves the app
            if (!signedIn) return TodayWidgetModel(signedIn = false, today = today, palette = palette)
            val lists = TodayLists.of(tasks, today, zone)
            val habitsById = habits.associateBy { it.id }
            val goalsById = goals.associateBy { it.id }
            fun row(t: Task, showHabit: Boolean): WidgetRow {
                val habit = t.habitId?.let(habitsById::get)
                val meta = listOfNotNull(t.cue?.display(), habit?.name?.takeIf { showHabit })
                    .filter { it.isNotBlank() }
                return WidgetRow(
                    id = t.id,
                    title = t.title,
                    // each part keeps its own direction (FR-DESIGN-3)
                    meta = meta.joinToString(" · ") { "\u2068$it\u2069" }.ifEmpty { null },
                    due = dueIndicator(t, today),
                    needsAmount = AmountPrompt.of(t, habit, goalsById) != null,
                )
            }
            return TodayWidgetModel(
                signedIn = true,
                today = today,
                palette = palette,
                focus = lists.focus.map { row(it, showHabit = false) },
                also = lists.also.map { row(it, showHabit = true) },
                doneCount = lists.doneCount,
                totalCount = lists.totalCount,
            )
        }
    }
}

/** FR-WIDGET-3 — the widget's live content. */
class TodayWidgetFeed(container: AppContainer) {
    /** The day being shown; [WidgetDayReceiver] turns it. */
    private val day = MutableStateFlow(Dates.todayIso())

    val model: Flow<TodayWidgetModel> = combine(
        container.authRepository.authState,
        container.taskRepository.observeTasks(),
        container.habitRepository.observeHabits(),
        container.goalRepository.observeGoals(),
        combine(container.settings.palette, day, ::Pair),
    ) { user, tasks, habits, goals, (palette, today) ->
        TodayWidgetModel.of(user != null, today, palette, tasks, habits, goals)
    }.distinctUntilChanged()

    fun refreshDay() {
        day.value = Dates.todayIso()
    }
}
