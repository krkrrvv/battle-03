package model

class Destroyer(id: Int, position: Cell, direction: Direction):
    Ship(id, ShipType.DESTROYER, position, direction) {
    override val firepower = 1
}