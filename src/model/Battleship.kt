package model

class Battleship(id: Int, position: Cell, direction: Direction):
    Ship(id, ShipType.BATTLESHIP, position, direction) {
    override val firepower = 3
}