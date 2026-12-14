package com.example.engine

import com.example.domain.model.GameData
import com.example.domain.model.Scene
import com.example.engine.model.*

object GameEngine {

    // ==========================================================
    // СОЗДАНИЕ НАЧАЛЬНОГО СОСТОЯНИЯ
    // ==========================================================

    fun createInitialState(gameData: GameData): EngineState {
        val first = gameData.scenes.firstOrNull()
        val grid = first?.grid ?: emptyList()

        val playerStart = findPlayerStart(grid, first)
        val player = PlayerState(
            x = playerStart.first,
            y = playerStart.second,
            hp = first?.playerHp ?: 5,
            maxHp = first?.playerHp ?: 5,
            armor = first?.playerArmor ?: 0,
            weapon = WeaponType.fromName(first?.playerWeapon ?: "pistol"),
            speed = first?.playerSpeed ?: PlayerState.SPEED_DEFAULT,
            sprite = first?.playerSprite ?: "hero",
            color = first?.playerColor ?: "#2E86AB"
        )

        val enemies = buildEnemies(first, grid)
        val bosses = buildBosses(first, grid)
        val gates = buildGates(first, grid)
        val items = buildItems(first, grid)
        val interactiveItems = buildInteractiveItems(first, grid)
        val traps = buildTraps(first, grid)
        val movableBlocks = buildMovableBlocks(first, grid)
        val zones = buildZones(first, grid)
        val spawners = buildSpawners(first, grid)
        val decorations = buildDecorations(first, grid)
        val triggers = buildTriggers(first, grid)

        // Стартовый всплывающий текст сцены
        val introTexts = buildIntroTexts(first)

        return EngineState(
            gameData = gameData,
            sceneIndex = 0,
            grid = grid,
            player = player,
            enemies = enemies,
            bosses = bosses,
            bullets = emptyList(),
            gates = gates,
            items = items,
            interactiveItems = interactiveItems,
            traps = traps,
            movableBlocks = movableBlocks,
            zones = zones,
            spawners = spawners,
            decorations = decorations,
            triggers = triggers,
            particles = emptyList(),
            floatingTexts = introTexts,
            status = GameStatus.PLAYING,
            totalScenes = gameData.scenes.size,
            sceneIntroTimer = 3f,
            weather = first?.weather ?: "none",
            textureTheme = first?.textureTheme ?: "city"
        )
    }

    // ==========================================================
    // СТАРТОВЫЙ ТЕКСТ СЦЕНЫ (всплывающий в центре)
    // ==========================================================

    private fun buildIntroTexts(scene: Scene?): List<FloatingTextState> {
        val text = scene?.sceneText ?: return emptyList()
        if (text.isBlank()) return emptyList()
        return listOf(
            FloatingTextState(
                x = GamePhysics.WORLD_WIDTH / 2f,
                y = GamePhysics.WORLD_HEIGHT / 2f,
                text = text,
                life = 3f,
                color = 0xFFFFFFFF,
                velocityY = 0f,
                scale = 1.5f
            )
        )
    }

    // ==========================================================
    // ПОИСК СПАВНА ИГРОКА
    // ==========================================================

    private fun findPlayerStart(grid: List<String>, scene: Scene?): Pair<Float, Float> {
        for (row in grid.indices) {
            val line = grid[row]
            for (col in line.indices) {
                if (line[col] == 'P') return GamePhysics.cellCenter(col, row)
            }
        }
        val ps = scene?.playerStart
        if (ps != null) return GamePhysics.cellCenter(ps.x.toInt(), ps.y.toInt())
        return GamePhysics.cellCenter(1, 1)
    }

    // ==========================================================
    // СБОРКА ВРАГОВ
    // ==========================================================

    private fun buildEnemies(scene: Scene?, grid: List<String>): List<EnemyState> {
        val result = mutableListOf<EnemyState>()

        scene?.enemies?.forEach { e ->
            val (cx, cy) = GamePhysics.cellCenter(e.x, e.y)
            result.add(
                EnemyState(
                    x = cx, y = cy,
                    hp = e.hp, maxHp = e.maxHp,
                    weapon = WeaponType.fromName(e.weapon),
                    damage = e.damage,
                    speed = e.speed,
                    ricochet = e.ricochet,
                    aiType = e.aiType,
                    patrolRadius = e.patrolRadius,
                    detectionRadius = e.detectionRadius,
                    patrolMinX = (cx - e.patrolRadius).coerceAtLeast(0f),
                    patrolMaxX = (cx + e.patrolRadius).coerceAtMost(GamePhysics.WORLD_WIDTH - EnemyState.WIDTH),
                    dropsItem = e.dropsItem,
                    canFly = e.canFly,
                    invulnerable = e.invulnerable
                )
            )
        }

        for (row in grid.indices) {
            val line = grid[row]
            for (col in line.indices) {
                if (line[col] == 'E') {
                    val (cx, cy) = GamePhysics.cellCenter(col, row)
                    val exists = result.any {
                        kotlin.math.abs(it.x - cx) < 10f && kotlin.math.abs(it.y - cy) < 10f
                    }
                    if (!exists) {
                        result.add(
                            EnemyState(
                                x = cx, y = cy,
                                hp = 3, maxHp = 3,
                                weapon = WeaponType.PISTOL,
                                aiType = "patrol",
                                patrolMinX = (cx - 80f).coerceAtLeast(0f),
                                patrolMaxX = (cx + 80f).coerceAtMost(GamePhysics.WORLD_WIDTH - EnemyState.WIDTH)
                            )
                        )
                    }
                }
            }
        }
        return result
    }

