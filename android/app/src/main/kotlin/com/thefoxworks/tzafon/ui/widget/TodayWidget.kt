package com.thefoxworks.tzafon.ui.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.thefoxworks.tzafon.MainActivity
import com.thefoxworks.tzafon.R
import com.thefoxworks.tzafon.TzafonApp
import com.thefoxworks.tzafon.domain.dates.Dates
import com.thefoxworks.tzafon.domain.model.TaskState
import com.thefoxworks.tzafon.ui.components.DueIndicator
import com.thefoxworks.tzafon.ui.theme.Palette
import com.thefoxworks.tzafon.ui.theme.a
import com.thefoxworks.tzafon.ui.theme.isRtl
import com.thefoxworks.tzafon.ui.theme.paletteFor
import kotlinx.coroutines.flow.first

/**
 * FR-WIDGET-1 — the open tasks of the Today tab on the home screen. Glance
 * can't load the app's fonts, so the system serif and monospace stand in.
 */
class TodayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val feed = (context.applicationContext as TzafonApp).container.todayWidgetFeed.model
        val first = feed.first()
        provideContent {
            val model by feed.collectAsState(first)
            TodayWidgetContent(model)
        }
    }
}

/** FR-WIDGET-2.1 — the checkbox: Open → Done, right from the home screen. */
class MarkDoneAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val container = (context.applicationContext as TzafonApp).container
        val task = parameters[TASK_ID]?.let { container.taskRepository.getTask(it) }
        val changes = container.statusHost.changes
        // the widget may be a moment behind: only an open task that asks nothing is marked
        if (container.authRepository.currentUid != null &&
            task?.state == TaskState.OPEN && changes.amountPrompt(task) == null
        ) {
            changes.change(task.id, TaskState.DONE, quiet = true)
        }
        TodayWidget().updateAll(context)
    }

    companion object {
        val TASK_ID = ActionParameters.Key<String>("taskId")
    }
}

