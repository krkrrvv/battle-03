package ai

import model.Cell
import model.Direction
import model.FIELD_SIZE
import kotlin.random.Random
import model.*
import model.neighborsIncludingDiagonals

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}
class EnemyAI {
    private val fired = mutableSetOf<Cell>()
    private val forbidden = mutableSetOf<Cell>()
    private val wounded = mutableSetOf<Cell>()
    private val cells = allCells()

    fun chooseShot(): Cell? {
        val candidates = cells.filter { it !in fired && it !in forbidden }
        val available = candidates.toSet()
        if (candidates.isEmpty()) return null
        if (wounded.isNotEmpty()) {
            val hunt = huntCandidates().firstOrNull { it in available }
            if (hunt != null) return hunt
        }
        val checkerboard = candidates.filter { (it.row + it.col) % 2 == 0 }
        return (checkerboard.ifEmpty { candidates }).random(Random)
    }

    private fun huntCandidates(): List<Cell> {
        if (wounded.size == 1) {
            val first = wounded.first()
            return Direction.entries.map { Cell(first.row + it.dr, first.col + it.dc) }
        }
        val sameRow = wounded.all { it.row == wounded.first().row }
        val sameCol = wounded.all { it.col == wounded.first().col }
        return when {
            sameRow -> {
                val row = wounded.first().row
                listOf(Cell(row, wounded.maxOf { it.col } + 1),
                    Cell(row, wounded.minOf { it.col } - 1))
            }
            sameCol -> {
                val col = wounded.first().col
                listOf(Cell(wounded.maxOf { it.row } + 1, col),
                    Cell(wounded.minOf { it.row } - 1, col))
            }
            else -> emptyList()
        }
    }
    fun onShotResult(cell: Cell, result: ShotResult) {
        when (result) {
            ShotResult.Miss -> fired.add(cell)
            ShotResult.Hit -> {
                fired.add(cell)
                wounded.add(cell)
                neighborsIncludingDiagonals(cell)
                    .filter { it.row != cell.row && it.col != cell.col }
                    .forEach { forbidden.add(it) }
            }
            is ShotResult.Sunk -> {
                fired.add(cell)
                result.cells.flatMap(::neighborsIncludingDiagonals)
                    .filter { it.isInside() }
                    .forEach { forbidden.add(it) }
                wounded.removeAll(result.cells.toSet())
            }
            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }

    fun isForbidden(cell: Cell): Boolean = cell in forbidden
    fun reset() { fired.clear(); forbidden.clear(); wounded.clear() }
    private fun allCells(): List<Cell> = (0 until FIELD_SIZE).flatMap { r ->
        (0 until FIELD_SIZE).map { c -> Cell(r, c) }
    }
}
