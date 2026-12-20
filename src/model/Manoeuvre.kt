package model

enum class Manoeuvre { FORWARD, DOUBLE_FORWARD, LEFT, RIGHT, ABOUT, LEFT_FORWARD, RIGHT_FORWARD, FORWARD_LEFT, FORWARD_RIGHT }

data class Pose (val position: Cell, val direction: Direction)

interface Movable {
    fun manoeuvres(): Set<Manoeuvre>
}