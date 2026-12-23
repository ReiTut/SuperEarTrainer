package com.reitut.supereartrainer.trainer

import com.reitut.supereartrainer.AppViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.R
import com.reitut.supereartrainer.Session
import com.reitut.supereartrainer.data.NoteInput
import com.reitut.supereartrainer.data.Progress
import com.reitut.supereartrainer.design.LocalAnswerColors
import com.reitut.supereartrainer.design.messageHost
import com.reitut.supereartrainer.exercises.LEVELS
import com.reitut.supereartrainer.exercises.STREAK_GOAL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerScreen(model: AppViewModel, session: Session) {
    val mode = session.mode
    val question = session.question
    val progress = model.data.of(mode)
    val sequence = question.answer.size > 1
    var pickLevel by rememberSaveable { mutableStateOf(false) }
    val host = messageHost(model.message) { model.message = null }

    Scaffold(
        snackbarHost = { SnackbarHost(host) },
        topBar = {
            TopAppBar(
                title = { Text(mode.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { IconButton(model::close) { Icon(painterResource(R.drawable.ic_back), "Back") } },
                actions = {
                    FilledTonalButton({ pickLevel = true }, Modifier.padding(end = 12.dp), shape = MaterialTheme.shapes.medium) {
                        Text(LEVELS[progress.level - 1], Modifier.clearAndSetSemantics { contentDescription = "Level: ${LEVELS[progress.level - 1]}. Change level" })
                    }
                },
            )
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp, 8.dp, 20.dp, 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            ) {
                val button = Modifier.weight(1f).heightIn(min = 54.dp)
                if (sequence && !session.checked) {
                    OutlinedButton(model::undo, button, enabled = session.picked.isNotEmpty(), shape = MaterialTheme.shapes.medium) { Text("Undo") }
                    Button(model::check, button, enabled = session.complete, shape = MaterialTheme.shapes.medium) { Text("Check") }
                } else {
                    Button(model::next, button, enabled = session.checked, shape = MaterialTheme.shapes.medium) { Text("Next") }
                }
            }
        },
    ) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val scroll = Modifier.verticalScroll(rememberScrollState())
            if (maxWidth > maxHeight) {
                Row(scroll.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Listen(model, session, progress) }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Answer(session, model.data.noteInput, model::pick) }
                }
            } else {
                Column(scroll.padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Listen(model, session, progress)
                    Answer(session, model.data.noteInput, model::pick)
                }
            }
        }
    }

    if (pickLevel) LevelSheet(mode, progress.level, { pickLevel = false }) { pickLevel = false; model.setLevel(mode, it) }
    if (model.offerLevelUp) AlertDialog(
        onDismissRequest = { model.answerLevelUp(false) },
        title = { Text("${progress.streak} right in a row") },
        text = { Text("Move up to ${LEVELS[progress.level]}? ${mode.levels[progress.level]}.") },
        confirmButton = { Button({ model.answerLevelUp(true) }, shape = MaterialTheme.shapes.medium) { Text("Move up") } },
        dismissButton = { TextButton({ model.answerLevelUp(false) }, shape = MaterialTheme.shapes.medium) { Text("Stay here") } },
    )
}

@Composable
private fun Listen(model: AppViewModel, session: Session, progress: Progress) {
    StreakBar(progress)
    Spacer(Modifier.height(20.dp))
    Text(session.question.prompt, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(18.dp))
    Surface(model::replay, Modifier.size(104.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primary) {
        Box(contentAlignment = Alignment.Center) { Icon(painterResource(R.drawable.ic_play), "Play again", Modifier.size(46.dp)) }
    }
    Feedback(session)
}

@Composable
private fun Answer(session: Session, noteInput: NoteInput, onPick: (String) -> Unit) {
    if (session.question.answer.size > 1) {
        Slots(session)
        Spacer(Modifier.height(16.dp))
    }
    Column(Modifier.widthIn(max = 560.dp)) {
        when {
            !session.question.keyboard -> Options(session, onPick)
            noteInput == NoteInput.GUITAR -> GuitarNeck(session, onPick)
            else -> Keyboard(session, onPick)
        }
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun StreakBar(progress: Progress) {
    val step = if (progress.streak > 0 && progress.streak % STREAK_GOAL == 0) STREAK_GOAL else progress.streak % STREAK_GOAL
    Column(Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(top = 4.dp)) {
        Row(Modifier.clearAndSetSemantics { contentDescription = "Streak ${progress.streak}, best ${progress.bestStreak}" }) {
            Text("Streak ${progress.streak}", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text("Best ${progress.bestStreak}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator({ step / STREAK_GOAL.toFloat() }, Modifier.fillMaxWidth().height(6.dp),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest, drawStopIndicator = {})
    }
}

/** Keeps its height before and after answering, so the buttons below never jump. */
@Composable
private fun Feedback(session: Session) {
    val colors = LocalAnswerColors.current
    Column(
        Modifier.fillMaxWidth().heightIn(min = 84.dp).padding(vertical = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        if (session.checked) {
            Text(if (session.correct) "Correct" else "Not quite", color = if (session.correct) colors.right else colors.wrong,
                style = MaterialTheme.typography.titleMedium)
            Text(session.question.reveal, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
    }
}
