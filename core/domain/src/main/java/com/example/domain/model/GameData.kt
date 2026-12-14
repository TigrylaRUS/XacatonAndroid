package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class GameData(
    val title: String = "Без названия",
    val theme: String = "",
    val description: String = "",
    val author: String = "",
    val version: String = "1.0",
    val scenes: List<Scene> = emptyList()
)

@Serializable
data class Scene(
    val id: Int = 0,
    val sceneText: String = "",
    val grid: List<String> = emptyList(),

    // === ИГРОК ===
    val playerStart: PointData = PointData(1f, 1f),
    val playerSprite: String = "hero",       // hero | cat | robot | knight | ninja | wizard | alien | pirate
    val playerColor: String = "#2E86AB",
    val playerWeapon: String = "pistol",
    val playerHp: Int = 5,
    val playerArmor: Int = 0,
    val playerSpeed: Float = 4f,

    // === ТЕКСТУРЫ ===
    val textureTheme: String = "city",       // city | medieval | space | forest | underwater | desert

    // === ЦЕЛЬ СЦЕНЫ ===
    val objective: String = "kill_all",      // kill_all | reach_flag | collect_keys | survive | interact
    val objectiveTimeLimit: Float = 0f,
    val objectiveCount: Int = 0,

    // === ОБЪЕКТЫ ===
    val enemies: List<EnemyData> = emptyList(),
    val bosses: List<BossData> = emptyList(),
    val gates: List<GateData> = emptyList(),
    val items: List<ItemData> = emptyList(),
    val interactiveItems: List<InteractiveItemData> = emptyList(),  // НОВОЕ
    val traps: List<TrapData> = emptyList(),
    val movableBlocks: List<MovableBlockData> = emptyList(),
    val zones: List<ZoneData> = emptyList(),
    val spawners: List<SpawnerData> = emptyList(),
    val decorations: List<DecorationData> = emptyList(),
    val triggers: List<TriggerData> = emptyList(),
    val dialogue: List<DialogueLine> = emptyList(),

    // === МОДИФИКАТОРЫ ===
    val gravityScale: Float = 1f,
    val ambientLight: Float = 1f,
    val musicTrack: String = "",
    val weather: String = "none"
)

@Serializable
data class PointData(val x: Float = 1f, val y: Float = 1f)

@Serializable
data class EnemyData(
    val x: Int, val y: Int,
    val hp: Int = 3, val maxHp: Int = 3,
    val weapon: String = "pistol",
    val damage: Int = 1,
    val speed: Float = 2f,
    val ricochet: Int = 0,
    val aiType: String = "patrol",
    val patrolRadius: Float = 80f,
    val detectionRadius: Float = 300f,
    val shootCooldown: Float = 1.5f,
    val dropsItem: String = "",
    val color: String = "#D62828",
    val canFly: Boolean = false,
    val invulnerable: Boolean = false
)

@Serializable
data class BossData(
    val x: Int, val y: Int,
    val name: String = "Босс",
    val hp: Int = 20, val maxHp: Int = 20,
    val weapon: String = "laser",
    val damage: Int = 2,
    val speed: Float = 1.5f,
    val phases: Int = 1,
    val aiType: String = "chaser",
    val size: Float = 2f,
    val weakPoint: String = "",
    val color: String = "#8B0000",
    val ricochet: Int = 0,
    val shootCooldown: Float = 1.0f
)

@Serializable
data class GateData(
    val x: Int, val y: Int,
    val width: Int = 1, val height: Int = 1,
    val opensWhen: String = "kill_all",
    val requiredKey: String = "",
    val timer: Float = 0f,
    val lockedColor: String = "#8B4513",
    val unlockedColor: String = "#06D6A0",
    val isSecret: Boolean = false
)

@Serializable
data class ItemData(
    val x: Int, val y: Int,
    val type: String = "key",
    val name: String = "gold_key",
    val value: Int = 1,
    val weapon: String = "",
    val color: String = "#F9C74F",
    val disappearOnPickup: Boolean = true
)

/**
 * Интерактивный предмет — с ним можно взаимодействовать (нажать E / кнопку «Действие»).
 * Например: рычаг, сундук, дверь, кнопка, NPC.
 */
@Serializable
data class InteractiveItemData(
    val x: Int, val y: Int,
    val type: String = "chest",             // chest | lever | button | door | npc | altar | switch
    val name: String = "chest_1",
    val interactType: String = "open",       // open | activate | talk | push | unlock
    val opensGateId: Int = -1,              // если type = lever/button → открыть ворота с этим id
    val givesItem: String = "",              // какой предмет даёт (name из items)
    val message: String = "",               // всплывающий текст при взаимодействии
    val color: String = "#F9C74F",
    val oneTime: Boolean = true
)

@Serializable
data class TrapData(
    val x: Int, val y: Int,
    val type: String = "spike",
    val damage: Int = 1,
    val cooldown: Float = 1f,
    val width: Float = 1f,
    val height: Float = 1f,
    val color: String = "#EF476F",
    val isActive: Boolean = true
)

@Serializable
data class MovableBlockData(
    val x: Int, val y: Int,
    val width: Int = 1, val height: Int = 1,
    val moveAxis: String = "x",
    val moveRange: Float = 2f,
    val speed: Float = 1f,
    val color: String = "#6C757D"
)

@Serializable
data class ZoneData(
    val x: Int, val y: Int,
    val width: Int = 1, val height: Int = 1,
    val type: String = "damage",
    val value: Int = 1,
    val targetX: Int = 0,
    val targetY: Int = 0,
    val color: String = "#9B59B6"
)

@Serializable
data class SpawnerData(
    val x: Int, val y: Int,
    val interval: Float = 5f,
    val enemyType: String = "patrol",
    val maxCount: Int = 3,
    val enemyHp: Int = 3,
    val weapon: String = "pistol"
)

@Serializable
data class DecorationData(
    val x: Int, val y: Int,
    val type: String = "tree",
    val color: String = "#2E7D32"
)

@Serializable
data class TriggerData(
    val x: Int, val y: Int,
    val event: String = "open_gate",
    val targetId: Int = 0,
    val message: String = "",
    val once: Boolean = true
)

@Serializable
data class DialogueLine(
    val speaker: String = "",
    val text: String = "",
    val sceneAt: Int = 0
)