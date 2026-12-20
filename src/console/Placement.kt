package console

import model.Cell
import model.FIELD_SIZE
import model.FLEET

import model.*

fun placePlayerShips(player: Player) {
    for ((index, size) in FLEET.withIndex()) {
        while (true) {
            println("\nКорабль ${index + 1}/${FLEET.size}: $size палуб(ы)")
            printField(player, false)
            println("Введите строку, столбец и направление носа: w — вверх, a — влево, s — вниз, d — вправо.")
            println("Пример: 4 2 a. Для однопалубного направление тоже обязательно.")
            print("РАССТАНОВКА > ")
            val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: return
            if (parts.size != 3) {
                println("Нужно три элемента. Попробуйте снова.")
                continue
            }
            val row = parts[0].toIntOrNull()
            val col = parts[1].toIntOrNull()
            val direction = when (parts[2].lowercase()) {
                "w" -> Direction.UP
                "a" -> Direction.LEFT
                "s" -> Direction.DOWN
                "d" -> Direction.RIGHT
                else -> null
            }
            if (row == null || col == null || direction == null) {
                println("Некорректные координаты или направление.")
                continue
            }
            if (player.placeShip(Cell(row, col), size, direction)) break
            println("Нельзя разместить: выход за поле или касание другого корабля.")
        }
    }
    println("Ваш флот готов!")
    printField(player, false)
}
fun placeEnemyShips(enemy: Player) {
    repeat(1000) {
        enemy.reset()
        val successful = FLEET.shuffled().all { size ->
            val choices = (0 until FIELD_SIZE).flatMap { r ->
                (0 until FIELD_SIZE).flatMap { c ->
                    Direction.entries.map { direction -> Cell(r, c) to direction }
                }
            }.shuffled()
            choices.any { (start, direction) -> enemy.placeShip(start, size, direction) }
        }
        if (successful) {
            println("${enemy.name}: флот расставлен автоматически.")
            return
        }
    }
    error("Не удалось расставить флот компьютера")
}