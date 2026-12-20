package model

class Player(val name: String) {
    private val fleet = Fleet()
    private val misses = mutableSetOf<Cell>()
    var shots = 0
        private set
    var hits = 0
        private set

    fun accuracy(): Double = if (shots == 0) 0.0 else hits * 100.0 / shots
    fun status(): String = "$name: выстрелов $shots, попаданий $hits, точность ${"%.1f".format(accuracy())}%"

    fun stateAt(cell: Cell): CellState {
        require(cell.isInside())
        val ship = fleet.findAt(cell)
        return when {
            ship == null -> if (cell in misses) CellState.MISS else CellState.EMPTY
            ship.isSunk -> CellState.SUNK
            ship.isDamaged(cell) -> CellState.HIT
            else -> CellState.SHIP
        }
    }

    fun bowDirection(cell: Cell): Direction? = fleet.bowDirection(cell)

    fun canShootAt(cell: Cell): Boolean = cell.isInside() && stateAt(cell) != CellState.SUNK

    fun reset() {
        fleet.reset()
        misses.clear()
        shots = 0
        hits = 0
    }

    fun placeShip(start: Cell, size: Int, direction: Direction): Boolean {
        val type = ShipType.fromSize(size) ?: return false
        return fleet.place(type, start, direction)
    }

    fun livingShips(): List<Ship> = fleet.living()
    fun ship(id: Int): Ship? = fleet.find(id)
    fun manoeuvre(id: Int, action: Manoeuvre, commit: Boolean = true): Boolean = fleet.manoeuvre(id, action, commit)
    fun clearMisses() = misses.clear()

    fun hasShips(): Boolean = fleet.hasShips()

    fun receiveShot(cell: Cell): ShotResult {
        if (!cell.isInside()) return ShotResult.OutOfBounds
        if (!canShootAt(cell)) return ShotResult.AlreadyShot
        val ship = fleet.findAt(cell)
        if (ship != null) return ship.receiveHit(cell)
        misses.add(cell)
        return ShotResult.Miss
    }

    fun recordShot(result: ShotResult) {
        when (result) {
            ShotResult.Miss -> shots++
            ShotResult.Hit, is ShotResult.Sunk -> { shots++; hits++ }
            ShotResult.AlreadyShot -> shots++
            else -> Unit
        }
    }
}

fun neighborsIncludingDiagonals(cell: Cell): List<Cell> = buildList {
    for (dr in -1..1) for (dc in -1..1) {
        if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
    }
}

//class Player (val name: String, val size: Int = 10) {
//    private val _field: Array<Array<CellState>> = Array(size) { Array(size) { CellState.EMPTY } }
//
//    fun field(): Array<Array<CellState>> = _field
//
//    private val board = Array(FIELD_SIZE) { Array(FIELD_SIZE) { CellState.EMPTY } }
//    private val ships = mutableListOf<List<Cell>>()
//
//    private var shotCount: Int = 0
//    private var hitCount: Int = 0
//    private var _shipsLeft: Int = 20
//
//    val shots: Int
//        get() = shotCount
//    val hits: Int
//        get() = hitCount
//    val shipsLeft: Int
//        get() = _shipsLeft
//
//    fun stateAt(cell: Cell): CellState = board[cell.row][cell.col]
//
//    fun placeShip(start: Cell, size: Int, horizontal: Boolean): ShipPlacementResult {
//        if (size !in 1..4) return ShipPlacementResult.InvalidSize
//        val cells = shipCells(start, size, horizontal)
//        if (cells.any { !it.isInside() }) {
//            return ShipPlacementResult.OutOfBounds
//        }
//        val touching = cells.any { cell ->
//            neighborsIncludingDiagonals(cell).any { neighbor ->
//                neighbor.isInside() && stateAt(neighbor) == CellState.SHIP
//            }
//        }
//        if (touching) return ShipPlacementResult.TouchingShip
//        cells.forEach { board[it.row][it.col] = CellState.SHIP }
//        ships.add(cells)
//        return ShipPlacementResult.Success
//    }
//    private fun shipCells(start: Cell, size: Int, horizontal: Boolean): List<Cell> =
//        (0 until size).map { i ->
//            if (horizontal) start.copy(col = start.col + i)
//            else start.copy(row = start.row + i)
//        }
//    fun canShootAt(cell: Cell): Boolean = cell.isInside() &&
//            stateAt(cell) !in setOf(CellState.HIT, CellState.MISS, CellState.SUNK)
//    fun shoot(cell: Cell): ShotResult {
//        if (!cell.isInside()) return ShotResult.OutOfBounds
//        if (!canShootAt(cell)) return ShotResult.AlreadyShot
//        shotCount++
//        if (stateAt(cell) != CellState.SHIP) {
//            board[cell.row][cell.col] = CellState.MISS
//            return ShotResult.Miss
//        }
//        hitCount++
//        board[cell.row][cell.col] = CellState.HIT
//        val ship = ships.first { cell in it }
//        if (ship.all { stateAt(it) == CellState.HIT }) {
//            ship.forEach { board[it.row][it.col] = CellState.SUNK }
//            return ShotResult.Sunk(ship.toList())
//        }
//        return ShotResult.Hit
//    }
//    fun accuracy(): Double {
//        if (shots == 0) return 0.0
//        return hits * 100.0 / shots
//    }
//    fun status(): String {
//        return "Игрок $name: палуб осталось $_shipsLeft, выстрелов $shots, попаданий $hits, точность ${String.format("%.1f", accuracy())}%"
//    }
//    fun reset() {
//        ships.clear()
//        shotCount = 0
//        hitCount = 0
//        for (row in board) row.fill(CellState.EMPTY)
//    }
//    fun canPlaceShip(start: Cell, size: Int, horizontal: Boolean): Boolean {
//        if (size !in 1..4) return false
//        val cells = shipCells(start, size, horizontal)
//        return cells.all { it.isInside() && stateAt(it) == CellState.EMPTY &&
//                neighborsIncludingDiagonals(it).none { neighbor ->
//                    neighbor.isInside() && stateAt(neighbor) == CellState.SHIP
//                }
//        }
//    }
//    fun hasShips(): Boolean = board.any { row -> row.any {it == CellState.SHIP} }
//}
//fun neighborsIncludingDiagonals(cell: Cell): List<Cell> = buildList {
//    for (dr in -1..1) for (dc in -1..1) {
//        if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
//    }
//}