@Composable
internal fun TodayWidgetContent(model: TodayWidgetModel) {
    val p = paletteFor(model.palette)
    Column(GlanceModifier.fillMaxSize().appWidgetBackground().cornerRadius(22.dp).background(p.bg)) {
        Header(model, p)
        when {
            !model.signedIn -> Message(p, "Sign in to see your day", "Open Tzafon to sign in.")
            model.isEmpty && model.doneCount > 0 -> Message(p, "Nothing left for today", "Enjoy the quiet.")
            model.isEmpty -> Message(p, "A clear day", "Nothing on the plate.")
            else -> LazyColumn(GlanceModifier.fillMaxSize()) {
                if (model.focus.isNotEmpty()) {
                    item { SectionLabel("TODAY'S FOCUS · ${model.focus.size}", p.rust, compass = true) }
                    items(model.focus) { TaskLine(it, p, focused = true) }
                    if (model.also.isNotEmpty()) {
                        item { SectionLabel("ALSO TODAY · ${model.also.size}", p.muted) }
                    }
                }
                items(model.also) { TaskLine(it, p, focused = false) }
                item { Spacer(GlanceModifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun Header(model: TodayWidgetModel, p: Palette) {
    val d = Dates.parse(model.today)
    Row(
        GlanceModifier.fillMaxWidth().background(p.rust)
            .clickable(open(WidgetRequest.Today))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(GlanceModifier.defaultWeight()) {
            Text(
                "${Dates.WD_FULL[Dates.dayOfWeek(d)]} · ${Dates.MO[d.monthValue - 1]} ${d.dayOfMonth}".uppercase(),
                style = style(p.cream.a(0.82f), 10, FontFamily.Monospace),
                maxLines = 1,
            )
            Text("Today", style = style(p.cream, 22, FontFamily.Serif, FontWeight.Medium), maxLines = 1)
        }
        if (model.signedIn) {
            Text(
                "${model.doneCount} / ${model.totalCount} done",
                style = style(p.cream.a(0.9f), 12, FontFamily.Monospace),
                modifier = GlanceModifier.padding(bottom = 3.dp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String, color: Color, compass: Boolean = false) {
    Row(
        GlanceModifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (compass) {
            Image(
                ImageProvider(R.drawable.ic_notify), null,
                GlanceModifier.size(15.dp), colorFilter = ColorFilter.tint(ColorProvider(color)),
            )
            Spacer(GlanceModifier.width(6.dp))
        }
        Text(text, style = style(color, 10, FontFamily.Monospace, FontWeight.Medium), maxLines = 1)
    }
}

@Composable
private fun TaskLine(row: WidgetRow, p: Palette, focused: Boolean) {
    val done = if (row.needsAmount) open(WidgetRequest.MarkDone(row.id))
    else actionRunCallback<MarkDoneAction>(actionParametersOf(MarkDoneAction.TASK_ID to row.id))
    Column(GlanceModifier.fillMaxWidth()) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // a 48dp target around the app's 25dp checkbox (NFR-A11Y-1)
            Box(
                GlanceModifier.padding(start = 6.dp).size(54.dp, 48.dp).clickable(done),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    ImageProvider(R.drawable.ic_widget_checkbox), "Mark done: ${row.title}",
                    GlanceModifier.size(25.dp), colorFilter = ColorFilter.tint(ColorProvider(p.ink.a(0.45f))),
                )
            }
            Row(
                GlanceModifier.defaultWeight().clickable(open(WidgetRequest.Open(row.id)))
                    .padding(top = 9.dp, bottom = 9.dp, start = 4.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(GlanceModifier.defaultWeight()) {
                    // each title sits on its own direction's side, as in the app (FR-DESIGN-3)
                    Text(
                        row.title,
                        style = style(
                            p.ink, 15, FontFamily.SansSerif,
                            if (focused) FontWeight.Medium else FontWeight.Normal,
                            if (row.title.isRtl()) TextAlign.Right else TextAlign.Left,
                        ),
                        modifier = GlanceModifier.fillMaxWidth(),
                        maxLines = 2,
                    )
                    if (row.meta != null) {
                        Text(
                            row.meta,
                            style = style(p.muted, 12, FontFamily.SansSerif),
                            modifier = GlanceModifier.fillMaxWidth().padding(top = 2.dp),
                            maxLines = 1,
                        )
                    }
                }
                when (row.due) {
                    DueIndicator.DEADLINE -> Pill("DEADLINE", p.due, p.due.a(0.12f))
                    DueIndicator.TODAY -> Pill("DUE TODAY", Color.White, p.due)
                    DueIndicator.NONE -> {}
                }
            }
        }
        Row(GlanceModifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Spacer(GlanceModifier.fillMaxWidth().height(1.dp).background(p.line))
        }
    }
}

@Composable
private fun Pill(text: String, color: Color, fill: Color) {
    Row {
        Spacer(GlanceModifier.width(8.dp))
        Box(GlanceModifier.background(fill).cornerRadius(4.dp).padding(horizontal = 6.dp, vertical = 3.dp)) {
            Text(text, style = style(color, 9, FontFamily.Monospace, FontWeight.Medium), maxLines = 1)
        }
    }
}

@Composable
private fun Message(p: Palette, title: String, line: String) {
    Column(
        GlanceModifier.fillMaxSize().clickable(open(WidgetRequest.Today)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = style(p.ink, 18, FontFamily.Serif, FontWeight.Medium, TextAlign.Center))
        Text(
            line,
            style = style(p.muted, 13, FontFamily.SansSerif, align = TextAlign.Center),
            modifier = GlanceModifier.padding(top = 4.dp),
        )
    }
}

private fun style(
    color: Color,
    size: Int,
    family: FontFamily,
    weight: FontWeight = FontWeight.Normal,
    align: TextAlign? = null,
) = TextStyle(color = ColorProvider(color), fontSize = size.sp, fontFamily = family, fontWeight = weight, textAlign = align)

/** Opens the app on [request], in the task that's already running if there is one. */
@Composable
private fun open(request: WidgetRequest): Action = actionStartActivity(
    Intent(LocalContext.current, MainActivity::class.java)
        .setData(request.toUri().toUri())
        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
)
