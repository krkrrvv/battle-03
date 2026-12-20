package model

class PatrolBoat(id: Int, position: Cell, direction: Direction):
    Ship(id, ShipType.PATROL, position, direction) {
    override val firepower = 1
    override fun manoeuvres() = super.manoeuvres() + setOf(
        Manoeuvre.DOUBLE_FORWARD, Manoeuvre.ABOUT,
        Manoeuvre.LEFT_FORWARD, Manoeuvre.RIGHT_FORWARD,
        Manoeuvre.FORWARD_LEFT, Manoeuvre.FORWARD_RIGHT)
}