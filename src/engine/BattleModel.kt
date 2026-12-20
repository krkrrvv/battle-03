package engine

import model.*

class BattleModel(private val human: Player, private val computer: Player) {
    var humanTurn = true
        private set
    val isFinished: Boolean get() = !human.hasShips() || !computer.hasShips()

    fun execute(action: GameAction): ActionResult {
        if (isFinished) return ActionResult.Rejected("Партия завершена")
        val actor = if (humanTurn) human else computer
        val target = if (humanTurn) computer else human
        val ship = actor.ship(action.shipId)
        if (ship == null || ship.isSunk) return ActionResult.Rejected("Нет действующего корабля")
        val result = when (action) {
            is GameAction.Navigate -> {
                if (!actor.manoeuvre(ship.id, action.manoeuvre)) return ActionResult.Rejected("Маневр невозможен")
                actor.clearMisses()
                ActionResult.Moved
            }
            is GameAction.Attack -> {
                if (action.targets.size != ship.firepower || action.targets.distinct().size != ship.firepower ||
                    action.targets.any { !it.isInside() }) return ActionResult.Rejected("Неверные цели")
                val results = mutableListOf<Pair<Cell, ShotResult>>()
                for (cell in action.targets) {
                    if (!target.hasShips()) break
                    val shot = target.receiveShot(cell)
                    actor.recordShot(shot)
                    results.add(cell to shot)
                }
                ActionResult.Attacked(results)
            }
        }
        val successfulAttack = result is ActionResult.Attacked &&
                result.results.any { (_, shot) -> shot == ShotResult.Hit || shot is ShotResult.Sunk }
        if (!successfulAttack) humanTurn = !humanTurn
        return result
    }
}