package com.monora.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState

class NowPlayingWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WidgetBody()
            }
        }
    }
}

class NowPlayingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = NowPlayingWidget()
}

class WidgetToggleAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        PlayerState.initialize()
        PlayerState.togglePlay()
        NowPlayingWidget().update(context, glanceId)
    }
}

class WidgetNextAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MonoraActions.skipNext()
        NowPlayingWidget().update(context, glanceId)
    }
}

class WidgetPreviousAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MonoraActions.skipPrevious()
        NowPlayingWidget().update(context, glanceId)
    }
}

@Composable
private fun WidgetBody() {
    val state = PlayerState.state.value
    val track = state.currentTrack
    val background = ColorProvider(Color(0xFF0A0A0A))
    val primary = ColorProvider(Color(0xFFE8E8E8))
    val secondary = ColorProvider(Color(0xFF8A8A8A))
    val accent = ColorProvider(Color(0xFFFF3B30))

    Box(
        modifier = GlanceModifier.fillMaxSize().background(background).padding(12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (track == null) {
            Text(
                text = "MONORA",
                style = TextStyle(color = secondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
        } else {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = track.title,
                        style = TextStyle(color = primary, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    Text(
                        text = track.artist,
                        style = TextStyle(color = secondary, fontSize = 11.sp),
                        maxLines = 1
                    )
                }
                Spacer(modifier = GlanceModifier.width(8.dp))
                WidgetDot(action = WidgetPreviousAction::class.java, color = secondary)
                Spacer(modifier = GlanceModifier.width(10.dp))
                WidgetDot(action = WidgetToggleAction::class.java, color = if (state.isPlaying) accent else primary)
                Spacer(modifier = GlanceModifier.width(10.dp))
                WidgetDot(action = WidgetNextAction::class.java, color = secondary)
            }
        }
    }
}

@Composable
private fun WidgetDot(action: Class<out ActionCallback>, color: ColorProvider) {
    Box(
        modifier = GlanceModifier
            .size(34.dp)
            .background(ColorProvider(Color(0xFF1C1C1C)))
            .clickable(actionRunCallback(action)),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = GlanceModifier.size(10.dp).background(color)) {}
    }
}
