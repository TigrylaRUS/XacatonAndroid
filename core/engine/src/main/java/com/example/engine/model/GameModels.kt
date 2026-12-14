package com.example.engine.model

import com.example.domain.model.GameData
import com.example.domain.model.Scene

enum class CellType { EMPTY, BRICK, STEEL, WATER, BASE, SPAWN, GATE, KEY, HEALTH, COIN }

enum class Direction(val dx: Float, val dy: Float) {
    RIGHT(1f, 0f), LEFT(-1f, 0f), UP(0f, -1f), DOWN(0f, 1f),
    UP_RIGHT(0.707f, -0.707f), UP_LEFT(-0.707f, -0.707f),
    DOWN_RIGHT(0.707f, 0.707f), DOWN_LEFT(-0.707f, 0.707f);

    companion object {
        fun fromVector(dx: Float, dy: Float): Direction? {
            if (dx == 0f && dy == 0f) return null
            return entries.maxByOrNull { it.dx * dx + it.dy * dy }
        }
    }
}

enum class BulletOwner { PLAYER, ENEMY }

enum class WeaponType(val damage: Int, val speed: Float, val cooldown: Float, val ricochetDefault: Int, val bulletSize: Float) {
    // СКОРОСТЬ УМЕНЬШЕНА В 2–2.5 РАЗА
    PISTOL(damage = 1, speed = 5f, cooldown = 0.35f, ricochetDefault = 0, bulletSize = 8f),
    LASER(damage = 2, speed = 8f, cooldown = 0.25f, ricochetDefault = 2, bulletSize = 10f),
    MELEE(damage = 3, speed = 0f, cooldown = 0.4f, ricochetDefault = 0, bulletSize = 0f),
    SHOTGUN(damage = 1, speed = 6f, cooldown = 0.7f, ricochetDefault = 0, bulletSize = 6f);

    companion object {
        fun fromName(name: String): WeaponType = when (name.lowercase()) {
            "laser" -> LASER
            "melee" -> MELEE
            "shotgun" -> SHOTGUN
            else -> PISTOL
        }
    }
}

data class BulletState(
    var x: Float, var y: Float,
    var vx: Float, var vy: Float,
    val damage: Int,
    var ricochetLeft: Int,
    val owner: BulletOwner,
    val weapon: WeaponType,
    val direction: Direction,
    var isAlive: Boolean = true
) {
    companion object { const val WIDTH = 8f; const val HEIGHT = 8f }
}

data class PlayerState(
    var x: Float = 0f, var y: Float = 0f,
    var vx: Float = 0f, var vy: Float = 0f,
    var hp: Int = 5, var maxHp: Int = 5,
    var armor: Int = 0,
    var weapon: WeaponType = WeaponType.PISTOL,
    var facing: Direction = Direction.RIGHT,
    var shootCooldown: Float = 0f,
    var isMeleeAttacking: Boolean = false,
    var meleeTimer: Float = 0f,
    var invulnerableTimer: Float = 0f,
    var speed: Float = 4f,
    var keys: Set<String> = emptySet(),
    var sprite: String = "hero",
    var color: String = "#2E86AB"
) {
    companion object { const val WIDTH = 28f; const val HEIGHT = 28f; const val SPEED_DEFAULT = 4f }
}

data class EnemyState(
    var x: Float, var y: Float,
    var hp: Int, var maxHp: Int,
    var weapon: WeaponType = WeaponType.PISTOL,
    var damage: Int = 1,
    var speed: Float = 2f,
    var ricochet: Int = 0,
    var facing: Direction = Direction.LEFT,
    var direction: Int = 1,
    var shootCooldown: Float = 0f,
    var aiType: String = "patrol",
    var patrolMinX: Float = 0f,
    var patrolMaxX: Float = 0f,
    var patrolRadius: Float = 80f,
    var detectionRadius: Float = 300f,
    var isAlive: Boolean = true,
    var hitFlash: Float = 0f,
    var dropsItem: String = "",
    var canFly: Boolean = false,
    var invulnerable: Boolean = false
) {
    companion object { const val WIDTH = 28f; const val HEIGHT = 28f; const val SPEED_DEFAULT = 2f }
}

data class BossState(
    var x: Float, var y: Float,
    var name: String = "Босс",
    var hp: Int = 20, var maxHp: Int = 20,
    var weapon: WeaponType = WeaponType.LASER,
    var damage: Int = 2,
    var speed: Float = 1.5f,
    var currentPhase: Int = 1,
    var totalPhases: Int = 1,
    var aiType: String = "chaser",
    var size: Float = 2f,
    var weakPoint: String = "",
    var ricochet: Int = 0,
    var shootCooldown: Float = 0f,
    var direction: Int = 1,
    var isAlive: Boolean = true,
    var hitFlash: Float = 0f
) {
    companion object { const val BASE_WIDTH = 28f; const val BASE_HEIGHT = 28f }
    val width: Float get() = BASE_WIDTH * size
    val height: Float get() = BASE_HEIGHT * size
}

