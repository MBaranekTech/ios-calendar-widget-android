package com.mba.calendarwidget.widget

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ColumnScope
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.mba.calendarwidget.R
import com.mba.calendarwidget.config.WidgetConfigActivity
import com.mba.calendarwidget.data.CalendarRepository
import com.mba.calendarwidget.data.EventItem
import com.mba.calendarwidget.data.EventLogic
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale

class CalendarWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Single
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = CalendarRepository(context)
        val hasPermission = repository.hasPermission()
        val zone = ZoneId.systemDefault()
        val events =
            if (hasPermission) {
                EventLogic.displayEvents(repository.todaysEvents(zone), System.currentTimeMillis())
            } else {
                emptyList()
            }
        val today = LocalDate.now(zone)
        val use24h = DateFormat.is24HourFormat(context)

        provideContent {
            val mode = ThemeMode.resolve(currentState(ThemeModeKey), currentState(DarkThemeKey))
            WidgetContent(
                colors = colorsFor(mode),
                today = today,
                events = events,
                hasPermission = hasPermission,
                zone = zone,
                use24h = use24h,
            )
        }
    }
}

@Composable
private fun WidgetContent(
    colors: WidgetColors,
    today: LocalDate,
    events: List<EventItem>,
    hasPermission: Boolean,
    zone: ZoneId,
    use24h: Boolean,
) {
    val context = LocalContext.current
    val locale = Locale.getDefault()
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(colors.background)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(
                actionStartActivity(
                    if (hasPermission) openCalendarAppIntent() else configActivityIntent(context)
                )
            ),
    ) {
        Text(
            text = today.dayOfWeek.getDisplayName(DateTextStyle.FULL, locale).uppercase(locale),
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(colors.accent),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(
            text = today.dayOfMonth.toString(),
            style = TextStyle(
                color = ColorProvider(colors.primary),
                fontSize = 34.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        Spacer(GlanceModifier.height(6.dp))
        when {
            !hasPermission -> CenteredMessage(context.getString(R.string.grant_access), colors)
            events.isEmpty() -> CenteredMessage(context.getString(R.string.no_events), colors)
            else -> EventList(events, colors, zone, use24h, locale)
        }
    }
}

@Composable
private fun ColumnScope.CenteredMessage(
    message: String,
    colors: WidgetColors,
    modifier: GlanceModifier = GlanceModifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().defaultWeight(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = TextStyle(color = ColorProvider(colors.secondary), fontSize = 15.sp),
        )
    }
}

@Composable
private fun ColumnScope.EventList(
    events: List<EventItem>,
    colors: WidgetColors,
    zone: ZoneId,
    use24h: Boolean,
    locale: Locale,
) {
    // A LazyColumn is backed by a scrollable ListView, so days with many events scroll.
    LazyColumn(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
        items(events.size) { index ->
            EventRow(events[index], colors, zone, use24h, locale)
        }
    }
}

@Composable
private fun EventRow(
    event: EventItem,
    colors: WidgetColors,
    zone: ZoneId,
    use24h: Boolean,
    locale: Locale,
) {
    val context = LocalContext.current
    // DISPLAY_COLOR already falls back event -> calendar; 0 means neither was set.
    val barColor = if (event.color != 0) Color(0xFF000000.toInt() or event.color) else colors.accent
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clickable(actionStartActivity(viewEventIntent(event))),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(GlanceModifier.width(3.dp).height(28.dp).cornerRadius(2.dp).background(barColor)) {}
        Spacer(GlanceModifier.width(7.dp))
        Column {
            Text(
                text = event.title,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(colors.primary),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Text(
                text = EventLogic.timeLabel(event, zone, use24h, locale)
                    ?: context.getString(R.string.all_day),
                maxLines = 1,
                style = TextStyle(color = ColorProvider(colors.secondary), fontSize = 11.sp),
            )
        }
    }
}

private fun openCalendarAppIntent(): Intent =
    Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

private fun configActivityIntent(context: Context): Intent =
    Intent(context, WidgetConfigActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

private fun viewEventIntent(event: EventItem): Intent =
    Intent(
        Intent.ACTION_VIEW,
        ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.id),
    )
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.begin)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.end)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
