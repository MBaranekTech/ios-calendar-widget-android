package com.mba.calendarwidget.config

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.lifecycleScope
import com.mba.calendarwidget.R
import com.mba.calendarwidget.refresh.RefreshScheduler
import com.mba.calendarwidget.widget.CalendarWidget
import com.mba.calendarwidget.widget.DarkThemeKey
import com.mba.calendarwidget.widget.ThemeMode
import com.mba.calendarwidget.widget.ThemeModeKey
import kotlinx.coroutines.launch

/**
 * Widget configuration screen: READ_CALENDAR permission plus the per-widget theme choice
 * (Dark, Light, Dark glass, Light glass). Launched on widget placement (with a widget id),
 * via Reconfigure, and as the app's launcher activity (without an id — permission and
 * instructions only).
 */
class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // targetSdk 35+ draws edge-to-edge; this keeps status-bar icons legible over our surface.
        enableEdgeToEdge()
        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        // Backing out of placement must cancel it.
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
        setContent {
            MaterialTheme {
                ConfigScreen(
                    widgetMode = appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID,
                    loadTheme = ::loadThemePreference,
                    onSave = ::saveAndFinish,
                )
            }
        }
    }

    private suspend fun loadThemePreference(): ThemeMode {
        val glanceId = runCatching {
            GlanceAppWidgetManager(this).getGlanceIdBy(appWidgetId)
        }.getOrNull() ?: return ThemeMode.DARK
        val prefs = getAppWidgetState(this, PreferencesGlanceStateDefinition, glanceId)
        return ThemeMode.resolve(prefs[ThemeModeKey], prefs[DarkThemeKey])
    }

    private fun saveAndFinish(mode: ThemeMode) {
        lifecycleScope.launch {
            val glanceId = runCatching {
                GlanceAppWidgetManager(this@WidgetConfigActivity).getGlanceIdBy(appWidgetId)
            }.getOrNull()
            if (glanceId != null) {
                updateAppWidgetState(this@WidgetConfigActivity, glanceId) { prefs ->
                    prefs[ThemeModeKey] = mode.storageValue
                }
                CalendarWidget().update(this@WidgetConfigActivity, glanceId)
            }
            RefreshScheduler.schedule(this@WidgetConfigActivity)
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
            finish()
        }
    }
}

@Composable
private fun ConfigScreen(
    widgetMode: Boolean,
    loadTheme: suspend () -> ThemeMode,
    onSave: (ThemeMode) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var granted by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.READ_CALENDAR) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var mode by remember { mutableStateOf(ThemeMode.DARK) }
    LaunchedEffect(Unit) { if (widgetMode) mode = loadTheme() }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result ->
        granted = result
        if (result) scope.launch { CalendarWidget().updateAll(context) }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
            if (granted) {
                Text(stringResource(R.string.permission_granted))
            } else {
                Text(stringResource(R.string.permission_needed))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.READ_CALENDAR) }) {
                    Text(stringResource(R.string.allow_access))
                }
            }
            if (widgetMode) {
                Text(stringResource(R.string.theme_label), style = MaterialTheme.typography.titleMedium)
                ThemePicker(selected = mode, onSelect = { mode = it })
                Text(
                    stringResource(R.string.glass_hint),
                    style = MaterialTheme.typography.bodySmall,
                )
                Button(onClick = { onSave(mode) }) {
                    Text(stringResource(R.string.save))
                }
            } else {
                Text(stringResource(R.string.launcher_hint))
            }
        }
    }
}

@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Column {
        ThemeMode.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = selected == option, onClick = { onSelect(option) })
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selected == option, onClick = { onSelect(option) })
                Text(stringResource(option.labelRes()))
            }
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.GLASS_DARK -> R.string.theme_glass_dark
    ThemeMode.GLASS_LIGHT -> R.string.theme_glass_light
}
