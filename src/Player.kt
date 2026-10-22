class Player (val name: String, val size: Int = 10) {
    private val _field: Array<Array<CellState>> = Array(size) { Array(size) { CellState.EMPTY } }

    fun field(): Array<Array<CellState>> = _field

    private var _shots: Int = 0
    private var _hits: Int = 0
    private var _shipsLeft: Int = 20

    val shots: Int
        get() = _shots
    val hits: Int
        get() = _hits
    val shipsLeft: Int
        get() = _shipsLeft

    fun printField(showShips: Boolean = true, debug: Boolean = false) {
        println("=== Поле игрока $name ===")
        val size = _field.size
        if(debug) {
            val border = "   " + "+" + "----+".repeat(size)
            println(border)
            for (r in 0 until size) {
                print("$r  |")
                for (c in 0 until size) {
                    val a = _field[r][c]
                    val show = when {
                        !showShips && a == CellState.SHIP -> CellState.EMPTY
                        else -> a
                    }
                    print(" ${show.toChar()}  |")
                }
                println()
                println(border)
            }
        }
        else {
            print("   ")
            for (c in _field.indices) print("$c ")
            println()
            for (r in _field.indices) {
                print("$r  ")
                for (c in _field[r].indices) {
                    val a = _field[r][c]
                    val show = when {
                        !showShips && a == CellState.SHIP -> CellState.EMPTY
                        else -> a
                    }
                    print("${show.toChar()} ")
                }
                println()
            }
        }
    }

    fun placeShip(row: Int, col: Int) {
        if (row in 0 until _field.size && col in 0 until _field.size) {
            _field[row][col] = CellState.SHIP
        }
    }
    fun markShot(row: Int, col: Int, hit: Boolean) {
        if (row in 0 until _field.size && col in 0 until _field.size) {
            _field[row][col] = if (hit) CellState.HIT else CellState.MISS
        }
    }

    fun printStats() {
        println(status())
    }
    fun isAlive(): Boolean {
        return shipsLeft > 0
    }
    fun accuracy(): Double {
        if (_shots == 0) return 0.0
        return _hits * 100.0 / _shots
    }
    fun status(): String {
        return "Игрок $name: палуб осталось $_shipsLeft, выстрелов $_shots, попаданий $_hits, точность ${String.format("%.1f", accuracy())}%"
    }
    fun takeDamage(): Boolean {
        _shipsLeft--
        return isAlive()
    }
    fun registerShot(hit: Boolean) {
        _shots++
        if (hit) _hits++
    }
    fun reset() {
        _shots = 0
        _hits = 0
        _shipsLeft = 20
        for (r in _field.indices) {
            for (c in _field[r].indices) {
                _field[r][c] = CellState.EMPTY
            }
        }
    }
}
