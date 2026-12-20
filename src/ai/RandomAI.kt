package ai

import engine.*
import model.*

class RandomAI: GameAI {
    override fun choose(own: Player): GameAction {
        val ship = own.livingShips().random()
        return GameAction.Attack(ship.id, allCells().shuffled().take(ship.firepower))
    }
}