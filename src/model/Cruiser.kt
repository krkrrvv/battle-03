package model

class Cruiser(id: Int, position: Cell, direction: Direction):
    Ship(id, ShipType.CRUISER, position, direction) {
    override val firepower = 2
}