    // ==========================================================
    // СБОРКА БОССОВ
    // ==========================================================

    private fun buildBosses(scene: Scene?, grid: List<String>): List<BossState> {
        return scene?.bosses?.map { b ->
            val (cx, cy) = GamePhysics.cellCenter(b.x, b.y)
            BossState(
                x = cx, y = cy,
                name = b.name,
                hp = b.hp, maxHp = b.maxHp,
                weapon = WeaponType.fromName(b.weapon),
                damage = b.damage,
                speed = b.speed,
                totalPhases = b.phases,
                aiType = b.aiType,
                size = b.size,
                weakPoint = b.weakPoint,
                ricochet = b.ricochet
            )
        } ?: emptyList()
    }

    // ==========================================================
    // СБОРКА ВОРОТ
    // ==========================================================

    private fun buildGates(scene: Scene?, grid: List<String>): List<GateState> {
        val result = mutableListOf<GateState>()
        var idCounter = 0

        scene?.gates?.forEach { g ->
            val (cx, cy) = GamePhysics.cellCenter(g.x, g.y)
            result.add(
                GateState(
                    id = idCounter++,
                    x = cx, y = cy,
                    width = g.width * GamePhysics.CELL_SIZE,
                    height = g.height * GamePhysics.CELL_SIZE,
                    opensWhen = g.opensWhen,
                    requiredKey = g.requiredKey,
                    timer = g.timer,
                    lockedColor = g.lockedColor,
                    unlockedColor = g.unlockedColor,
                    isSecret = g.isSecret
                )
            )
        }

        for (row in grid.indices) {
            val line = grid[row]
            for (col in line.indices) {
                if (line[col] == 'G') {
                    val (cx, cy) = GamePhysics.cellCenter(col, row)
                    val exists = result.any {
                        kotlin.math.abs(it.x - cx) < 10f && kotlin.math.abs(it.y - cy) < 10f
                    }
                    if (!exists) {
                        result.add(
                            GateState(
                                id = idCounter++,
                                x = cx, y = cy,
                                width = GamePhysics.CELL_SIZE,
                                height = GamePhysics.CELL_SIZE,
                                opensWhen = "kill_all",
                                requiredKey = "",
                                timer = 0f,
                                lockedColor = "#8B4513",
                                unlockedColor = "#06D6A0"
                            )
                        )
                    }
                }
            }
        }
        return result
    }

    // ==========================================================
    // СБОРКА ПРЕДМЕТОВ
    // ==========================================================

    private fun buildItems(scene: Scene?, grid: List<String>): List<ItemState> {
        val result = mutableListOf<ItemState>()
        var idCounter = 0

        scene?.items?.forEach { item ->
            val (cx, cy) = GamePhysics.cellCenter(item.x, item.y)
            result.add(
                ItemState(
                    id = idCounter++,
                    x = cx, y = cy,
                    type = item.type,
                    name = item.name,
                    value = item.value,
                    weapon = item.weapon,
                    color = item.color,
                    disappearOnPickup = item.disappearOnPickup
                )
            )
        }

        for (row in grid.indices) {
            val line = grid[row]
            for (col in line.indices) {
                val (cx, cy) = GamePhysics.cellCenter(col, row)
                when (line[col]) {
                    'K' -> result.add(ItemState(idCounter++, cx, cy, "key", "gold_key", 1, "", "#F9C74F", true))
                    'H' -> result.add(ItemState(idCounter++, cx, cy, "health", "medkit", 2, "", "#06D6A0", true))
                    'C' -> result.add(ItemState(idCounter++, cx, cy, "coin", "coin", 1, "", "#F9C74F", true))
                }
            }
        }
        return result
    }

    // ==========================================================
    // СБОРКА ИНТЕРАКТИВНЫХ ПРЕДМЕТОВ
    // ==========================================================

    private fun buildInteractiveItems(scene: Scene?, grid: List<String>): List<InteractiveItemState> {
        return scene?.interactiveItems?.mapIndexed { idx, it ->
            val (cx, cy) = GamePhysics.cellCenter(it.x, it.y)
            InteractiveItemState(
                id = idx,
                x = cx, y = cy,
                type = it.type,
                name = it.name,
                interactType = it.interactType,
                opensGateId = it.opensGateId,
                givesItem = it.givesItem,
                message = it.message,
                color = it.color,
                oneTime = it.oneTime
            )
        } ?: emptyList()
    }

    private fun buildTraps(scene: Scene?, grid: List<String>): List<TrapState> {
        return scene?.traps?.mapIndexed { idx, t ->
            val (cx, cy) = GamePhysics.cellCenter(t.x, t.y)
            TrapState(idx, cx, cy, t.width * GamePhysics.CELL_SIZE, t.height * GamePhysics.CELL_SIZE,
                t.type, t.damage, t.cooldown, t.color, t.isActive)
        } ?: emptyList()
    }

    private fun buildMovableBlocks(scene: Scene?, grid: List<String>): List<MovableBlockState> {
        return scene?.movableBlocks?.mapIndexed { idx, m ->
            val (cx, cy) = GamePhysics.cellCenter(m.x, m.y)
            MovableBlockState(idx, cx, cy, m.width * GamePhysics.CELL_SIZE, m.height * GamePhysics.CELL_SIZE,
                m.moveAxis, m.moveRange * GamePhysics.CELL_SIZE, m.speed, m.color)
        } ?: emptyList()
    }

