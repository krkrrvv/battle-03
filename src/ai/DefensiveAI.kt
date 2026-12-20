package ai

import engine.*
import model.*

class DefensiveAI : SmartAI() {
    override fun choose(own: Player): GameAction {
        val damaged = own.livingShips().filter { it.health < it.size }.shuffled()
        if (kotlin.random.Random.nextInt(3) == 0) for (ship in damaged) {
            val move = ship.manoeuvres().shuffled().firstOrNull { own.manoeuvre(ship.id, it, false) }
            if (move != null) return GameAction.Navigate(ship.id, move)
        }
        return super.choose(own)
    }
}