import kotlin.random.Random

fun isGameOver(player: Player, enemy: Player): Boolean {
    return !player.hasShips() || !enemy.hasShips()
}
fun main() {
    val player = Player("Вы")
    val enemy = Player("Компьютер")

    println("Выберите сложность (1 - EASY, 2 - MEDIUM, 3 - HARD):")
    val diffInp = readln().trim()
    val difficulty = when (diffInp) {
        "1" -> Difficulty.EASY
        "2" -> Difficulty.MEDIUM
        else -> Difficulty.HARD
    }
    val ai = EnemyAI(player, difficulty)
    printRules()
    println("===  Расстановка ваших кораблей  ===")
    placePlayerShips(player)
    println()
    println("===  Компьютер расставляет корабли  ===")
    placeEnemyShips(enemy)
    println()
    println("===  Игра началась  ===")
    var playerTurn = true
    var turnCount = 0
    while (!isGameOver(player, enemy)) {
        turnCount++
        printBothFields(player, enemy)
        println()
        if (playerTurn) {
            println("Ваш ход. Введите координаты выстрела (row col):")
            val input = readln().trim().split(" ")
            if (input.size != 2) {
                println("Ошибка: нужно два числа через пробел.")
                continue
            }
            val r = input[0].toIntOrNull()
            val c = input[1].toIntOrNull()
            if (r == null || c == null) {
                println("Ошибка: координаты должны быть числами.")
                continue
            }
            val hit = enemy.shoot(r, c)
            if (hit) {
                println("Попадание!")
            } else {
                println("Промах.")
                playerTurn = false
            }
        } else {
            println("Ход компьютера...")
            val (r, c) = ai.chooseShot()
            val hit = player.shoot(r, c)
            ai.onShotResult(r, c, hit)
            if (hit) {
                println("Компьютер попал в ($r, $c)!")
            } else {
                println("Компьютер промахнулся в ($r, $c).")
                playerTurn = true
            }
        }
        println()
    }
    if (enemy.hasShips()) {
        println("Победил компьютер!")
    } else {
        println("Вы победили!")
    }
    println("Компьютер потопил ${ai.countSunkShips()} кораблей.")
    println("Игра длилась $turnCount ходов.")
    ai.reset()
}

