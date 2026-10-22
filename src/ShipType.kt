enum class ShipType(val size: Int) {
    BATTLESHIP(4),
    CRUISER(3),
    DESTROYER(2),
    BOAT(1);
    companion object {
        fun printShipTypes() {
            for (el in values()) {
                println("${el.name}: размер ${el.size}")
            }
        }
    }
}