    private fun buildZones(scene: Scene?, grid: List<String>): List<ZoneState> {
        return scene?.zones?.mapIndexed { idx, z ->
            val (cx, cy) = GamePhysics.cellCenter(z.x, z.y)
            ZoneState(idx, cx, cy, z.width * GamePhysics.CELL_SIZE, z.height * GamePhysics.CELL_SIZE,
                z.type, z.value, z.targetX * GamePhysics.CELL_SIZE, z.targetY * GamePhysics.CELL_SIZE, z.color)
        } ?: emptyList()
    }

    private fun buildSpawners(scene: Scene?, grid: List<String>): List<SpawnerState> {
        return scene?.spawners?.mapIndexed { idx, s ->
            val (cx, cy) = GamePhysics.cellCenter(s.x, s.y)
            SpawnerState(idx, cx, cy, s.interval, s.enemyType, s.maxCount, s.enemyHp, s.weapon)
        } ?: emptyList()
    }

    private fun buildDecorations(scene: Scene?, grid: List<String>): List<DecorationState> {
        return scene?.decorations?.map { d ->
            val (cx, cy) = GamePhysics.cellCenter(d.x, d.y)
            DecorationState(cx, cy, d.type, d.color)
        } ?: emptyList()
    }

    private fun buildTriggers(scene: Scene?, grid: List<String>): List<TriggerState> {
        return scene?.triggers?.mapIndexed { idx, t ->
            val (cx, cy) = GamePhysics.cellCenter(t.x, t.y)
            TriggerState(idx, cx, cy, t.event, t.targetId, t.message, t.once)
        } ?: emptyList()
    }

    // ==========================================================
    // ГЛАВНЫЙ ЦИКЛ ОБНОВЛЕНИЯ
    // ==========================================================

