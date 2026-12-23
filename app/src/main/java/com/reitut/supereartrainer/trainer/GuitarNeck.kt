package com.reitut.supereartrainer.trainer

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.Session
import com.reitut.supereartrainer.design.LocalAnswerColors
import com.reitut.supereartrainer.theory.PITCH_CLASSES

/** Open strings in standard tuning as MIDI notes, from string 1 (high E, drawn on top) to string 6 (low E). */
internal val OPEN_STRINGS = listOf(64, 59, 55, 50, 45, 40)
internal const val FRETS = 12

/** [string] is 0 for the high E; [fret] is 0 for the open string. */
internal fun neckNote(string: Int, fret: Int) = PITCH_CLASSES[(OPEN_STRINGS[string] + fret) % 12]

private val FRET_WIDTH = 56.dp
private val STRING_GAP = 44.dp

/** Six strings and twelve frets, scrolling sideways. A note counts wherever on the neck it is tapped. */
@Composable
internal fun GuitarNeck(session: Session, onPick: (String) -> Unit) {
    val density = LocalDensity.current
    // The spots have a fixed size, so very large text would not fit. Screen readers get the full name.
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.2f))) {
        Column(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            Box(
                Modifier.size(FRET_WIDTH * (FRETS + 1), STRING_GAP * OPEN_STRINGS.size)
                    .clip(MaterialTheme.shapes.medium).drawBehind { drawNeck() },
            ) {
                for (string in OPEN_STRINGS.indices) for (fret in 0..FRETS) {
                    val name = neckNote(string, fret)
                    if (name in session.question.options) Spot(session, name, string, fret, onPick)
                }
            }
            Row(Modifier.padding(top = 4.dp).clearAndSetSemantics {}) {
                for (fret in 0..FRETS) Text(
                    if (fret == 0) "Open" else "$fret", Modifier.width(FRET_WIDTH), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Spot(session: Session, name: String, string: Int, fret: Int, onPick: (String) -> Unit) {
    val colors = LocalAnswerColors.current
    val mark = session.mark(name)
    Surface(
        onClick = { onPick(name) },
        enabled = !session.checked,
        modifier = Modifier.offset(FRET_WIDTH * fret, STRING_GAP * string).size(FRET_WIDTH, STRING_GAP).padding(6.dp, 3.dp)
            .semantics { contentDescription = "${name.replace("/", " or ")}, string ${string + 1}, ${if (fret == 0) "open" else "fret $fret"}" }
            .describe(mark),
        shape = MaterialTheme.shapes.small,
        color = when (mark) { Mark.RIGHT -> colors.rightFill; Mark.WRONG -> colors.wrongFill; Mark.NONE -> Color(0xFFFDFDFF) },
        contentColor = when (mark) { Mark.RIGHT -> colors.right; Mark.WRONG -> colors.wrong; Mark.NONE -> Color(0xFF23273A) },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(name.replace("/", "\n"), Modifier.clearAndSetSemantics {}, textAlign = TextAlign.Center,
                style = if ('/' in name) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
        }
    }
}

private fun DrawScope.drawNeck() {
    val fretWidth = FRET_WIDTH.toPx()
    val gap = STRING_GAP.toPx()
    drawRect(Color(0xFF23273A))
    drawRect(Color(0xFF3A4058), size = size.copy(width = fretWidth)) // open strings, before the nut
    val inlay = Color(0xFF59607C)
    for (fret in listOf(3, 5, 7, 9)) drawCircle(inlay, 7.dp.toPx(), Offset((fret + 0.5f) * fretWidth, size.height / 2))
    for (y in listOf(gap * 2, gap * 4)) drawCircle(inlay, 7.dp.toPx(), Offset((FRETS + 0.5f) * fretWidth, y))
    for (fret in 1..FRETS) {
        val x = fret * fretWidth
        if (fret == 1) drawLine(Color(0xFFE8EAF3), Offset(x, 0f), Offset(x, size.height), 5.dp.toPx())
        else drawLine(Color(0xFF868CA3), Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
    }
    for (string in OPEN_STRINGS.indices) {
        val y = (string + 0.5f) * gap
        drawLine(Color(0xFFC3C7D3), Offset(0f, y), Offset(size.width, y), (1f + string * 0.45f).dp.toPx())
    }
}
