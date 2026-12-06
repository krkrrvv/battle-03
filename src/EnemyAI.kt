import kotlin.random.Random
enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}
class EnemyAI {
    private val fired = mutableSetOf<Cell>()
    private val forbidden = mutableSetOf<Cell>()
    private val wounded = mutableListOf<Cell>()

    fun chooseShot(): Cell? {
        val candidates = allCells().filter { it !in fired && it !in forbidden }
        if (candidates.isEmpty()) return null
        if (wounded.isNotEmpty()) {
            val hunt = huntCandidates().filter { it in candidates }
            if (hunt.isNotEmpty()) return hunt.first()
        }
        // Шахматный поиск: корабли длиной >= 2 не пересекаем об чём-то.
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
    fun printDiagnostics() {
        val all = allCells()
        val available = all.count { it !in fired && it !in forbidden }
        val forbiddenCount = forbidden.size
        val firedCount = fired.size
        println("--- ДИАГНОСТИКА ИИ ---")
        println("Всего клеток: ${all.size}")
        println("Доступных для выстрела: $available")
        println("Уже обстреляно (fired): $firedCount")
        println("Запрещено (forbidden): $forbiddenCount")
        println("----------------------")
    }
}
