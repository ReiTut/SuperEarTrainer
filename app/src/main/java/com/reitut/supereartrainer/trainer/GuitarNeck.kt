package com.reitut.supereartrainer.trainer

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.Session
import com.reitut.supereartrainer.design.LocalAnswerColors
import com.reitut.supereartrainer.theory.noteName

/** Open strings in standard tuning as MIDI notes, from string 1 (high E, drawn on top) to string 6 (low E). */
internal val OPEN_STRINGS = listOf(64, 59, 55, 50, 45, 40)
/** Five neighbouring frets hold every note over more than two octaves, enough for the choices of any question. */
internal const val FRETS_SHOWN = 5

/** First fret of the lowest section that holds all [options]: 0 (open strings), 5, 10 or 15. */
internal fun sectionStart(options: List<String>) = (0..15 step FRETS_SHOWN).first { start ->
    val shown = OPEN_STRINGS.indices.flatMap { string -> (start until start + FRETS_SHOWN).map { neckNote(string, it) } }
    shown.containsAll(options)
}

/** The exact note, such as "E4". [string] is 0 for the high E; [fret] is 0 for the open string. */
internal fun neckNote(string: Int, fret: Int) = noteName(OPEN_STRINGS[string] + fret)

internal val STRING_GAP = 44.dp
private val FRET_NUMBERS = 26.dp

/** String spacing that fits the whole neck in [height], but never too small to tap. */
internal fun stringGapFor(height: Dp) = ((height - FRET_NUMBERS) / OPEN_STRINGS.size).coerceIn(30.dp, STRING_GAP)

/** The five frets that hold the choices, as wide as the screen. The same note can be on more than one string. */
@Composable
internal fun GuitarNeck(session: Session, stringGap: Dp = STRING_GAP, onPick: (String) -> Unit) {
    val density = LocalDensity.current
    val start = sectionStart(session.question.options)
    val frets = start until start + FRETS_SHOWN
    // The spots have a fixed size, so very large text would not fit. Screen readers get the full name.
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(if (stringGap < STRING_GAP) 1f else 1.2f))) {
        Column(Modifier.fillMaxWidth()) {
            BoxWithConstraints(
                Modifier.fillMaxWidth().height(stringGap * OPEN_STRINGS.size)
                    .clip(MaterialTheme.shapes.medium).drawBehind { drawNeck(frets) },
            ) {
                val width = maxWidth / FRETS_SHOWN
                for (string in OPEN_STRINGS.indices) for (fret in frets) {
                    val name = neckNote(string, fret)
                    if (name in session.question.options) {
                        Spot(session, name, string, fret, stringGap < STRING_GAP, Modifier.offset(width * (fret - start), stringGap * string).size(width, stringGap), onPick)
                    }
                }
            }
            Row(Modifier.padding(top = 4.dp).clearAndSetSemantics {}) {
                for (fret in frets) Text(
                    if (fret == 0) "Open" else "$fret", Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Spot(session: Session, name: String, string: Int, fret: Int, oneLine: Boolean, modifier: Modifier, onPick: (String) -> Unit) {
    val colors = LocalAnswerColors.current
    val mark = session.mark(name)
    Surface(
        onClick = { onPick(name) },
        enabled = !session.checked,
        modifier = modifier.padding(if (oneLine) 3.dp else 8.dp, 3.dp)
            .semantics { contentDescription = "${name.replace("/", " or ")}, string ${string + 1}, ${if (fret == 0) "open" else "fret $fret"}" }
            .describe(mark),
        shape = MaterialTheme.shapes.small,
        color = when (mark) { Mark.RIGHT -> colors.rightFill; Mark.WRONG -> colors.wrongFill; Mark.NONE -> Color(0xFFFDFDFF) },
        contentColor = when (mark) { Mark.RIGHT -> colors.right; Mark.WRONG -> colors.wrong; Mark.NONE -> Color(0xFF23273A) },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(if (oneLine) name else name.replace("/", "\n"), Modifier.clearAndSetSemantics {}, textAlign = TextAlign.Center,
                style = if ('/' in name) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
        }
    }
}

private fun DrawScope.drawNeck(frets: IntRange) {
    val fretWidth = size.width / FRETS_SHOWN
    val gap = size.height / OPEN_STRINGS.size
    drawRect(Color(0xFF23273A))
    if (frets.first == 0) drawRect(Color(0xFF3A4058), size = size.copy(width = fretWidth)) // open strings, before the nut
    val inlay = Color(0xFF59607C)
    frets.forEachIndexed { i, fret ->
        val center = (i + 0.5f) * fretWidth
        if (fret in listOf(3, 5, 7, 9, 15, 17, 19)) drawCircle(inlay, 7.dp.toPx(), Offset(center, size.height / 2))
        if (fret == 12) for (y in listOf(gap * 2, gap * 4)) drawCircle(inlay, 7.dp.toPx(), Offset(center, y))
        val x = i * fretWidth
        if (fret == 1) drawLine(Color(0xFFE8EAF3), Offset(x, 0f), Offset(x, size.height), 5.dp.toPx()) // the nut
        else if (i > 0) drawLine(Color(0xFF868CA3), Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
    }
    for (string in OPEN_STRINGS.indices) {
        val y = (string + 0.5f) * gap
        drawLine(Color(0xFFC3C7D3), Offset(0f, y), Offset(size.width, y), (1f + string * 0.45f).dp.toPx())
    }
}