    fun update(state: EngineState, moveX: Int, moveY: Int, aimDir: Direction?): EngineState {
        if (state.status != GameStatus.PLAYING) return state

        var grid = state.grid.toMutableList()
        var player = state.player.copy()
        var enemies = state.enemies.toMutableList()
        var bosses = state.bosses.toMutableList()
        var bullets = state.bullets.toMutableList()
        var gates = state.gates.toMutableList()
        var items = state.items.toMutableList()
        var interactiveItems = state.interactiveItems.toMutableList()
        var traps = state.traps.toMutableList()
        var movableBlocks = state.movableBlocks.toMutableList()
        var spawners = state.spawners.toMutableList()
        var triggers = state.triggers.toMutableList()
        var particles = state.particles.toMutableList()
        var floatingTexts = state.floatingTexts.toMutableList()

        // 1. Таймеры
        if (player.shootCooldown > 0f) player.shootCooldown = (player.shootCooldown - 0.016f).coerceAtLeast(0f)
        if (player.meleeTimer > 0f) {
            player.meleeTimer = (player.meleeTimer - 0.016f).coerceAtLeast(0f)
            if (player.meleeTimer <= 0f) player.isMeleeAttacking = false
        }
        if (player.invulnerableTimer > 0f) player.invulnerableTimer = (player.invulnerableTimer - 0.016f).coerceAtLeast(0f)

        // Стартовый таймер сцены (для всплывающего текста)
        val newIntroTimer = (state.sceneIntroTimer - 0.016f).coerceAtLeast(0f)

        // 2. Направление прицела
        if (aimDir != null) player.facing = aimDir

        // 3. Движение игрока
        player = movePlayer(player, moveX, moveY, grid, gates, movableBlocks)

        // 4. Враги
        enemies = enemies.map { enemy ->
            if (!enemy.isAlive) return@map enemy
            var e = enemy.copy()
            e = updateEnemyAI(e, player, grid, gates, movableBlocks)
            if (e.shootCooldown > 0f) e.shootCooldown = (e.shootCooldown - 0.016f).coerceAtLeast(0f)
            if (e.hitFlash > 0f) e.hitFlash = (e.hitFlash - 0.016f).coerceAtLeast(0f)

            if (e.shootCooldown <= 0f && canSeePlayer(e, player)) {
                val dirToPlayer = directionTowards(e.x, e.y, player.x, player.y)
                val newBullet = spawnBullet(e.x, e.y, e.weapon, e.damage, e.ricochet, BulletOwner.ENEMY, dirToPlayer)
                bullets.add(newBullet)
                e = e.copy(shootCooldown = e.weapon.cooldown)
            }
            e
        }.toMutableList()

        // 5. Боссы
        bosses = bosses.map { boss ->
            if (!boss.isAlive) return@map boss
            var b = boss.copy()
            b = updateBossAI(b, player, grid, gates, movableBlocks)
            if (b.shootCooldown > 0f) b.shootCooldown = (b.shootCooldown - 0.016f).coerceAtLeast(0f)
            if (b.hitFlash > 0f) b.hitFlash = (b.hitFlash - 0.016f).coerceAtLeast(0f)
            if (b.shootCooldown <= 0f) {
                val dirToPlayer = directionTowards(b.x, b.y, player.x, player.y)
                val newBullet = spawnBullet(b.x, b.y, b.weapon, b.damage, b.ricochet, BulletOwner.ENEMY, dirToPlayer)
                bullets.add(newBullet)
                b = b.copy(shootCooldown = 0.8f)
            }
            b
        }.toMutableList()

        // 6. Пули
        val newBullets = mutableListOf<BulletState>()
        bullets.forEach { bullet ->
            if (!bullet.isAlive) return@forEach
            val result = processBullet(bullet, grid, gates, player, enemies, bosses)
            if (result.gridChanged) grid = result.grid.toMutableList()
            if (result.hitPlayer) {
                if (player.invulnerableTimer <= 0f) {
                    player = player.copy(
                        hp = (player.hp - result.damage).coerceAtLeast(0),
                        invulnerableTimer = 0.8f
                    )
                    floatingTexts.add(FloatingTextState(player.x, player.y - 20f, "-${result.damage}", color = 0xFFEF476F))
                }
            }
            enemies = result.enemies.toMutableList()
            bosses = result.bosses.toMutableList()
            if (result.bullet.isAlive) newBullets.add(result.bullet)
        }

        // 7. Ловушки
        traps = traps.map { trap ->
            var t = trap.copy()
            if (t.cooldownLeft > 0f) t.cooldownLeft = (t.cooldownLeft - 0.016f).coerceAtLeast(0f)
            if (t.isActive && t.cooldownLeft <= 0f && GamePhysics.isInTrap(
                    player.x, player.y, PlayerState.WIDTH, PlayerState.HEIGHT,
                    t.x, t.y, t.width, t.height
                )
            ) {
                player = player.copy(hp = (player.hp - t.damage).coerceAtLeast(0))
                t = t.copy(cooldownLeft = t.cooldown)
                floatingTexts.add(FloatingTextState(player.x, player.y - 20f, "-${t.damage}", color = 0xFFEF476F))
            }
            t
        } as MutableList<TrapState>

        // 8. Движущиеся блоки
        movableBlocks = movableBlocks.map { block ->
            var b = block.copy()
            b.offset += b.speed * b.direction
            if (b.offset >= b.moveRange || b.offset <= 0f) b.direction *= -1
            b.offset = b.offset.coerceIn(0f, b.moveRange)
            b
        } as MutableList<MovableBlockState>

        // 9. Зоны
        state.zones.forEach { zone ->
            if (zone.isActive && GamePhysics.isInZone(
                    player.x, player.y, PlayerState.WIDTH, PlayerState.HEIGHT,
                    zone.x, zone.y, zone.width, zone.height
                )
            ) {
                when (zone.type) {
                    "heal" -> player = player.copy(hp = (player.hp + zone.value).coerceAtMost(player.maxHp))
                    "damage" -> player = player.copy(hp = (player.hp - zone.value).coerceAtLeast(0))
                    "teleport" -> player = player.copy(x = zone.targetX, y = zone.targetY)
                }
            }
        }

        // 10. Предметы (подбор)
        items = items.map { item ->
            if (item.isPickedUp) return@map item
            if (GamePhysics.aabb(
                    player.x, player.y, PlayerState.WIDTH, PlayerState.HEIGHT,
                    item.x - ItemState.SIZE / 2f, item.y - ItemState.SIZE / 2f, ItemState.SIZE, ItemState.SIZE
                )
            ) {
                when (item.type) {
                    "key" -> player = player.copy(keys = player.keys + item.name)
                    "health" -> player = player.copy(hp = (player.hp + item.value).coerceAtMost(player.maxHp))
                    "armor" -> player = player.copy(armor = player.armor + item.value)
                    "weapon" -> player = player.copy(weapon = WeaponType.fromName(item.weapon))
                }
                floatingTexts.add(FloatingTextState(item.x, item.y - 20f, item.type, color = 0xFF06D6A0))
                item.copy(isPickedUp = true)
            } else item
        } as MutableList<ItemState>

        // 11. Спавнеры
        spawners = spawners.map { spawner ->
            var s = spawner.copy()
            s.timerLeft = (s.timerLeft - 0.016f).coerceAtLeast(0f)
            if (s.timerLeft <= 0f && s.spawnedCount < s.maxCount) {
                enemies.add(
                    EnemyState(
                        x = s.x, y = s.y,
                        hp = s.enemyHp, maxHp = s.enemyHp,
                        weapon = WeaponType.fromName(s.weapon),
                        aiType = s.enemyType
                    )
                )
                s = s.copy(timerLeft = s.interval, spawnedCount = s.spawnedCount + 1)
            }
            s
        } as MutableList<SpawnerState>

        // 12. Триггеры
        triggers = triggers.map { trigger ->
            if (trigger.isTriggered && trigger.once) return@map trigger
            if (GamePhysics.aabb(
                    player.x, player.y, PlayerState.WIDTH, PlayerState.HEIGHT,
                    trigger.x - 20f, trigger.y - 20f, 40f, 40f
                )
            ) {
                when (trigger.event) {
                    "open_gate" -> gates = gates.map { g ->
                        if (g.id == trigger.targetId) g.copy(isOpen = true) else g
                    } as MutableList<GateState>

                    "win" -> return state.copy(status = GameStatus.WIN)
                    "lose" -> return state.copy(status = GameStatus.LOSE)
                }
                trigger.copy(isTriggered = true)
            } else trigger
        } as MutableList<TriggerState>

        // 13. Ворота (открытие по условиям)
        gates = gates.map { gate ->
            if (gate.isOpen) return@map gate
            val shouldOpen = when (gate.opensWhen) {
                "kill_all" -> enemies.all { !it.isAlive } && bosses.all { !it.isAlive }
                "collect_all" -> items.filter { it.type == "key" }.all { it.isPickedUp }
                "key" -> gate.requiredKey in player.keys
                "timer" -> gate.timerLeft <= 0f
                "interact" -> interactiveItems.all { it.isUsed }
                else -> false
            }
            if (shouldOpen) gate.copy(isOpen = true, isOpening = true) else gate
        } as MutableList<GateState>

        // 14. Частицы и всплывающий текст
        particles = particles.map { p ->
            val newVy = p.vy + 0.3f
            p.copy(x = p.x + p.vx, y = p.y + newVy, vy = newVy, life = (p.life - 0.016f).coerceAtLeast(0f))
        }.filter { it.life > 0f }.toMutableList()

        floatingTexts = floatingTexts.map { ft ->
            ft.copy(y = ft.y + ft.velocityY, life = (ft.life - 0.016f).coerceAtLeast(0f))
        }.filter { it.life > 0f }.toMutableList()

        // 15. Проверка победы/поражения
        val allEnemiesDead = enemies.all { !it.isAlive } && bosses.all { !it.isAlive }
        val allInteractiveUsed = interactiveItems.all { it.isUsed }
        val objective = state.currentScene.objective

        val sceneComplete = when (objective) {
            "kill_all" -> allEnemiesDead
            "collect_keys" -> items.filter { it.type == "key" }.all { it.isPickedUp }
            "interact" -> allInteractiveUsed
            "reach_flag" -> false
            else -> allEnemiesDead
        }

        val newStatus = when {
            player.hp <= 0 -> GameStatus.LOSE
            sceneComplete -> if (state.sceneIndex + 1 >= state.totalScenes) GameStatus.WIN else GameStatus.SCENE_COMPLETE
            else -> GameStatus.PLAYING
        }

        return state.copy(
            grid = grid,
            player = player,
            enemies = enemies,
            bosses = bosses,
            bullets = newBullets,
            gates = gates,
            items = items,
            interactiveItems = interactiveItems,
            traps = traps,
            movableBlocks = movableBlocks,
            spawners = spawners,
            triggers = triggers,
            particles = particles,
            floatingTexts = floatingTexts,
            status = newStatus,
            frameCount = state.frameCount + 1,
            sceneTimer = state.sceneTimer + 0.016f,
            sceneIntroTimer = newIntroTimer
        )
    }

