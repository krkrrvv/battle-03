package console

import model.*
import engine.*
import ai.*

private val commands = mapOf(
    "f" to Manoeuvre.FORWARD,
    "ff" to Manoeuvre.DOUBLE_FORWARD,
    "q" to Manoeuvre.LEFT,
    "e" to Manoeuvre.RIGHT,
    "u" to Manoeuvre.ABOUT,
    "qf" to Manoeuvre.LEFT_FORWARD,
    "ef" to Manoeuvre.RIGHT_FORWARD,
    "fq" to Manoeuvre.FORWARD_LEFT,
    "fe" to Manoeuvre.FORWARD_RIGHT
)

private fun askAction(player: Player): GameAction? {
    while (true) {
        player.livingShips().forEach { println(it.description()) }
        print("ВАШ ХОД > ID корабля (0 — выход): ")
        val input = readlnOrNull() ?: return null
        if (input.trim() == "0") return null
        val ship = input.trim().toIntOrNull()?.let { player.ship(it) }
        if (ship == null || ship.isSunk) { println("Нет действующего корабля"); continue }
        val available = commands.filterValues { it in ship.manoeuvres() }
        println("fire — атака (${ship.firepower} выстр.); " + available.keys.joinToString(", "))
        print("ВАШ ХОД > Команда (back — отмена): ")
        val command = readlnOrNull()?.trim()?.lowercase() ?: return null
        if (command == "back") continue
        if (command == "fire") {
            val targets = mutableListOf<Cell>()
            while (targets.size < ship.firepower) {
                print("ВАШ ХОД > Цель ${targets.size+1}/${ship.firepower} (строка столбец; back — отмена): ")
                val line = readlnOrNull() ?: return null
                if (line.trim().lowercase() == "back") break
                val parts = line.trim().split(Regex("\\s+"))
                val r = parts.getOrNull(0)?.toIntOrNull()
                val c = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size != 2 || r == null || c == null) { println("Введите два числа"); continue }
                val cell = Cell(r,c)
                if (!cell.isInside() || cell in targets) { println("Цель вне поля или уже выбрана"); continue }
                targets.add(cell)
            }
            if (targets.size == ship.firepower) return GameAction.Attack(ship.id, targets)
            continue
        }
        val move = available[command]
        if (move != null) return GameAction.Navigate(ship.id, move)
        println("Команда недоступна этому кораблю")
    }
}

fun main() {
    printRules()
    val human = Player("Вы")
    val computer = Player("Компьютер")
    val mode = whileMode() ?: return
    if (mode == "4") {
        placeEnemyShips(human)
        while (true) {
            printField(human, false)
            val action = askAction(human) ?: return
            if (action is GameAction.Navigate) println(human.manoeuvre(action.shipId, action.manoeuvre))
            else println("В тренировке доступны только манёвры")
        }
    }
    val ai: GameAI = when(mode) { "1" -> RandomAI(); "3" -> DefensiveAI(); else -> SmartAI() }
    while (true) {
        print("РАССТАНОВКА > 1 — вручную, 2 — автоматически: ")
        when (readlnOrNull()?.trim() ?: return) {
            "1" -> { placePlayerShips(human); break }
            "2" -> { placeEnemyShips(human); break }
            else -> println("Введите 1 или 2.")
        }
    }
    placeEnemyShips(computer)
    val battle = BattleModel(human, computer)
    while (!battle.isFinished) {
        printBothFields(human, computer)
        val isHuman = battle.humanTurn
        if (isHuman) println("\nХОД КОМПЬЮТЕРА > компьютер выбирает действие...")
        val action = if (isHuman) askAction(human) ?: return else ai.choose(computer)
        val result = battle.execute(action)
        when (result) {
            is ActionResult.Attacked -> result.results.forEach { (cell, shot) ->
                println("$cell: ${when (shot) {
                    ShotResult.Hit -> "РАНЕН"
                    is ShotResult.Sunk -> "УБИТ"
                    ShotResult.Miss -> "МИМО"
                    ShotResult.AlreadyShot -> "УЖЕ УНИЧТОЖЕН"
                    ShotResult.OutOfBounds -> "ВНЕ ПОЛЯ"
                }}")
            }
            is ActionResult.Rejected -> println(result.reason)
            ActionResult.Moved -> println(if (isHuman) "Манёвр выполнен" else "Противник маневрирует")
        }
        if (result is ActionResult.Attacked && !battle.isFinished && battle.humanTurn == isHuman)
            println(if (isHuman) "Ваше попадание: ещё один ход!" else "Компьютер попал: ещё один ход!")
        if (isHuman) ai.observe(result)
        else if (result == ActionResult.Moved) ai.opponentMoved()
    }
    println(if (human.hasShips()) "Вы победили!" else "Победил компьютер!")
    println(human.status()); println(computer.status())
}
private fun whileMode(): String? {
    while (true) {
        print("РЕЖИМ > Введите 1, 2, 3 или 4: ")
        val mode = readlnOrNull()?.trim() ?: return null
        if (mode in setOf("1", "2", "3", "4")) return mode
        println("Неизвестный режим. Повторите ввод.")
    }
}


//fun isGameOver(player: Player, enemy: Player): Boolean {
//    return !player.hasShips() || !enemy.hasShips()
//}
//private fun askCell(): Cell? {
//    val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: return null
//    if (parts.size != 2) return null
//    val row = parts[0].toIntOrNull() ?: return null
//    val col = parts[1].toIntOrNull() ?: return null
//    return Cell(row, col)
//}
//
//private fun resultText(result: ShotResult): String = when (result) {
//    ShotResult.Miss -> "Промах"
//    ShotResult.Hit -> "Ранен"
//    is ShotResult.Sunk -> "Убит (${result.cells.size} палуб)"
//    ShotResult.AlreadyShot -> "Сюда уже стреляли"
//    ShotResult.OutOfBounds -> "Клетка вне поля"
//}
//
//private fun reportFromHuman(actual: ShotResult): ShotResult {
//    while (true) {
//        print("Сообщите результат компьютеру: м - мимо, р - ранен, у - убит: ")
//        val answer = readlnOrNull()?.trim()?.lowercase() ?: return actual
//        val expected = when (actual) {
//            ShotResult.Miss -> "м"
//            ShotResult.Hit -> "р"
//            is ShotResult.Sunk -> "у"
//            else -> return actual
//        }
//        if (answer == expected) return actual
//        println("Ответ не совпадает с вашим полем. Проверьте клетки и повторите.")
//    }
//}
//fun main() {
//    val human = Player("Вы")
//    val computer = Player("Компьютер")
//    val ai = EnemyAI()
//    printRules()
//    placePlayerShips(human)
//    placeEnemyShips(computer)
//    val battle = BattleModel(human, computer)
//    while (!battle.isFinished) {
//        printBothFields(human, computer)
//        if (battle.humanTurn) {
//            print("Ваш выстрел (строка столбец): ")
//            val cell = askCell()
//            if (cell == null) { println("Введите два целых числа."); continue }
//            val result = battle.fire(cell)
//            println(resultText(result))
//        } else {
//            val cell = ai.chooseShot() ?: error("Нет доступных клеток для выстрела")
//            println("Компьютер стреляет в ${cell.row} ${cell.col}")
//            val actual = battle.fire(cell)
//            val reported = reportFromHuman(actual)
//            ai.onShotResult(cell, reported)
//            println("Компьютер: ${resultText(reported)}")
//        }
//    }
//    printBothFields(human, computer)
//    println(if (human.hasShips()) "Вы победили!" else "Победил компьютер!")
//    println(human.status())
//    println(computer.status())
//}

