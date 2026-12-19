package console

import model.Cell
import model.CellState
import model.FIELD_SIZE
import model.FLEET
import model.Player

import model.*

private const val RESET = "\u001B[0m"
private const val BLUE = "\u001B[104;97m"
private const val GREEN = "\u001B[42;97m"
private const val RED = "\u001B[41;97m"
private const val ORANGE = "\u001B[48;5;208;30m"

private fun painted(state: CellState, symbol: Char = state.symbol): String {
    val style = when (state) {
        CellState.SHIP -> GREEN
        CellState.MISS -> BLUE
        CellState.HIT -> RED
        CellState.SUNK -> ORANGE
        else -> ""
    }
    return if (style.isEmpty()) " ${symbol} " else "$style ${symbol} $RESET"
}

private fun header(): String = "   " + (0 until FIELD_SIZE).joinToString("") { " $it " }

private fun fieldRow(player: Player, row: Int, hideShips: Boolean): String =
    "$row  " + (0 until FIELD_SIZE).joinToString("") { col ->
        val state = player.stateAt(Cell(row, col))
        val visible = if (hideShips && state == CellState.SHIP) CellState.EMPTY else state
        val bow = if (!hideShips && state == CellState.SHIP) player.bowDirection(Cell(row, col)) else null
        val symbol = when (bow) {
            Direction.UP -> '↑'
            Direction.DOWN -> '↓'
            Direction.LEFT -> '←'
            Direction.RIGHT -> '→'
            null -> visible.symbol
        }
        painted(visible, symbol)
    }

fun printField(player: Player, hideShips: Boolean) {
    println(header())
    for (row in 0 until FIELD_SIZE) println(fieldRow(player, row, hideShips))
}

fun printBothFields(player: Player, enemy: Player) {
    val gap = "    "
    println("=== ВАШЕ ПОЛЕ ===".padEnd(header().length) + gap + "=== ПОЛЕ КОМПЬЮТЕРА ===")
    println(header() + gap + header())
    for (row in 0 until FIELD_SIZE) {
        println(fieldRow(player, row, false) + gap + fieldRow(enemy, row, true))
    }
}

fun printRules() {
    println("=== ПРАВИЛА МОРСКОГО БОЯ ===")
    println("Поле ${FIELD_SIZE}×$FIELD_SIZE. Координаты: строка, столбец (0–9).")
    println("Флот: ${FLEET.joinToString()}. Корабли не касаются даже углами.")
    println("Расстановка: координаты носа и направление w/a/s/d для каждого корабля.")
    println("w — вверх, a — влево, s — вниз, d — вправо. Корпус расположен позади носа.")
    println("Пример: 4 2 a — нос (4, 2), корпус вправо от носа.")
    println("Вы стреляете первым. Введите строку и столбец, например 3 5.")
    println("Промах передаёт ход; попадание или уничтожение дают повторный выстрел.")
    println("Ошибочный или повторный выстрел не расходует ход.")
    println("После выстрела компьютера сообщите: м — мимо, р — ранен, у — убит.")
    println("Побеждает тот, кто уничтожит весь флот противника.")
    println("Корабли пока неподвижны. Поле противника скрыто.")
    println("=== ОБОЗНАЧЕНИЯ ===")
    println("${painted(CellState.EMPTY)} — пустая клетка")
    println("${painted(CellState.SHIP)} — целая палуба (зелёный)")
    println("${painted(CellState.SHIP, '↑')} ${painted(CellState.SHIP, '←')} ${painted(CellState.SHIP, '↓')} ${painted(CellState.SHIP, '→')} - нос корабля")
    println("${painted(CellState.MISS)} — промах (голубой)")
    println("${painted(CellState.HIT)} — попадание (красный)")
    println("${painted(CellState.SUNK)} — уничтожен (оранжевый)")
    println("Терминал должен поддерживать ANSI-цвета.")
    println()
}