    // ==========================================================
    // ВЗАИМОДЕЙСТВИЕ (кнопка «Действие»)
    // ==========================================================

    fun interact(state: EngineState): EngineState {
        if (state.status != GameStatus.PLAYING) return state
        val p = state.player
        val interactRange = 50f

        // Ищем ближайший интерактивный предмет в радиусе
        val target = state.interactiveItems
            .filter { !it.isUsed || !it.oneTime }
            .minByOrNull { item ->
                val dx = item.x - (p.x + PlayerState.WIDTH / 2f)
                val dy = item.y - (p.y + PlayerState.HEIGHT / 2f)
                kotlin.math.sqrt(dx * dx + dy * dy)
            }
            ?.takeIf { item ->
                val dx = item.x - (p.x + PlayerState.WIDTH / 2f)
                val dy = item.y - (p.y + PlayerState.HEIGHT / 2f)
                kotlin.math.sqrt(dx * dx + dy * dy) < interactRange
            } ?: return state

        // Применяем эффект
        var newState = state
        var gates = state.gates.toMutableList()
        var items = state.items.toMutableList()
        var floatingTexts = state.floatingTexts.toMutableList()

        if (target.opensGateId >= 0) {
            gates = gates.map { g ->
                if (g.id == target.opensGateId) g.copy(isOpen = true) else g
            }.toMutableList()
        }
        if (target.givesItem.isNotBlank()) {
            // Находим предмет и даём его игроку (или отмечаем как подобранный)
            items = items.map { item ->
                if (item.name == target.givesItem && !item.isPickedUp) item.copy(isPickedUp = true) else item
            }.toMutableList()
            // Если это ключ — добавляем в player.keys
            if (target.givesItem.contains("key")) {
                newState = newState.copy(player = newState.player.copy(keys = newState.player.keys + target.givesItem))
            }
        }
        if (target.message.isNotBlank()) {
            floatingTexts.add(
                FloatingTextState(
                    x = target.x,
                    y = target.y - 30f,
                    text = target.message,
                    life = 2f,
                    color = 0xFFFFD166,
                    velocityY = -0.5f,
                    scale = 1.2f
                )
            )
        }

        // Помечаем предмет использованным
        val newInteractive = state.interactiveItems.map { it ->
            if (it.id == target.id) it.copy(isUsed = true) else it
        }

        return state.copy(
            gates = gates,
            items = items,
            interactiveItems = newInteractive,
            floatingTexts = floatingTexts,
            player = newState.player
        )
    }

    // ==========================================================
    // ДВИЖЕНИЕ ИГРОКА
    // ==========================================================

    private fun movePlayer(
        player: PlayerState, moveX: Int, moveY: Int,
        grid: List<String>, gates: List<GateState>, movableBlocks: List<MovableBlockState>
    ): PlayerState {
        var p = player.copy()
        val speed = p.speed
        if (moveX != 0) {
            val newX = (p.x + moveX * speed).coerceIn(0f, GamePhysics.WORLD_WIDTH - PlayerState.WIDTH)
            if (!GamePhysics.collidesWithGridMovement(newX, p.y, PlayerState.WIDTH, PlayerState.HEIGHT, grid, gates, movableBlocks)) p.x = newX
        }
        if (moveY != 0) {
            val newY = (p.y + moveY * speed).coerceIn(0f, GamePhysics.WORLD_HEIGHT - PlayerState.HEIGHT)
            if (!GamePhysics.collidesWithGridMovement(p.x, newY, PlayerState.WIDTH, PlayerState.HEIGHT, grid, gates, movableBlocks)) p.y = newY
        }
        return p
    }

