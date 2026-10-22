fun main() {
//    val playerField = createEmptyField()
//    val enemyField = createEmptyField(8)
//
//    playerField[3][2] = '#'
//
//    printField(playerField, "Ваше поле")
//    printField(enemyField, "Поле противника", showShips = false)
//    val player = Player()
//    player.name = "Вы"
//
//    player.registerShot(true)    // попал
//    player.registerShot(false)   // промах
//    player.registerShot(true)    // попал
//
//    println(player.status())
//
//    player.takeDamage()
//    player.takeDamage()
//    println(player.shipsLeft)    // 18
//    println(player.isAlive())    // true
//
//    player.reset()
//    println(player.status())

    val player = Player("Вы", 8)
    val enemy = Player("Компьютер", 8)
    player.placeShip(3, 2)
    player.placeShip(3, 3)

    enemy.placeShip(5, 3)

    player.registerShot(true)    // попал
    player.registerShot(false)   // промах
    player.registerShot(true)    // попал

    println("Выстрелов: ${player.shots}")
    println("Попаданий: ${player.hits}")
    println(player.status())

    player.markShot(3, 2, true)
    player.markShot(0, 0, false)
    enemy.markShot(5, 3, true)

    printBothFields(player, enemy)

    player.takeDamage()
    player.takeDamage()
    println(player.shipsLeft)    // 18
    println(player.isAlive())    // true

    player.reset()
    println(player.status())

    ShipType.printShipTypes()

}

fun printBothFields(player: Player, enemy: Player, showEnemyShips: Boolean = false) {
    if (player.field().size != enemy.field().size) {
        print("Ошибка! Поля должны быть одинакового размера!")
        return
    }
    val size = player.field().size
    println("=== Ваше поле ===               === Поле противника ===")
    print("   ")
    for (c in 0 until size) print("$c ")
    print("     ")
    print("   ")
    for(c in 0 until size) print("$c ")
    println()

    for(r in 0 until size) {
        print("$r  ")
        for(c in 0 until size) print("${player.field()[r][c].toChar()} ")
        print("     ")
        print("$r  ")
        for(c in 0 until size) {
            val a1 = enemy.field()[r][c].toChar()
            val show = when {
                !showEnemyShips && a1 == '#' -> '.'
                else -> a1
            }
            print("$show ")
        }
        println()
    }
}
