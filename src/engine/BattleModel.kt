package engine

import model.*

class BattleModel(private val human: Player, private val computer: Player) {
    var humanTurn = true
        private set
    val isFinished: Boolean get() = !human.hasShips() || !computer.hasShips()

    fun fire(cell: Cell): ShotResult {
        check(!isFinished) { "Партия завершена" }
        val attacker = if (humanTurn) human else computer
        val target = if (humanTurn) computer else human
        val result = target.receiveShot(cell)
        attacker.recordShot(result)
        if (result == ShotResult.Miss) humanTurn = !humanTurn
        return result
    }
}