    // ==========================================================
    // ИИ ВРАГОВ
    // ==========================================================

    private fun updateEnemyAI(
        enemy: EnemyState, player: PlayerState,
        grid: List<String>, gates: List<GateState>, movableBlocks: List<MovableBlockState>
    ): EnemyState = when (enemy.aiType) {
        "patrol" -> patrolEnemy(enemy, grid, gates, movableBlocks)
        "chaser" -> chaserEnemy(enemy, player, grid, gates, movableBlocks)
        "turret" -> enemy
        "coward" -> cowardEnemy(enemy, player, grid, gates, movableBlocks)
        "ambush" -> enemy
        else -> patrolEnemy(enemy, grid, gates, movableBlocks)
    }

    private fun patrolEnemy(enemy: EnemyState, grid: List<String>, gates: List<GateState>, movableBlocks: List<MovableBlockState>): EnemyState {
        var e = enemy.copy()
        val newX = (e.x + e.speed * e.direction).coerceIn(0f, GamePhysics.WORLD_WIDTH - EnemyState.WIDTH)
        val wouldCollide = GamePhysics.collidesWithGridMovement(newX, e.y, EnemyState.WIDTH, EnemyState.HEIGHT, grid, gates, movableBlocks)
        val outOfPatrol = newX <= e.patrolMinX || newX >= e.patrolMaxX
        if (wouldCollide || outOfPatrol) e.direction *= -1 else e.x = newX
        e.facing = if (e.direction > 0) Direction.RIGHT else Direction.LEFT
        return e
    }

    private fun chaserEnemy(enemy: EnemyState, player: PlayerState, grid: List<String>, gates: List<GateState>, movableBlocks: List<MovableBlockState>): EnemyState {
        var e = enemy.copy()
        val dx = player.x - e.x
        val dy = player.y - e.y
        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
        if (dist > 60f) {
            val stepX = (dx / dist) * e.speed
            val stepY = (dy / dist) * e.speed
            val newX = (e.x + stepX).coerceIn(0f, GamePhysics.WORLD_WIDTH - EnemyState.WIDTH)
            if (!GamePhysics.collidesWithGridMovement(newX, e.y, EnemyState.WIDTH, EnemyState.HEIGHT, grid, gates, movableBlocks)) e.x = newX
            val newY = (e.y + stepY).coerceIn(0f, GamePhysics.WORLD_HEIGHT - EnemyState.HEIGHT)
            if (!GamePhysics.collidesWithGridMovement(e.x, newY, EnemyState.WIDTH, EnemyState.HEIGHT, grid, gates, movableBlocks)) e.y = newY
            e.direction = if (dx > 0) 1 else -1
        }
        e.facing = directionTowards(e.x, e.y, player.x, player.y)
        return e
    }

    private fun cowardEnemy(enemy: EnemyState, player: PlayerState, grid: List<String>, gates: List<GateState>, movableBlocks: List<MovableBlockState>): EnemyState {
        var e = enemy.copy()
        val dx = player.x - e.x
        val dy = player.y - e.y
        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
        if (dist < 200f) {
            val stepX = -(dx / dist) * e.speed
            val stepY = -(dy / dist) * e.speed
            val newX = (e.x + stepX).coerceIn(0f, GamePhysics.WORLD_WIDTH - EnemyState.WIDTH)
            if (!GamePhysics.collidesWithGridMovement(newX, e.y, EnemyState.WIDTH, EnemyState.HEIGHT, grid, gates, movableBlocks)) e.x = newX
            val newY = (e.y + stepY).coerceIn(0f, GamePhysics.WORLD_HEIGHT - EnemyState.HEIGHT)
            if (!GamePhysics.collidesWithGridMovement(e.x, newY, EnemyState.WIDTH, EnemyState.HEIGHT, grid, gates, movableBlocks)) e.y = newY
        }
        e.facing = directionTowards(e.x, e.y, player.x, player.y)
        return e
    }

    private fun updateBossAI(boss: BossState, player: PlayerState, grid: List<String>, gates: List<GateState>, movableBlocks: List<MovableBlockState>): BossState {
        var b = boss.copy()
        val dx = player.x - b.x
        val dy = player.y - b.y
        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
        if (b.aiType == "chaser" && dist > 80f) {
            val stepX = (dx / dist) * b.speed
            val stepY = (dy / dist) * b.speed
            val newX = (b.x + stepX).coerceIn(0f, GamePhysics.WORLD_WIDTH - b.width)
            if (!GamePhysics.collidesWithGridMovement(newX, b.y, b.width, b.height, grid, gates, movableBlocks)) b.x = newX
            val newY = (b.y + stepY).coerceIn(0f, GamePhysics.WORLD_HEIGHT - b.height)
            if (!GamePhysics.collidesWithGridMovement(b.x, newY, b.width, b.height, grid, gates, movableBlocks)) b.y = newY
        }
        b.direction = if (dx > 0) 1 else -1
        return b
    }

    private fun canSeePlayer(enemy: EnemyState, player: PlayerState): Boolean {
        val dx = player.x - enemy.x
        val dy = player.y - enemy.y
        return kotlin.math.sqrt(dx * dx + dy * dy) < enemy.detectionRadius
    }

