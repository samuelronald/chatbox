package com.example.sudoku.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.sudoku.engine.Cell
import com.example.sudoku.viewmodel.GameViewModel

@Composable
fun GameScreen(levelKey: String, vm: GameViewModel, onBack: () -> Unit) {
	LaunchedEffect(levelKey) { vm.newGame(levelKey) }
	Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
		TopAppBar(title = { Text("$levelKey • ${formatTime(vm.elapsedSeconds)} • Score: ${vm.score}") })
		Spacer(Modifier.height(8.dp))
		Board(vm)
		Spacer(Modifier.height(12.dp))
		Text("Erreurs: ${vm.mistakes} • Indices: ${vm.hintsLeft}")
		Spacer(Modifier.height(8.dp))
		Controls(vm)
		Spacer(Modifier.height(8.dp))
		Button(onClick = onBack) { Text("Retour") }
	}
}

private fun formatTime(sec: Long): String {
	val m = sec / 60
	val s = sec % 60
	return String.format("%02d:%02d", m, s)
}

@Composable
private fun Board(vm: GameViewModel) {
	val cellSize = 40.dp
	Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
		for (r in 0 until 9) {
			Row {
				for (c in 0 until 9) {
					val cell = vm.board.cellAt(r, c)
					CellView(cell, isSelected = vm.selectedRow == r && vm.selectedCol == c) {
						vm.select(r, c)
					}
					Spacer(Modifier.width(if (c % 3 == 2 && c != 8) 4.dp else 1.dp))
				}
			}
			Spacer(Modifier.height(if (r % 3 == 2 && r != 8) 4.dp else 1.dp))
		}
	}
}

@Composable
private fun CellView(cell: Cell, isSelected: Boolean, onClick: () -> Unit) {
	val bg = when {
		isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
		cell.isGiven -> MaterialTheme.colorScheme.surfaceVariant
		else -> Color.Transparent
	}
	Box(
		modifier = Modifier
			.size(36.dp)
			.border(1.dp, Color.LightGray)
			.background(bg)
			.clickable(onClick = onClick),
		contentAlignment = Alignment.Center
	) {
		when {
			cell.value != null -> Text(cell.value.toString(), fontWeight = if (cell.isGiven) FontWeight.Bold else FontWeight.Normal)
			cell.tempValue != null -> Text(cell.tempValue.toString(), color = Color.Red)
			cell.notes.isNotEmpty() -> NotesGrid(cell.notes)
			else -> Text("")
		}
	}
}

@Composable
private fun NotesGrid(notes: Set<Int>) {
	val numbers = (1..9).map { it to notes.contains(it) }
	val rows = numbers.chunked(3)
	Column {
		for (row in rows) {
			Row {
				for ((n, on) in row) {
					Box(Modifier.size(12.dp), contentAlignment = Alignment.Center) {
						Text(if (on) n.toString() else "", fontSize = MaterialTheme.typography.labelSmall.fontSize, textAlign = TextAlign.Center)
					}
				}
			}
		}
	}
}

@Composable
private fun Controls(vm: GameViewModel) {
	Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
		Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			Button(onClick = { vm.toggleNotes() }) { Text(if (vm.isNotesMode) "Notes: ON" else "Notes: OFF") }
			Button(onClick = { vm.erase() }) { Text("Effacer") }
			Button(onClick = { vm.hint() }, enabled = vm.hintsLeft > 0) { Text("Indice") }
		}
		Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			for (n in 1..9) {
				Button(onClick = { vm.input(n) }) { Text(n.toString()) }
			}
		}
	}
}