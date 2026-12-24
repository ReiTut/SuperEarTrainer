package com.reitut.supereartrainer.trainer

import com.reitut.supereartrainer.Session
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.design.LocalAnswerColors
import com.reitut.supereartrainer.exercises.HIGHEST_NOTE
import com.reitut.supereartrainer.exercises.LOWEST_NOTE
import com.reitut.supereartrainer.theory.noteName

@Composable
internal fun Slots(session: Session) {
    val colors = LocalAnswerColors.current
    val given = listOfNotNull(session.question.given)
    val answer = session.question.answer
    // Eight slots, the longest melody, fit in one row on a phone 360 dp wide.
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (given + answer.indices.map { session.picked.getOrNull(it) }).forEachIndexed { i, label ->
            val n = i - given.size
            val right = session.checked && n >= 0 && label == answer[n]
            val color = when {
                n < 0 -> MaterialTheme.colorScheme.primaryContainer
                !session.checked -> MaterialTheme.colorScheme.surfaceContainerHighest
                right -> colors.rightFill
                else -> colors.wrongFill
            }
            Surface(color = color, shape = MaterialTheme.shapes.small, border = if (n == session.picked.size) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null) {
                Box(Modifier.defaultMinSize(minWidth = 36.dp, minHeight = 46.dp).padding(horizontal = 3.dp), contentAlignment = Alignment.Center) {
                    Text((if (session.question.keyboard) label?.replace("/", "\n") else label) ?: "", textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.semantics { contentDescription = "Position ${i + 1}: ${label ?: "empty"}" })
                }
            }
        }
    }
}

internal enum class Mark { NONE, RIGHT, WRONG }

internal fun Session.mark(option: String) = when {
    !checked || question.answer.size > 1 -> Mark.NONE
    option == question.answer[0] -> Mark.RIGHT
    option == picked[0] -> Mark.WRONG
    else -> Mark.NONE
}

internal fun Modifier.describe(mark: Mark) = semantics {
    if (mark != Mark.NONE) stateDescription = if (mark == Mark.RIGHT) "Right answer" else "Your answer, wrong"
}

@Composable
internal fun Options(session: Session, onPick: (String) -> Unit) {
    val colors = LocalAnswerColors.current
    val options = session.question.options
    val columns = if (options.size == 3 || options.size > 8) 3 else 2
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(columns).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { option ->
                    val mark = session.mark(option)
                    Surface(
                        onClick = { onPick(option) },
                        enabled = !session.checked,
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 54.dp).describe(mark),
                        shape = MaterialTheme.shapes.medium,
                        color = when (mark) { Mark.RIGHT -> colors.rightFill; Mark.WRONG -> colors.wrongFill; Mark.NONE -> MaterialTheme.colorScheme.surfaceContainer },
                        contentColor = when (mark) { Mark.RIGHT -> colors.right; Mark.WRONG -> colors.wrong; Mark.NONE -> MaterialTheme.colorScheme.onSurface },
                        border = BorderStroke(1.dp, when (mark) { Mark.RIGHT -> colors.right; Mark.WRONG -> colors.wrong; Mark.NONE -> MaterialTheme.colorScheme.outlineVariant }),
                    ) {
                        Box(Modifier.padding(6.dp), contentAlignment = Alignment.Center) {
                            Text(option, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** One row of keys for each octave that has a choice, the highest on top. */
@Composable
internal fun Keyboard(session: Session, height: Dp, onPick: (String) -> Unit) {
    val octaves = (HIGHEST_NOTE / 12 downTo LOWEST_NOTE / 12).map { it * 12 }
        .filter { c -> (c until c + 12).any { noteName(it) in session.question.options } }
    val gap = 6.dp
    val row = ((height - gap * (octaves.size - 1)) / octaves.size).coerceIn(72.dp, 190.dp)
    // Like the guitar neck, the keys have a fixed size, so very large text would not fit.
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.2f))) {
        Column(verticalArrangement = Arrangement.spacedBy(gap)) { octaves.forEach { Octave(session, it, row, onPick) } }
    }
}

/** [c] is the MIDI number of the row's C. */
@Composable
private fun Octave(session: Session, c: Int, height: Dp, onPick: (String) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(height)) {
        val white = maxWidth / 7
        listOf(0, 2, 4, 5, 7, 9, 11).forEachIndexed { i, step ->
            Key(session, noteName(c + step), false, Modifier.offset(x = white * i).size(white, height).padding(horizontal = 1.5.dp), onPick)
        }
        val black = white * 0.68f
        listOf(1 to 1, 3 to 2, 6 to 4, 8 to 5, 10 to 6).forEach { (step, edge) ->
            Key(session, noteName(c + step), true, Modifier.offset(x = white * edge - black / 2).size(black, height * 0.6f), onPick)
        }
    }
}

@Composable
private fun Key(session: Session, name: String, black: Boolean, modifier: Modifier, onPick: (String) -> Unit) {
    val colors = LocalAnswerColors.current
    val mark = session.mark(name)
    val inPlay = name in session.question.options
    val base = if (black) Color(0xFF23273A) else Color(0xFFFDFDFF)
    val ink = if (black) Color.White else Color(0xFF23273A)
    val fill = when { mark == Mark.RIGHT -> colors.rightFill; mark == Mark.WRONG -> colors.wrongFill; inPlay -> base; black -> Color(0xFF7C8193); else -> Color(0xFFC3C7D3) }
    Surface(
        onClick = { onPick(name) },
        enabled = inPlay && !session.checked,
        modifier = modifier.semantics { contentDescription = name.replace("/", " or ") }.describe(mark),
        shape = MaterialTheme.shapes.medium.copy(topStart = CornerSize(4.dp), topEnd = CornerSize(4.dp)),
        color = fill,
        contentColor = when (mark) { Mark.RIGHT -> colors.right; Mark.WRONG -> colors.wrong; Mark.NONE -> ink },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(Modifier.padding(bottom = 10.dp), contentAlignment = Alignment.BottomCenter) {
            if (inPlay) Text(name.replace("/", "\n"), Modifier.clearAndSetSemantics {}, textAlign = TextAlign.Center,
                style = if (black) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
        }
    }
}
