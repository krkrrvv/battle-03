package ai

import engine.*
import model.*

open class SmartAI : GameAI {
    private val known = mutableListOf<Cell>()
    private val wounded = mutableListOf<Cell>()
    private val wrecks = mutableListOf<Cell>()
    override fun choose(own: Player): GameAction {
        val ship = own.livingShips().maxBy { it.firepower }
        val candidates = allCells().filter { it !in wrecks }
        val fresh = candidates.filter { it !in known }
        val near = wounded.flatMap { c -> Direction.entries.map { Cell(c.row + it.dr, c.col + it.dc) } }
            .filter { it in fresh }.distinct().shuffled()
        val targets = (near + fresh.shuffled() + candidates.shuffled() + allCells().shuffled()).distinct()
        return GameAction.Attack(ship.id, targets.take(ship.firepower))
    }
    override fun observe(result: ActionResult) {
        if (result is ActionResult.Attacked) for ((cell, shot) in result.results) {
            known.add(cell)
            when (shot) {
                ShotResult.Hit -> wounded.add(cell)
                is ShotResult.Sunk -> { wrecks.addAll(shot.cells); wounded.removeAll(shot.cells.toSet()) }
                else -> Unit
            }
        }
    }
    override fun opponentMoved() { known.clear(); wounded.clear() }
}