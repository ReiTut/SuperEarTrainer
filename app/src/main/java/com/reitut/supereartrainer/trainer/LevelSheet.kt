package com.reitut.supereartrainer.trainer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.exercises.LEVELS
import com.reitut.supereartrainer.exercises.Mode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LevelSheet(mode: Mode, current: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    ModalBottomSheet(onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp, 0.dp, 20.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${mode.title} level", Modifier.padding(bottom = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            LEVELS.forEachIndexed { i, name ->
                val selected = i + 1 == current
                Surface(
                    Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                ) {
                    Column(Modifier.selectable(selected, role = Role.RadioButton) { onPick(i + 1) }.padding(14.dp, 10.dp)) {
                        Text("${i + 1}. $name", style = MaterialTheme.typography.titleMedium)
                        Text(mode.levels[i], style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
