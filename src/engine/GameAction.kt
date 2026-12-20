package engine

import model.*

sealed interface GameAction {
    val shipId: Int
    data class Attack(override val shipId: Int, val targets: List<Cell>): GameAction
    data class Navigate(override val shipId: Int, val manoeuvre: Manoeuvre ): GameAction
}

sealed interface ActionResult {
    data class Attacked(val results: List<Pair<Cell, ShotResult>>): ActionResult
    data object Moved: ActionResult
    data class  Rejected(val reason: String): ActionResult
}