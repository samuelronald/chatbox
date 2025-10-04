package com.example.sudoku.engine

import kotlin.random.Random

enum class Difficulty(val key: String, val givensTarget: Int) {
	Beginner("debutant", 45),
	Intermediate("moyen", 36),
	Pro("pro", 30),
	Expert("expert", 24);

	companion object {
		fun fromKey(key: String): Difficulty = when (key.lowercase()) {
			"debutant", "beginner" -> Beginner
			"moyen", "intermediate" -> Intermediate
			"pro" -> Pro
			"expert" -> Expert
			else -> Intermediate
		}
	}
}

data class Cell(
	val rowIndex: Int,
	val columnIndex: Int,
	val value: Int? = null,
	val isGiven: Boolean = false,
	val notes: Set<Int> = emptySet(),
	val tempValue: Int? = null,
)

class SudokuBoard(
	private val current: Array<IntArray>,
	private val solution: Array<IntArray>,
	private val givensMask: Array<BooleanArray>,
	private val notesMap: Array<Array<MutableSet<Int>>>,
	private val tempValues: Array<IntArray?>
) {
	companion object {
		fun empty(): SudokuBoard {
			val zeros = Array(9) { IntArray(9) }
			val bools = Array(9) { BooleanArray(9) }
			val notes = Array(9) { Array(9) { mutableSetOf<Int>() } }
			val temps = Array(9) { IntArray(9) }
			return SudokuBoard(zeros, zeros, bools, notes, Array(9) { null })
		}
	}

	fun cellAt(row: Int, col: Int): Cell {
		val value = current[row][col].takeIf { it != 0 }
		val given = givensMask[row][col]
		val temp = tempValues[row]?.get(col)?.takeIf { it != 0 }
		return Cell(row, col, value, given, notesMap[row][col], temp)
	}

	fun solutionValue(row: Int, col: Int): Int = solution[row][col]

	fun setValue(row: Int, col: Int, value: Int): SudokuBoard {
		if (givensMask[row][col]) return this
		val newCurrent = cloneCurrent()
		newCurrent[row][col] = value
		val newNotes = cloneNotes()
		newNotes[row][col].clear()
		val newTemps = cloneTemps()
		newTemps[row]?.set(col, 0)
		return SudokuBoard(newCurrent, solution, givensMask, newNotes, newTemps)
	}

	fun setTempValue(row: Int, col: Int, value: Int?): SudokuBoard {
		if (givensMask[row][col]) return this
		val newTemps = cloneTemps()
		if (newTemps[row] == null) newTemps[row] = IntArray(9)
		newTemps[row]!!.set(col, value ?: 0)
		return SudokuBoard(current, solution, givensMask, notesMap, newTemps)
	}

	fun clearCell(row: Int, col: Int): SudokuBoard {
		if (givensMask[row][col]) return this
		val newCurrent = cloneCurrent()
		newCurrent[row][col] = 0
		val newNotes = cloneNotes()
		newNotes[row][col].clear()
		val newTemps = cloneTemps()
		newTemps[row]?.set(col, 0)
		return SudokuBoard(newCurrent, solution, givensMask, newNotes, newTemps)
	}

	fun toggleNote(row: Int, col: Int, number: Int): SudokuBoard {
		if (givensMask[row][col]) return this
		val newNotes = cloneNotes()
		val set = newNotes[row][col]
		if (set.contains(number)) set.remove(number) else set.add(number)
		return SudokuBoard(current, solution, givensMask, newNotes, tempValues)
	}

	fun fillOneCorrect(): SudokuBoard {
		for (r in 0 until 9) for (c in 0 until 9) {
			if (!givensMask[r][c] && current[r][c] == 0) {
				return setValue(r, c, solution[r][c])
			}
		}
		return this
	}

	fun isCompleted(): Boolean {
		for (r in 0 until 9) for (c in 0 until 9) if (current[r][c] == 0) return false
		return true
	}

	private fun cloneCurrent(): Array<IntArray> = Array(9) { r -> current[r].clone() }
	private fun cloneNotes(): Array<Array<MutableSet<Int>>> = Array(9) { r -> Array(9) { c -> notesMap[r][c].toMutableSet() } }
	private fun cloneTemps(): Array<IntArray?> = Array(9) { r -> tempValues[r]?.clone() }
}

class SudokuGenerator {
	fun generate(difficulty: Difficulty): SudokuBoard {
		val solved = Array(9) { IntArray(9) }
		fillSolvedBoard(solved)
		val puzzle = Array(9) { r -> solved[r].clone() }
		val givens = Array(9) { BooleanArray(9) { true } }

		val cells = mutableListOf<Pair<Int, Int>>()
		for (r in 0 until 9) for (c in 0 until 9) cells.add(r to c)
		cells.shuffle()

		var removals = 81 - difficulty.givensTarget
		val solver = SudokuSolver()
		for ((r, c) in cells) {
			if (removals <= 0) break
			val backup = puzzle[r][c]
			puzzle[r][c] = 0
			givens[r][c] = false
			if (!solver.hasUniqueSolution(puzzle)) {
				puzzle[r][c] = backup
				givens[r][c] = true
			} else {
				removals--
			}
		}

		val notes = Array(9) { Array(9) { mutableSetOf<Int>() } }
		return SudokuBoard(puzzle, solved, givens, notes, Array(9) { null })
	}

	private fun fillSolvedBoard(board: Array<IntArray>): Boolean {
		val numbers = (1..9).toMutableList()
		for (r in 0 until 9) for (c in 0 until 9) if (board[r][c] == 0) {
			numbers.shuffle(Random.Default)
			for (n in numbers) {
				if (isSafe(board, r, c, n)) {
					board[r][c] = n
					if (fillSolvedBoard(board)) return true
					board[r][c] = 0
				}
			}
			return false
		}
		return true
	}

	private fun isSafe(board: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
		for (i in 0 until 9) if (board[row][i] == num || board[i][col] == num) return false
		val br = row / 3 * 3
		val bc = col / 3 * 3
		for (r in br until br + 3) for (c in bc until bc + 3) if (board[r][c] == num) return false
		return true
	}
}

class SudokuSolver {
	fun hasUniqueSolution(puzzle: Array<IntArray>): Boolean {
		var count = 0
		val board = Array(9) { r -> puzzle[r].clone() }
		fun backtrack(): Boolean {
			var emptyR = -1
			var emptyC = -1
			outer@ for (r in 0 until 9) for (c in 0 until 9) {
				if (board[r][c] == 0) { emptyR = r; emptyC = c; break@outer }
			}
			if (emptyR == -1) {
				count++
				return count > 1
			}
			for (n in 1..9) {
				if (isSafe(board, emptyR, emptyC, n)) {
					board[emptyR][emptyC] = n
					if (backtrack()) return true
					board[emptyR][emptyC] = 0
				}
			}
			return false
		}
		backtrack()
		return count == 1
	}

	private fun isSafe(board: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
		for (i in 0 until 9) if (board[row][i] == num || board[i][col] == num) return false
		val br = row / 3 * 3
		val bc = col / 3 * 3
		for (r in br until br + 3) for (c in bc until bc + 3) if (board[r][c] == num) return false
		return true
	}
}