package ai

import engine.*
import model.*

interface GameAI {
    fun choose(own: Player): GameAction
    fun observe(result: ActionResult) {}
    fun opponentMoved() {}
}

fun allCells(): List<Cell> = (0 until FIELD_SIZE).flatMap {
        r -> (0 until FIELD_SIZE).map { c -> Cell(r,c) }
}