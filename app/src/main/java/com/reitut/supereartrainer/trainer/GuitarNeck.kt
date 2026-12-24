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
import androidx.compose.ui.unit.sp
import com.reitut.supereartrainer.Session
import com.reitut.supereartrainer.design.LocalAnswerColors
import com.reitut.supereartrainer.theory.noteName

/** Open strings in standard tuning as MIDI notes, from string 1 (high E, drawn on top) to string 6 (low E). */
internal val OPEN_STRINGS = listOf(64, 59, 55, 50, 45, 40)
/** Five neighbouring frets hold every note over more than two octaves, enough for the choices of any question. */
private const val FRETS_USED = 5
private val DOTTED_FRETS = setOf(3, 5, 7, 9, 12, 15, 17, 19)

/** The lowest five frets that hold all [options]. Fret 0 is the open string. */
internal fun usedFrets(options: List<String>) = listOf(0, 5, 8, 10, 15).map { it until it + FRETS_USED }.first { frets ->
    OPEN_STRINGS.indices.flatMap { string -> frets.map { neckNote(string, it) } }.containsAll(options)
}

/** The open strings and twelve frets. Choices above fret 12 move the neck up, still thirteen columns. */
internal fun shownFrets(used: IntRange) = if (used.last <= 12) 0..12 else 7..19

/**
 * Where each of the [shown] frets begins, as a part of the neck's width, and the end of the last one.
 * When equal frets would be too narrow to tap, the ones without choices become thin.
 */
internal fun fretEdges(shown: IntRange, used: IntRange, width: Dp): List<Float> {
    val narrow = width / shown.count() < 48.dp
    val weights = shown.map { if (narrow && it !in used) 0.3f else 1f }
    return weights.runningFold(0f, Float::plus).map { it / weights.sum() }
}

/** The exact note, such as "E4". [string] is 0 for the high E; [fret] is 0 for the open string. */
internal fun neckNote(string: Int, fret: Int) = noteName(OPEN_STRINGS[string] + fret)

internal val STRING_GAP = 44.dp
private val FRET_NUMBERS = 26.dp

/** String spacing that fits the whole neck in [height], but never too small to tap. */
internal fun stringGapFor(height: Dp) = ((height - FRET_NUMBERS) / OPEN_STRINGS.size).coerceIn(30.dp, STRING_GAP)

/** Twelve frets as wide as the screen, with the choices on five of them. The same note can be on more than one string. */
@Composable
internal fun GuitarNeck(session: Session, stringGap: Dp = STRING_GAP, onPick: (String) -> Unit) {
    val density = LocalDensity.current
    val used = usedFrets(session.question.options)
    val shown = shownFrets(used)
    // The spots have a fixed size, so very large text would not fit. Screen readers get the full name.
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(if (stringGap < STRING_GAP) 1f else 1.2f))) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val width = maxWidth
            val edges = fretEdges(shown, used, width)
            Column {
                Box(
                    Modifier.fillMaxWidth().height(stringGap * OPEN_STRINGS.size)
                        .clip(MaterialTheme.shapes.medium).drawBehind { drawNeck(shown, edges) },
                ) {
                    for (string in OPEN_STRINGS.indices) for (fret in used) {
                        val name = neckNote(string, fret)
                        if (name in session.question.options) {
                            val i = fret - shown.first
                            val spot = Modifier.offset(width * edges[i], stringGap * string).size(width * (edges[i + 1] - edges[i]), stringGap)
                            Spot(session, name, string, fret, stringGap < STRING_GAP, spot, onPick)
                        }
                    }
                }
                Row(Modifier.padding(top = 4.dp).clearAndSetSemantics {}) {
                    shown.forEachIndexed { i, fret ->
                        val part = edges[i + 1] - edges[i]
                        // Thin frets have no room for the word, and very thin ones not for every number.
                        val label = when {
                            fret == 0 -> if (width * part < 32.dp) "" else "Open"
                            width * part < 18.dp && fret !in DOTTED_FRETS -> ""
                            else -> "$fret"
                        }
                        Text(label, Modifier.weight(part).wrapContentWidth(unbounded = true),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** With [short], the strings are close together, and so are the two names of a black key. */
@Composable
private fun Spot(session: Session, name: String, string: Int, fret: Int, short: Boolean, modifier: Modifier, onPick: (String) -> Unit) {
    val colors = LocalAnswerColors.current
    val mark = session.mark(name)
    val twoNames = MaterialTheme.typography.labelMedium.let { if (short) it.copy(lineHeight = 12.sp) else it }
    Surface(
        onClick = { onPick(name) },
        enabled = !session.checked,
        modifier = modifier.padding(4.dp, 3.dp)
            .semantics { contentDescription = "${name.replace("/", " or ")}, string ${string + 1}, ${if (fret == 0) "open" else "fret $fret"}" }
            .describe(mark),
        shape = MaterialTheme.shapes.small,
        color = when (mark) { Mark.RIGHT -> colors.rightFill; Mark.WRONG -> colors.wrongFill; Mark.NONE -> Color(0xFFFDFDFF) },
        contentColor = when (mark) { Mark.RIGHT -> colors.right; Mark.WRONG -> colors.wrong; Mark.NONE -> Color(0xFF23273A) },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(name.replace("/", "\n"), Modifier.clearAndSetSemantics {}, textAlign = TextAlign.Center,
                style = if ('/' in name) twoNames else MaterialTheme.typography.titleMedium)
        }
    }
}

private fun DrawScope.drawNeck(frets: IntRange, edges: List<Float>) {
    val gap = size.height / OPEN_STRINGS.size
    drawRect(Color(0xFF23273A))
    if (frets.first == 0) drawRect(Color(0xFF3A4058), size = size.copy(width = size.width * edges[1])) // open strings, before the nut
    val inlay = Color(0xFF59607C)
    frets.forEachIndexed { i, fret ->
        val x = size.width * edges[i]
        val fretWidth = size.width * edges[i + 1] - x
        val center = x + fretWidth / 2
        val radius = minOf(7.dp.toPx(), fretWidth / 4)
        if (fret == 12) for (y in listOf(gap * 2, gap * 4)) drawCircle(inlay, radius, Offset(center, y))
        else if (fret in DOTTED_FRETS) drawCircle(inlay, radius, Offset(center, size.height / 2))
        if (fret == 1) drawLine(Color(0xFFE8EAF3), Offset(x, 0f), Offset(x, size.height), 5.dp.toPx()) // the nut
        else if (i > 0) drawLine(Color(0xFF868CA3), Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
    }
    for (string in OPEN_STRINGS.indices) {
        val y = (string + 0.5f) * gap
        drawLine(Color(0xFFC3C7D3), Offset(0f, y), Offset(size.width, y), (1f + string * 0.45f).dp.toPx())
    }
}
