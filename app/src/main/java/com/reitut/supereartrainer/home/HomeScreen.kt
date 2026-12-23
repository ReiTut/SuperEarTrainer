package com.reitut.supereartrainer.home

import com.reitut.supereartrainer.AppViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reitut.supereartrainer.R
import com.reitut.supereartrainer.data.Progress
import com.reitut.supereartrainer.design.messageHost
import com.reitut.supereartrainer.exercises.Mode
import com.reitut.supereartrainer.updates.UpdateState

@Composable
fun HomeScreen(model: AppViewModel) {
    val update by model.updater.state.collectAsStateWithLifecycle()
    val host = messageHost(model.message) { model.message = null }
    Scaffold(snackbarHost = { SnackbarHost(host) }) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(320.dp),
            contentPadding = PaddingValues(20.dp, padding.calculateTopPadding() + 12.dp, 20.dp, padding.calculateBottomPadding() + 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Super Ear Trainer", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                    IconButton({ model.showSettings = true }) { Icon(painterResource(R.drawable.ic_settings), "Settings") }
                }
            }
            (update as? UpdateState.Ready)?.let { ready ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Version ${ready.version} is ready to install.", Modifier.weight(1f))
                            Spacer(Modifier.width(12.dp))
                            Button({ model.installUpdate(ready) }, shape = MaterialTheme.shapes.medium) { Text("Install") }
                        }
                    }
                }
            }
            section("Build your ear", listOf(Mode.PITCH, Mode.INTERVALS, Mode.CHORDS, Mode.SCALES), model)
            section("Use it in music", listOf(Mode.DEGREES, Mode.PROGRESSIONS, Mode.MELODY, Mode.TUNING), model)
        }
    }
}

private fun LazyGridScope.section(title: String, modes: List<Mode>, model: AppViewModel) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        Text(title, Modifier.padding(top = 14.dp, bottom = 2.dp).semantics { heading() },
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
    }
    items(modes) { mode -> ModeCard(mode, model.data.of(mode)) { model.open(mode) } }
}

@Composable
private fun ModeCard(mode: Mode, progress: Progress, onClick: () -> Unit) {
    Surface(onClick, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(52.dp), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(mode.icon), null, Modifier.size(30.dp))
                }
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(mode.title, style = MaterialTheme.typography.titleMedium)
                Text(mode.blurb, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Level ${progress.level}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                val tally = progress.tally
                if (tally.total > 0) Text("${tally.correct * 100 / tally.total}% right",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private val Mode.icon get() = when (this) {
    Mode.PITCH -> R.drawable.ic_pitch
    Mode.INTERVALS -> R.drawable.ic_intervals
    Mode.CHORDS -> R.drawable.ic_chords
    Mode.SCALES -> R.drawable.ic_scales
    Mode.DEGREES -> R.drawable.ic_play_by_ear
    Mode.PROGRESSIONS -> R.drawable.ic_progressions
    Mode.MELODY -> R.drawable.ic_transcription
    Mode.TUNING -> R.drawable.ic_tuning
}
