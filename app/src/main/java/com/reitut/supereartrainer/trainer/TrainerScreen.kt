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
import androidx.compose.ui.unit.Dp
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

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth > maxHeight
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
                    expandedHeight = if (wide) 48.dp else TopAppBarDefaults.TopAppBarExpandedHeight,
                )
            },
            bottomBar = {
                if (!wide) Buttons(model, session, 54.dp, Modifier.navigationBarsPadding().padding(20.dp, 8.dp, 20.dp, 16.dp))
            },
        ) { padding ->
            val content = Modifier.padding(padding).fillMaxSize().padding(horizontal = 20.dp)
            if (wide) WideContent(model, session, progress, content) else {
                Column(content.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                    StreakBar(progress)
                    Spacer(Modifier.height(20.dp))
                    Prompt(session)
                    Spacer(Modifier.height(18.dp))
                    // Slots and keys together need the room, or a small phone would have to scroll.
                    PlayButton(model, if (sequence && question.keyboard) 72.dp else 104.dp)
                    Feedback(session, Modifier.heightIn(min = 84.dp).padding(vertical = 12.dp))
                    if (sequence) {
                        Slots(session)
                        Spacer(Modifier.height(16.dp))
                    }
                    Answer(session, model.data.noteInput, if (sequence) 268.dp else 290.dp, model::pick)
                    Spacer(Modifier.height(12.dp))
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

/** Phone on its side: the question and buttons on the left, so the answers get the full height on the right. */
@Composable
private fun WideContent(model: AppViewModel, session: Session, progress: Progress, modifier: Modifier) {
    val sequence = session.question.answer.size > 1
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                StreakBar(progress)
                Row(Modifier.padding(vertical = 8.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                    PlayButton(model, 72.dp)
                    // With slots there is no room below, so the result takes the place of the instruction.
                    if (sequence && session.checked) Feedback(session, Modifier.weight(1f)) else Prompt(session, Modifier.weight(1f))
                }
                if (sequence) Slots(session) else Feedback(session, Modifier.padding(vertical = 4.dp))
            }
            Buttons(model, session, 48.dp, Modifier.padding(vertical = 4.dp))
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            val height = maxHeight
            Box(Modifier.verticalScroll(rememberScrollState())) {
                Answer(session, model.data.noteInput, height, model::pick)
            }
        }
    }
}

@Composable
private fun Prompt(session: Session, modifier: Modifier = Modifier) {
    Text(session.question.prompt, modifier, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
}

@Composable
private fun PlayButton(model: AppViewModel, size: Dp) {
    Surface(model::replay, Modifier.size(size), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primary) {
        Box(contentAlignment = Alignment.Center) { Icon(painterResource(R.drawable.ic_play), "Play again", Modifier.size(size * 0.44f)) }
    }
}

@Composable
private fun Answer(session: Session, noteInput: NoteInput, height: Dp, onPick: (String) -> Unit) {
    Column(Modifier.widthIn(max = 560.dp)) {
        when {
            !session.question.keyboard -> Options(session, onPick)
            noteInput == NoteInput.GUITAR -> GuitarNeck(session, stringGapFor(height), onPick)
            else -> Keyboard(session, height, onPick)
        }
    }
}

@Composable
private fun Buttons(model: AppViewModel, session: Session, height: Dp, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val button = Modifier.weight(1f).heightIn(min = height)
        if (session.question.answer.size > 1 && !session.checked) {
            OutlinedButton(model::undo, button, enabled = session.picked.isNotEmpty(), shape = MaterialTheme.shapes.medium) { Text("Undo") }
            Button(model::check, button, enabled = session.complete, shape = MaterialTheme.shapes.medium) { Text("Check") }
        } else {
            Button(model::next, button, enabled = session.checked, shape = MaterialTheme.shapes.medium) { Text("Next") }
        }
    }
}

@Composable
private fun StreakBar(progress: Progress) {
    val step = if (progress.streak > 0 && progress.streak % STREAK_GOAL == 0) STREAK_GOAL else progress.streak % STREAK_GOAL
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(top = 4.dp)) {
        Row(Modifier.clearAndSetSemantics { contentDescription = "Streak ${progress.streak}, best ${progress.bestStreak}" }) {
            Text("Streak ${progress.streak}", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text("Best ${progress.bestStreak}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator({ step / STREAK_GOAL.toFloat() }, Modifier.fillMaxWidth().height(6.dp),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest, drawStopIndicator = {})
    }
}

/** Portrait passes a minimum height, so the answers below never jump. */
@Composable
private fun Feedback(session: Session, modifier: Modifier) {
    val colors = LocalAnswerColors.current
    Column(
        modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        if (session.checked) {
            Text(if (session.correct) "Correct" else "Not quite", color = if (session.correct) colors.right else colors.wrong,
                style = MaterialTheme.typography.titleMedium)
            Text(session.question.reveal, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
    }
}