    private fun directionTowards(x1: Float, y1: Float, x2: Float, y2: Float): Direction {
        val dx = x2 - x1
        val dy = y2 - y1
        return Direction.fromVector(dx, dy) ?: Direction.RIGHT
    }

    // ==========================================================
    // СТРЕЛЬБА ИГРОКА
    // ==========================================================

    fun shootPlayer(state: EngineState): EngineState {
        if (state.status != GameStatus.PLAYING) return state
        val player = state.player
        if (player.shootCooldown > 0f) return state

        return when (player.weapon) {
            WeaponType.MELEE -> meleeAttackPlayer(state)
            else -> {
                val bullet = spawnBulletFromPlayer(state)
                if (bullet != null) {
                    state.copy(
                        player = player.copy(shootCooldown = player.weapon.cooldown),
                        bullets = state.bullets + bullet
                    )
                } else state
            }
        }
    }

    private fun spawnBulletFromPlayer(state: EngineState): BulletState? {
        val p = state.player
        val dir = p.facing
        val speed = p.weapon.speed
        val (dx, dy) = GamePhysics.directionVector(dir)
        val startX = p.x + PlayerState.WIDTH / 2f - BulletState.WIDTH / 2f + dx * PlayerState.WIDTH / 2f
        val startY = p.y + PlayerState.HEIGHT / 2f - BulletState.HEIGHT / 2f + dy * PlayerState.HEIGHT / 2f
        return BulletState(
            x = startX, y = startY,
            vx = dx * speed, vy = dy * speed,
            damage = p.weapon.damage,
            ricochetLeft = p.weapon.ricochetDefault,
            owner = BulletOwner.PLAYER,
            weapon = p.weapon,
            direction = dir
        )
    }

    private fun spawnBullet(x: Float, y: Float, weapon: WeaponType, damage: Int, ricochet: Int, owner: BulletOwner, dir: Direction): BulletState {
        val (dx, dy) = GamePhysics.directionVector(dir)
        return BulletState(
            x = x + EnemyState.WIDTH / 2f - BulletState.WIDTH / 2f,
            y = y + EnemyState.HEIGHT / 2f - BulletState.HEIGHT / 2f,
            vx = dx * weapon.speed,
            vy = dy * weapon.speed,
            damage = damage,
            ricochetLeft = ricochet,
            owner = owner,
            weapon = weapon,
            direction = dir
        )
    }

    private fun meleeAttackPlayer(state: EngineState): EngineState {
        val p = state.player.copy(
            isMeleeAttacking = true,
            meleeTimer = 0.3f,
            shootCooldown = state.player.weapon.cooldown
        )
        val updatedEnemies = state.enemies.map { enemy ->
            if (!enemy.isAlive) return@map enemy
            val dx = kotlin.math.abs(enemy.x - p.x)
            val dy = kotlin.math.abs(enemy.y - p.y)
            if (dx < 50f && dy < 50f) {
                val newHp = (enemy.hp - p.weapon.damage).coerceAtLeast(0)
                enemy.copy(hp = newHp, isAlive = newHp > 0, hitFlash = 0.2f)
            } else enemy
        }
        val updatedBosses = state.bosses.map { boss ->
            if (!boss.isAlive) return@map boss
            val dx = kotlin.math.abs(boss.x - p.x)
            val dy = kotlin.math.abs(boss.y - p.y)
            if (dx < 60f && dy < 60f) {
                val newHp = (boss.hp - p.weapon.damage).coerceAtLeast(0)
                boss.copy(hp = newHp, isAlive = newHp > 0, hitFlash = 0.2f)
            } else boss
        }
        return state.copy(player = p, enemies = updatedEnemies, bosses = updatedBosses)
    }

    // ==========================================================
    // ОБРАБОТКА ПУЛИ
    // ==========================================================

    data class BulletProcessResult(
        val bullet: BulletState,
        val grid: List<String>,
        val gridChanged: Boolean,
        val enemies: List<EnemyState>,
        val bosses: List<BossState>,
        val hitPlayer: Boolean,
        val damage: Int
    )

