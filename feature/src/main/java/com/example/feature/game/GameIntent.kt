package com.example.feature.game

import com.example.engine.model.Direction

sealed interface GameIntent {
    /** Движение + направление прицела (из джойстика) */
    data class Move(val x: Int, val y: Int, val aim: Direction?) : GameIntent

    /** Выстрел / melee-удар */
    data object Shoot : GameIntent

    /** Действие (открыть сундук, нажать рычаг, поговорить с NPC) */
    data object Interact : GameIntent

    /** Перезапуск текущей сцены */
    data object RestartScene : GameIntent

    /** Перезапуск всей игры */
    data object RestartGame : GameIntent
}