data class GateState(
    val id: Int,
    val x: Float, val y: Float,
    val width: Float, val height: Float,
    val opensWhen: String,
    val requiredKey: String,
    val timer: Float,
    var timerLeft: Float = timer,
    val lockedColor: String,
    val unlockedColor: String,
    val isSecret: Boolean = false,
    var isOpen: Boolean = false,
    var isOpening: Boolean = false,
    var openProgress: Float = 0f
)

data class ItemState(
    val id: Int,
    val x: Float, val y: Float,
    val type: String,
    val name: String,
    val value: Int,
    val weapon: String,
    val color: String,
    val disappearOnPickup: Boolean,
    var isPickedUp: Boolean = false,
    var pickupAnim: Float = 0f
) {
    companion object { const val SIZE = 20f }
}

/** Интерактивный предмет (сундук, рычаг, кнопка, NPC и т.д.) */
data class InteractiveItemState(
    val id: Int,
    val x: Float, val y: Float,
    val type: String,
    val name: String,
    val interactType: String,
    val opensGateId: Int,
    val givesItem: String,
    val message: String,
    val color: String,
    val oneTime: Boolean,
    var isUsed: Boolean = false
) {
    companion object { const val SIZE = 28f }
}

data class TrapState(
    val id: Int,
    val x: Float, val y: Float,
    val width: Float, val height: Float,
    val type: String,
    val damage: Int,
    val cooldown: Float,
    val color: String,
    var isActive: Boolean = true,
    var cooldownLeft: Float = 0f
)

data class MovableBlockState(
    val id: Int,
    val baseX: Float, val baseY: Float,
    val width: Float, val height: Float,
    val moveAxis: String,
    val moveRange: Float,
    val speed: Float,
    val color: String,
    var offset: Float = 0f,
    var direction: Int = 1
) {
    val x: Float get() = if (moveAxis == "x") baseX + offset else baseX
    val y: Float get() = if (moveAxis == "y") baseY + offset else baseY
}

data class ZoneState(
    val id: Int,
    val x: Float, val y: Float,
    val width: Float, val height: Float,
    val type: String,
    val value: Int,
    val targetX: Float, val targetY: Float,
    val color: String,
    var isActive: Boolean = true
)

data class SpawnerState(
    val id: Int,
    val x: Float, val y: Float,
    val interval: Float,
    val enemyType: String,
    val maxCount: Int,
    val enemyHp: Int,
    val weapon: String,
    var timerLeft: Float = interval,
    var spawnedCount: Int = 0
)

data class DecorationState(
    val x: Float, val y: Float,
    val type: String,
    val color: String
)

data class TriggerState(
    val id: Int,
    val x: Float, val y: Float,
    val event: String,
    val targetId: Int,
    val message: String,
    val once: Boolean,
    var isTriggered: Boolean = false
)

data class ParticleState(
    var x: Float, var y: Float,
    var vx: Float, var vy: Float,
    var life: Float = 0.5f,
    val maxLife: Float = 0.5f,
    val color: Long = 0xFFFFD166,
    val size: Float = 4f
)

data class FloatingTextState(
    var x: Float, var y: Float,
    val text: String,
    var life: Float = 1f,
    val color: Long = 0xFFFFFFFF,
    val velocityY: Float = -1f,
    val scale: Float = 1f
)

enum class GameStatus { PLAYING, WIN, LOSE, SCENE_COMPLETE, PAUSED }

data class EngineState(
    val gameData: GameData,
    val sceneIndex: Int,
    val grid: List<String>,
    val player: PlayerState,
    val enemies: List<EnemyState>,
    val bosses: List<BossState>,
    val bullets: List<BulletState>,
    val gates: List<GateState>,
    val items: List<ItemState>,
    val interactiveItems: List<InteractiveItemState>,   // НОВОЕ
    val traps: List<TrapState>,
    val movableBlocks: List<MovableBlockState>,
    val zones: List<ZoneState>,
    val spawners: List<SpawnerState>,
    val decorations: List<DecorationState>,
    val triggers: List<TriggerState>,
    val particles: List<ParticleState>,
    val floatingTexts: List<FloatingTextState>,
    val status: GameStatus,
    val totalScenes: Int,
    val frameCount: Long = 0L,
    val sceneTimer: Float = 0f,
    val sceneIntroTimer: Float = 3f,                    // НОВОЕ: 3 сек на всплывающий текст сцены
    val weather: String = "none",
    val textureTheme: String = "city",                  // НОВОЕ: палитра текстур
    val cameraX: Float = 0f,
    val cameraY: Float = 0f,
    val screenShake: Float = 0f
) {
    val currentScene: Scene
        get() = gameData.scenes[sceneIndex.coerceIn(0, gameData.scenes.lastIndex)]

    val aliveEnemies: List<EnemyState> get() = enemies.filter { it.isAlive }
    val aliveBosses: List<BossState> get() = bosses.filter { it.isAlive }
    val aliveBullets: List<BulletState> get() = bullets.filter { it.isAlive }
    val totalEnemies: Int get() = enemies.size + bosses.size
    val killedEnemies: Int get() = enemies.count { !it.isAlive } + bosses.count { !it.isAlive }
    val openGates: List<GateState> get() = gates.filter { it.isOpen }
    val collectedKeys: Set<String> get() = player.keys
    val remainingItems: List<ItemState> get() = items.filter { !it.isPickedUp }
}