    private fun processBullet(
        bullet: BulletState,
        grid: List<String>,
        gates: List<GateState>,
        player: PlayerState,
        enemies: List<EnemyState>,
        bosses: List<BossState>
    ): BulletProcessResult {
        var b = bullet.copy()
        var g = grid
        var gridChanged = false
        var enemiesList = enemies
        var bossesList = bosses
        var hitPlayer = false

        b.x += b.vx
        b.y += b.vy

        if (b.x < 0f || b.x > GamePhysics.WORLD_WIDTH || b.y < 0f || b.y > GamePhysics.WORLD_HEIGHT) {
            b.isAlive = false
            return BulletProcessResult(b, g, gridChanged, enemiesList, bossesList, false, 0)
        }

        val cellCol = GamePhysics.colOf(b.x + BulletState.WIDTH / 2f)
        val cellRow = GamePhysics.rowOf(b.y + BulletState.HEIGHT / 2f)
        val cell = GamePhysics.cellAt(g, cellCol, cellRow)

        when (cell) {
            CellType.STEEL -> {
                if (b.ricochetLeft > 0) {
                    b.ricochetLeft--
                    b.vx = -b.vx
                    b.x += b.vx * 2
                } else b.isAlive = false
            }
            CellType.BRICK -> {
                val newRow = g[cellRow].toCharArray()
                newRow[cellCol] = '.'
                g = g.toMutableList().also { it[cellRow] = String(newRow) }
                gridChanged = true
                b.isAlive = false
            }
            CellType.GATE -> {
                val gate = GamePhysics.findGateAt(gates, cellCol, cellRow)
                if (gate != null && !gate.isOpen) b.isAlive = false
            }
            else -> {}
        }

        if (b.owner == BulletOwner.ENEMY && GamePhysics.aabb(
                b.x, b.y, BulletState.WIDTH, BulletState.HEIGHT,
                player.x, player.y, PlayerState.WIDTH, PlayerState.HEIGHT
            )
        ) {
            hitPlayer = true
            b.isAlive = false
            return BulletProcessResult(b, g, gridChanged, enemiesList, bossesList, true, b.damage)
        }

        if (b.owner == BulletOwner.PLAYER) {
            enemiesList = enemiesList.map { enemy ->
                if (enemy.isAlive && GamePhysics.aabb(
                        b.x, b.y, BulletState.WIDTH, BulletState.HEIGHT,
                        enemy.x, enemy.y, EnemyState.WIDTH, EnemyState.HEIGHT
                    )
                ) {
                    val newHp = (enemy.hp - b.damage).coerceAtLeast(0)
                    b.isAlive = false
                    enemy.copy(hp = newHp, isAlive = newHp > 0, hitFlash = 0.2f)
                } else enemy
            }
            bossesList = bossesList.map { boss ->
                if (boss.isAlive && GamePhysics.aabb(
                        b.x, b.y, BulletState.WIDTH, BulletState.HEIGHT,
                        boss.x, boss.y, boss.width, boss.height
                    )
                ) {
                    val newHp = (boss.hp - b.damage).coerceAtLeast(0)
                    b.isAlive = false
                    val newPhase = when {
                        newHp <= boss.maxHp / 3 -> 3
                        newHp <= boss.maxHp * 2 / 3 -> 2
                        else -> 1
                    }
                    boss.copy(hp = newHp, isAlive = newHp > 0, hitFlash = 0.2f, currentPhase = newPhase)
                } else boss
            }
        }

        return BulletProcessResult(b, g, gridChanged, enemiesList, bossesList, hitPlayer, 0)
    }

    // ==========================================================
    // ПЕРЕХОД НА СЛЕДУЮЩУЮ СЦЕНУ
    // ==========================================================

    fun goToNextScene(state: EngineState): EngineState {
        val nextIndex = state.sceneIndex + 1
        if (nextIndex >= state.totalScenes) return state.copy(status = GameStatus.WIN)

        val next = state.gameData.scenes[nextIndex]
        val grid = next.grid
        val playerStart = findPlayerStart(grid, next)
        val player = PlayerState(
            x = playerStart.first, y = playerStart.second,
            hp = next.playerHp, maxHp = next.playerHp,
            weapon = WeaponType.fromName(next.playerWeapon),
            sprite = next.playerSprite,
            color = next.playerColor
        )
        val enemies = buildEnemies(next, grid)
        val bosses = buildBosses(next, grid)
        val gates = buildGates(next, grid)
        val items = buildItems(next, grid)
        val interactiveItems = buildInteractiveItems(next, grid)
        val traps = buildTraps(next, grid)
        val movableBlocks = buildMovableBlocks(next, grid)
        val zones = buildZones(next, grid)
        val spawners = buildSpawners(next, grid)
        val decorations = buildDecorations(next, grid)
        val triggers = buildTriggers(next, grid)

        return state.copy(
            sceneIndex = nextIndex,
            grid = grid,
            player = player,
            enemies = enemies,
            bosses = bosses,
            bullets = emptyList(),
            gates = gates,
            items = items,
            interactiveItems = interactiveItems,
            traps = traps,
            movableBlocks = movableBlocks,
            zones = zones,
            spawners = spawners,
            decorations = decorations,
            triggers = triggers,
            particles = emptyList(),
            floatingTexts = buildIntroTexts(next),
            status = GameStatus.PLAYING,
            sceneTimer = 0f,
            sceneIntroTimer = 3f,
            weather = next.weather,
            textureTheme = next.textureTheme
        )
    }

    // ==========================================================
    // ПЕРЕЗАПУСК СЦЕНЫ
    // ==========================================================

    fun restartScene(state: EngineState): EngineState {
        val current = state.currentScene
        val grid = current.grid
        val playerStart = findPlayerStart(grid, current)
        val player = PlayerState(
            x = playerStart.first, y = playerStart.second,
            hp = current.playerHp, maxHp = current.playerHp,
            weapon = WeaponType.fromName(current.playerWeapon),
            sprite = current.playerSprite,
            color = current.playerColor
        )
        return state.copy(
            grid = grid,
            player = player,
            enemies = buildEnemies(current, grid),
            bosses = buildBosses(current, grid),
            bullets = emptyList(),
            gates = buildGates(current, grid),
            items = buildItems(current, grid),
            interactiveItems = buildInteractiveItems(current, grid),
            traps = buildTraps(current, grid),
            movableBlocks = buildMovableBlocks(current, grid),
            zones = buildZones(current, grid),
            spawners = buildSpawners(current, grid),
            decorations = buildDecorations(current, grid),
            triggers = buildTriggers(current, grid),
            particles = emptyList(),
            floatingTexts = buildIntroTexts(current),
            status = GameStatus.PLAYING,
            sceneTimer = 0f,
            sceneIntroTimer = 3f
        )
    }
}