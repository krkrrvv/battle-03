package model

enum class GameState {
    PLACING,
    PLAYER_TURN,
    ENEMY_TURN,
    FINISHED;
    fun describe(): String {
        return when (this) {
            PLACING -> "Размещение кораблей."
            PLAYER_TURN -> "Ваш ход."
            ENEMY_TURN -> "Ход противника."
            FINISHED -> "Игра окончена."
        }
    }
}