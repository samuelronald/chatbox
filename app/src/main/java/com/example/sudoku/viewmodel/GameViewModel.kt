package com.example.sudoku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sudoku.engine.Difficulty
import com.example.sudoku.engine.SudokuBoard
import com.example.sudoku.engine.SudokuGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {
	var board by mutableStateOf(SudokuBoard.empty())
		private set

	var isNotesMode by mutableStateOf(false)
		private set

	var selectedRow by mutableStateOf(0)
		private set

	var selectedCol by mutableStateOf(0)
		private set

	var mistakes by mutableStateOf(0)
		private set

	var elapsedSeconds by mutableStateOf(0L)
		private set

	var hintsLeft by mutableStateOf(3)
		private set

	var score by mutableStateOf(0)
		private set

	private var timerJob: Job? = null

	fun newGame(difficultyKey: String) {
		val difficulty = Difficulty.fromKey(difficultyKey)
		board = SudokuGenerator().generate(difficulty)
		selectedRow = 0
		selectedCol = 0
		isNotesMode = false
		mistakes = 0
		elapsedSeconds = 0
		hintsLeft = 3
		score = 0
		startTimer(difficulty)
		updateScore(difficulty)
	}

	private fun startTimer(difficulty: Difficulty) {
		timerJob?.cancel()
		timerJob = viewModelScope.launch {
			while (true) {
				delay(1000)
				elapsedSeconds += 1
				updateScore(difficulty)
			}
		}
	}

	fun select(row: Int, col: Int) {
		selectedRow = row
		selectedCol = col
	}

	fun toggleNotes() {
		isNotesMode = !isNotesMode
	}

	fun erase() {
		board = board.clearCell(selectedRow, selectedCol)
	}

	fun input(number: Int) {
		val cell = board.cellAt(selectedRow, selectedCol)
		if (cell.isGiven) return
		board = if (isNotesMode) {
			board.toggleNote(selectedRow, selectedCol, number)
		} else {
			if (board.solutionValue(selectedRow, selectedCol) == number) {
				board.setValue(selectedRow, selectedCol, number)
			} else {
				mistakes += 1
				board.setTempValue(selectedRow, selectedCol, number)
			}
		}
		if (board.isCompleted()) timerJob?.cancel()
	}

	fun hint() {
		if (hintsLeft <= 0) return
		board = board.fillOneCorrect()
		hintsLeft -= 1
	}

	private fun updateScore(difficulty: Difficulty) {
		val base = when (difficulty) {
			Difficulty.Beginner -> 3000
			Difficulty.Intermediate -> 6000
			Difficulty.Pro -> 9000
			Difficulty.Expert -> 12000
		}
		val timePenalty = (elapsedSeconds * 5).toInt()
		val mistakePenalty = mistakes * 200
		val hintPenalty = (3 - hintsLeft) * 300
		score = (base - timePenalty - mistakePenalty - hintPenalty).coerceAtLeast(0)
	}
}