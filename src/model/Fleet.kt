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
        val ship = when (type) {
            ShipType.PATROL -> PatrolBoat(nextId, start, direction)
            ShipType.CRUISER -> Cruiser(nextId, start, direction)
            ShipType.DESTROYER -> Destroyer(nextId, start, direction)
            ShipType.BATTLESHIP -> Battleship(nextId, start, direction)
        }
        return true
    }

    fun living(): List<Ship> = ships.values.filter { !it.isSunk }
    fun find(id: Int): Ship? = ships[id]

    fun manoeuvre(id: Int, action: Manoeuvre, commit: Boolean = true): Boolean  {
        val ship = find(id) ?: return false
        if (ship.isSunk || action !in ship.manoeuvres()) return false
        var pose = Pose(ship.position, ship.direction)
        val steps = when (action) {
            Manoeuvre.DOUBLE_FORWARD -> listOf(Manoeuvre.FORWARD, Manoeuvre.FORWARD)
            Manoeuvre.LEFT_FORWARD -> listOf(Manoeuvre.FORWARD, Manoeuvre.FORWARD)
            Manoeuvre.RIGHT_FORWARD -> listOf(Manoeuvre.RIGHT, Manoeuvre.FORWARD)
            Manoeuvre.FORWARD_LEFT -> listOf(Manoeuvre.FORWARD, Manoeuvre.LEFT)
            Manoeuvre.FORWARD_RIGHT -> listOf(Manoeuvre.FORWARD, Manoeuvre.RIGHT)
            else -> listOf(action)
        }
        val obstacles = ships.values.filter { it.id != id }.flatMap { it.occupiedCells() }.toSet()
        for (step in steps) {
            pose = when (step) {
                Manoeuvre.FORWARD -> pose.copy(position = Cell(pose.position.row + pose.direction.dr, pose.position.col + pose.direction.dc))
                Manoeuvre.LEFT -> pose.copy(direction = pose.direction.left())
                Manoeuvre.RIGHT -> pose.copy(direction = pose.direction.right())
                Manoeuvre.ABOUT -> pose.copy(direction = pose.direction.left().left())
                else -> error("Ожидался элементарный маневр")
            }
            if (!ship.occupiedCells(pose).all { cell -> cell.isInside() && cell !in obstacles && neighborsIncludingDiagonals(cell).none {it in obstacles} })
                return false
        }
        if (commit) ship.relocate(pose)
        return true
    }

    fun reset() {
        ships.clear()
        nextId = 1
    }
}