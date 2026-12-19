package model

class Fleet {
    private val ships = mutableMapOf<Int, Ship>()
    private var nextId = 1

    fun findAt(cell: Cell): Ship? = ships.values.firstOrNull { cell in it.occupiedCells() }
    fun bowDirection(cell: Cell): Direction? = findAt(cell)?.let { ship ->
        if (ship.position == cell && !ship.isSunk) ship.direction else null
    }

    fun hasShips(): Boolean = ships.values.any { !it.isSunk }

    fun canPlace(ship: Ship): Boolean = ship.occupiedCells().all { cell ->
        cell.isInside() && findAt(cell) == null &&
                neighborsIncludingDiagonals(cell).none { findAt(it) != null }
    }

    fun place(type: ShipType, start: Cell, direction: Direction): Boolean {
        val ship = Ship(nextId, type, start, direction)
        if (!canPlace(ship)) return false
        ships[nextId] = ship
        nextId++
        return true
    }

    fun reset() {
        ships.clear()
        nextId = 1
    }
}