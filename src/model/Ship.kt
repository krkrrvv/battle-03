package model

class Ship(val id: Int, val type: ShipType,
           val position: Cell, val direction: Direction) {
    private val damaged = mutableSetOf<Int>()

    init {
        require(id > 0) { "ID должен быть положительным" }
    }

    val size: Int get() = type.size
    val health: Int get() = size - damaged.size
    val isSunk: Boolean get() = health == 0

    fun occupiedCells(): List<Cell> = (0 until size).map { index ->
        Cell(position.row - index * direction.dr,
            position.col - index * direction.dc)
    }

    fun isDamaged(cell: Cell): Boolean = occupiedCells().indexOf(cell) in damaged

    fun receiveHit(cell: Cell): ShotResult {
        val index = occupiedCells().indexOf(cell)
        require(index >= 0) { "Клетка не принадлежит кораблю" }
        if (!damaged.add(index)) return ShotResult.AlreadyShot
        return if (isSunk) ShotResult.Sunk(occupiedCells()) else ShotResult.Hit
    }
}