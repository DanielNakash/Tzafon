package com.thefoxworks.tzafon

import com.thefoxworks.tzafon.domain.action.TodayLists
import com.thefoxworks.tzafon.domain.model.Cue
import com.thefoxworks.tzafon.domain.model.CueType
import com.thefoxworks.tzafon.domain.model.Habit
import com.thefoxworks.tzafon.domain.model.HabitKind
import com.thefoxworks.tzafon.domain.model.Task
import com.thefoxworks.tzafon.domain.model.TaskState
import com.thefoxworks.tzafon.ui.components.DueIndicator
import com.thefoxworks.tzafon.ui.widget.TodayWidgetModel
import com.thefoxworks.tzafon.ui.widget.WidgetRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

/** FR-WIDGET-1/2 — what the Today widget shows, and what its taps ask for. */
class TodayWidgetTest {

    private val today = "2026-12-30"
    private val zone = ZoneId.of("Asia/Jerusalem")

    private val tasks = listOf(
        Task(id = "b", title = "Second", toDoDate = today, sortOrder = 2),
        Task(id = "a", title = "First", toDoDate = today, sortOrder = 1),
        Task(id = "f", title = "Focused", toDoDate = today, focusDate = today, sortOrder = 9),
        Task(id = "due", title = "Due", toDoDate = "2027-01-03", dueDate = today, sortOrder = 3),
        Task(id = "late", title = "Overdue", toDoDate = "2026-12-28"),
        Task(id = "tomorrow", title = "Tomorrow", toDoDate = "2026-12-31"),
        Task(id = "someday", title = "Parked", state = TaskState.BACKLOG),
        Task(id = "done", title = "Done", toDoDate = today, state = TaskState.DONE, completedAt = 1),
    )

    private fun model(
        tasks: List<Task> = this.tasks,
        habits: List<Habit> = emptyList(),
        signedIn: Boolean = true,
        day: String = today,
    ) = TodayWidgetModel.of(signedIn, day, "den", tasks, habits, emptyList(), zone)

    @Test
    fun `focus first, then the rest in the tab's order, with the tab's count`() {
        val m = model()
        assertEquals(listOf("f"), m.focus.map { it.id })
        assertEquals(listOf("a", "b", "due"), m.also.map { it.id })
        assertEquals(1, m.doneCount)
        assertEquals(5, m.totalCount)
        assertEquals(DueIndicator.TODAY, m.also.last().due)
    }

    @Test
    fun `an undated task finished today counts, one finished just before midnight doesn't`() {
        val midnight = java.time.LocalDate.parse(today).atStartOfDay(zone).toInstant().toEpochMilli()
        fun done(at: Long) = Task(id = "x", title = "x", state = TaskState.DONE, completedAt = at)
        assertEquals(1, TodayLists.of(listOf(done(midnight)), today, zone).doneCount)
        assertEquals(0, TodayLists.of(listOf(done(midnight - 1)), today, zone).doneCount)
    }

    @Test
    fun `a new day shows the new day's tasks`() {
        assertEquals(listOf("tomorrow"), model(day = "2026-12-31").also.map { it.id })
    }

    @Test
    fun `signed out, no task is shown`() {
        val m = model(signedIn = false)
        assertFalse(m.signedIn)
        assertTrue(m.isEmpty)
        assertEquals(0, m.totalCount)
    }

    @Test
    fun `a row carries its cue and habit, and knows when Done asks how much`() {
        val habit = Habit(id = "H", name = "Write", kind = HabitKind.QUANTITATIVE, target = 500.0, unit = "words")
        val linked = Task(
            id = "w", title = "Write", toDoDate = today, habitId = "H",
            cue = Cue(type = CueType.AT_TIME, label = "", time = "08:30"),
        )
        val m = model(tasks = listOf(linked, Task(id = "p", title = "Plain", toDoDate = today)), habits = listOf(habit))
        val (row, plain) = m.also
        assertEquals("08:30 · Write", row.meta!!.filterNot { it == '\u2068' || it == '\u2069' })
        assertTrue(row.needsAmount)
        assertNull(plain.meta)
        assertFalse(plain.needsAmount)
    }

    @Test
    fun `a request survives the trip through its URI`() {
        val ids = listOf("0b6e-uuid", "series-1__2026-12-30", "odd/id 100%")
        val all = listOf(WidgetRequest.Today) + ids.flatMap { listOf(WidgetRequest.Open(it), WidgetRequest.MarkDone(it)) }
        for (r in all) assertEquals(r, WidgetRequest.parse(r.toUri()))
        assertEquals(all.size, all.map { it.toUri() }.toSet().size)
    }

    @Test
    fun `anything else is not a request`() {
        for (uri in listOf(null, "", "https://example.com", "tzafon://widget/", "tzafon://widget/open/", "tzafon://widget/drop/x")) {
            assertNull(uri, WidgetRequest.parse(uri))
        }
    }
}
