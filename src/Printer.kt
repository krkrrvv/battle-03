private const val RESET = "\u001B[0m"
private const val BLUE = "\u001B[44;97m"
private const val RED = "\u001B[41;97m"
private const val ORANGE = "\u001B[48;5;208;30m"

private fun painted(state: CellState): String {
    val style = when (state) {
        CellState.MISS -> BLUE
        CellState.HIT -> RED
        CellState.SUNK -> ORANGE
        else -> ""
    }
    return if (style.isEmpty()) " ${state.symbol} " else "$style ${state.symbol} $RESET"
}
fun printField(player: Player, hideShips: Boolean) {
    println("   " + (0 until FIELD_SIZE).joinToString(" ") { "$it " })
    for (r in 0 until FIELD_SIZE) {
        print("$r  ")
        for (c in 0 until FIELD_SIZE) {
            val state = player.stateAt(Cell(r, c))
            print(painted(if (hideShips && state == CellState.SHIP) CellState.EMPTY else state))
        }
        println()
    }
}
fun printBothFields(player: Player, enemy: Player) {
    println("=== ВАШЕ ПОЛЕ ===")
    printField(player, false)
    println("=== ПОЛЕ КОМПЬЮТЕРА ===")
    printField(enemy, true)
}

fun printRules() {
    println("МОРСКОЙ БОЙ — поле ${FIELD_SIZE}x${FIELD_SIZE}")
    println("Корабли: ${FLEET.joinToString()}. Не касаются даже углами.")
    println("Расстановка: 4 2 h или 4 2 v; для однопалубного: 4 2.")
    println("Выстрел: строка столбец, например 3 5.")
    println("Цвета: голубой — промах, красный — ранен, оранжевый — убит.")
    println("Терминал должен поддерживать ANSI-цвета.")
}