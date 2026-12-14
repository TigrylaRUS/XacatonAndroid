package com.example.feature.game.engine

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.engine.GamePhysics
import com.example.engine.model.*
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

object GameRenderer {

    // ==========================================================
    // ПАЛИТРЫ ПО ТЕМЕ
    // ==========================================================

    data class ThemePalette(
        val floor: Color,
        val brick: Color,
        val brickEdge: Color,
        val steel: Color,
        val steelLight: Color,
        val water: Color,
        val waterWave: Color,
        val accent: Color
    )

    private fun palette(theme: String): ThemePalette = when (theme.lowercase()) {
        "medieval" -> ThemePalette(
            floor = Color(0xFF1A1A2E),
            brick = Color(0xFF7B3F00),
            brickEdge = Color(0xFF4A2500),
            steel = Color(0xFF5C5C5C),
            steelLight = Color(0xFF8B8B8B),
            water = Color(0xFF1E4A8A),
            waterWave = Color(0xFF60A5FA),
            accent = Color(0xFFF9C74F)
        )
        "space" -> ThemePalette(
            floor = Color(0xFF0A0A1A),
            brick = Color(0xFF3A1F5C),
            brickEdge = Color(0xFF1F0F3C),
            steel = Color(0xFF2E3A4E),
            steelLight = Color(0xFF4A5E7E),
            water = Color(0xFF1E3A8A),
            waterWave = Color(0xFF8B5CF6),
            accent = Color(0xFF00F5D4)
        )
        "forest" -> ThemePalette(
            floor = Color(0xFF0F1A0F),
            brick = Color(0xFF5C4033),
            brickEdge = Color(0xFF3A2818),
            steel = Color(0xFF6C757D),
            steelLight = Color(0xFF8B9198),
            water = Color(0xFF1E3A8A),
            waterWave = Color(0xFF60A5FA),
            accent = Color(0xFF4CAF50)
        )
        "underwater" -> ThemePalette(
            floor = Color(0xFF0A1A2A),
            brick = Color(0xFF1E6F7A),
            brickEdge = Color(0xFF0F4A52),
            steel = Color(0xFF4A6E7E),
            steelLight = Color(0xFF7AA0B0),
            water = Color(0xFF0F4A7A),
            waterWave = Color(0xFF60A5FA),
            accent = Color(0xFF00F5D4)
        )
        "desert" -> ThemePalette(
            floor = Color(0xFF1A140A),
            brick = Color(0xFFC2A060),
            brickEdge = Color(0xFF8A6F3A),
            steel = Color(0xFF8B7355),
            steelLight = Color(0xFFBBA080),
            water = Color(0xFF1E4A8A),
            waterWave = Color(0xFF60A5FA),
            accent = Color(0xFFFFD166)
        )
        // city (по умолчанию)
        else -> ThemePalette(
            floor = Color(0xFF0F0F1A),
            brick = Color(0xFF8B4513),
            brickEdge = Color(0xFF3E1F0A),
            steel = Color(0xFF6C757D),
            steelLight = Color(0xFF8B9198),
            water = Color(0xFF1E3A8A),
            waterWave = Color(0xFF60A5FA),
            accent = Color(0xFFF9C74F)
        )
    }

    // ==========================================================
    // ГЛАВНАЯ ФУНКЦИЯ
    // ==========================================================

    fun DrawScope.drawGame(state: EngineState) {
        val pal = palette(state.textureTheme)

        // Масштабирование мира 800×600 под Canvas
        val scale = GamePhysics.fitScale(size.width, size.height)
        val (offsetX, offsetY) = GamePhysics.fitOffset(size.width, size.height, scale)

        drawRect(pal.floor)

        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawGrid(state.grid, pal)
            state.zones.forEach { if (it.isActive) drawZone(it) }
            state.decorations.forEach { drawDecoration(it) }
            state.traps.forEach { if (it.isActive) drawTrap(it) }
            state.items.forEach { if (!it.isPickedUp) drawItem(it) }
            state.interactiveItems.forEach { drawInteractiveItem(it) }
            state.gates.forEach { drawGate(it) }
            state.movableBlocks.forEach { drawMovableBlock(it) }

            state.enemies.forEach { if (it.isAlive) drawEnemy(it) }
            state.bosses.forEach { if (it.isAlive) drawBoss(it) }

            drawPlayer(state.player)

            state.bullets.forEach { if (it.isAlive) drawBullet(it) }
            if (state.player.isMeleeAttacking) drawMeleeArc(state.player)

            state.particles.forEach { drawParticle(it) }
            state.floatingTexts.forEach { drawFloatingText(it) }
        }

        drawWeather(state.weather)

        val aliveBoss = state.bosses.firstOrNull { it.isAlive }
        if (aliveBoss != null) drawBossBar(aliveBoss)
    }

    // ==========================================================
    // СЕТКА
    // ==========================================================

    private fun DrawScope.drawGrid(grid: List<String>, pal: ThemePalette) {
        val cellSize = GamePhysics.CELL_SIZE
        for (row in grid.indices) {
            val line = grid[row]
            for (col in line.indices) {
                val x = col * cellSize
                val y = row * cellSize
                when (line[col]) {
                    'S' -> drawSteel(x, y, cellSize, pal)
                    'B' -> drawBrick(x, y, cellSize, pal)
                    'W' -> drawWater(x, y, cellSize, pal)
                    'F' -> drawBase(x, y, cellSize)
                }
            }
        }
    }

    private fun DrawScope.drawBrick(x: Float, y: Float, size: Float, pal: ThemePalette) {
        drawRect(pal.brick, Offset(x, y), Size(size, size))
        val brickW = size / 2f
        val brickH = size / 4f
        for (row in 0 until 4) {
            for (col in 0 until 2) {
                val bx = x + col * brickW + (if (row % 2 == 0) 0f else brickW / 2f)
                val by = y + row * brickH
                val drawX = if (bx + brickW > x + size) bx - brickW else bx
                drawRect(pal.brickLighten(0.15f), Offset(drawX + 1f, by + 1f), Size(brickW - 2f, brickH - 2f))
            }
        }
        drawRect(pal.brickEdge, Offset(x, y), Size(size, size), style = Stroke(width = 2f))
    }

    private fun ThemePalette.brickLighten(f: Float): Color = Color(
        red = (brick.red + f).coerceIn(0f, 1f),
        green = (brick.green + f).coerceIn(0f, 1f),
        blue = (brick.blue + f).coerceIn(0f, 1f),
        alpha = 1f
    )

    private fun DrawScope.drawSteel(x: Float, y: Float, size: Float, pal: ThemePalette) {
        drawRect(pal.steel, Offset(x, y), Size(size, size))
        drawRect(pal.steelLight, Offset(x + 4f, y + 4f), Size(size - 8f, size - 8f))
        val dark = Color.Black.copy(alpha = 0.5f)
        drawLine(dark, Offset(x + size / 2f, y + 6f), Offset(x + size / 2f, y + size - 6f), strokeWidth = 3f)
        drawLine(dark, Offset(x + 6f, y + size / 2f), Offset(x + size - 6f, y + size / 2f), strokeWidth = 3f)
        val rivet = Color.White.copy(alpha = 0.5f)
        drawCircle(rivet, 3f, Offset(x + 8f, y + 8f))
        drawCircle(rivet, 3f, Offset(x + size - 8f, y + 8f))
        drawCircle(rivet, 3f, Offset(x + 8f, y + size - 8f))
        drawCircle(rivet, 3f, Offset(x + size - 8f, y + size - 8f))
        drawRect(Color.Black.copy(alpha = 0.6f), Offset(x, y), Size(size, size), style = Stroke(width = 2f))
    }

    private fun DrawScope.drawWater(x: Float, y: Float, size: Float, pal: ThemePalette) {
        drawRect(pal.water, Offset(x, y), Size(size, size))
        val waveLen = size / 4f
        val amp = 4f
        val path = Path().apply {
            moveTo(x, y + size / 2f)
            for (i in 0..8) {
                val px = x + i * waveLen
                val py = y + size / 2f + sin(i * 1.5f) * amp
                lineTo(px, py)
            }
        }
        drawPath(path, pal.waterWave, style = Stroke(width = 2f))
        val path2 = Path().apply {
            moveTo(x, y + size * 0.75f)
            for (i in 0..8) {
                val px = x + i * waveLen
                val py = y + size * 0.75f + cos(i * 1.5f) * amp
                lineTo(px, py)
            }
        }
        drawPath(path2, pal.waterWave.copy(alpha = 0.7f), style = Stroke(width = 2f))
        drawRect(Color.Black.copy(alpha = 0.4f), Offset(x, y), Size(size, size), style = Stroke(width = 2f))
    }

    private fun DrawScope.drawBase(x: Float, y: Float, size: Float) {
        drawRect(Color(0xFF1A1A2E), Offset(x, y), Size(size, size))
        val poleX = x + size / 2f
        drawLine(Color(0xFFD4D4D4), Offset(poleX, y + 6f), Offset(poleX, y + size - 6f), strokeWidth = 3f)
        val flagPath = Path().apply {
            moveTo(poleX, y + 8f)
            lineTo(poleX + size * 0.4f, y + 14f)
            lineTo(poleX, y + 20f)
            close()
        }
        drawPath(flagPath, Color(0xFFEF476F))
        drawRoundRect(Color(0xFFF9C74F), Offset(x + 6f, y + size - 14f), Size(size - 12f, 8f), CornerRadius(3f))
    }

    // ==========================================================
    // ИГРОК (РАЗНЫЕ СПРАЙТЫ)
    // ==========================================================

    private fun DrawScope.drawPlayer(player: PlayerState) {
        val x = player.x
        val y = player.y
        val w = PlayerState.WIDTH
        val h = PlayerState.HEIGHT
        val alpha = if (player.invulnerableTimer > 0f && (player.invulnerableTimer * 20f).toInt() % 2 == 0) 0.4f else 1f
        val baseColor = parseColor(player.color) ?: Color(0xFF2E86AB)

        // Тело (общее для всех спрайтов)
        drawRoundRect(baseColor.copy(alpha = alpha), Offset(x, y + h * 0.3f), Size(w, h * 0.7f), CornerRadius(6f))

        // Голова
        val headColor = when (player.sprite) {
            "cat" -> Color(0xFFF4A261)
            "robot" -> Color(0xFFC0C0C0)
            "knight" -> Color(0xFFD4D4D4)
            "ninja" -> Color(0xFF2D2D2D)
            "wizard" -> Color(0xFFF4D35E)
            "alien" -> Color(0xFF06D6A0)
            "pirate" -> Color(0xFFF4D35E)
            else -> Color(0xFFF4D35E)
        }
        drawCircle(headColor.copy(alpha = alpha), w * 0.3f, Offset(x + w / 2f, y + h * 0.2f))

        // Специфика спрайта
        when (player.sprite) {
            "cat" -> {
                // Ушки
                val earPath1 = Path().apply {
                    moveTo(x + w * 0.25f, y + h * 0.05f)
                    lineTo(x + w * 0.35f, y - h * 0.15f)
                    lineTo(x + w * 0.45f, y + h * 0.05f)
                    close()
                }
                val earPath2 = Path().apply {
                    moveTo(x + w * 0.55f, y + h * 0.05f)
                    lineTo(x + w * 0.65f, y - h * 0.15f)
                    lineTo(x + w * 0.75f, y + h * 0.05f)
                    close()
                }
                drawPath(earPath1, headColor.copy(alpha = alpha))
                drawPath(earPath2, headColor.copy(alpha = alpha))
                // Хвост
                drawLine(headColor.copy(alpha = alpha), Offset(x + w, y + h * 0.6f), Offset(x + w * 1.3f, y + h * 0.3f), strokeWidth = 4f)
            }
            "robot" -> {
                // Антенна
                drawLine(Color(0xFFC0C0C0), Offset(x + w / 2f, y + h * 0.05f), Offset(x + w / 2f, y - h * 0.2f), strokeWidth = 2f)
                drawCircle(Color(0xFFEF476F), 3f, Offset(x + w / 2f, y - h * 0.2f))
            }
            "knight" -> {
                // Шлем (визор)
                drawRect(Color(0xFF2D2D2D), Offset(x + w * 0.3f, y + h * 0.15f), Size(w * 0.4f, h * 0.12f))
            }
            "ninja" -> {
                // Маска (полоса)
                drawRect(Color(0xFFEF476F), Offset(x + w * 0.2f, y + h * 0.15f), Size(w * 0.6f, h * 0.1f))
            }
            "wizard" -> {
                // Колпак
                val hat = Path().apply {
                    moveTo(x + w * 0.2f, y + h * 0.1f)
                    lineTo(x + w * 0.5f, y - h * 0.3f)
                    lineTo(x + w * 0.8f, y + h * 0.1f)
                    close()
                }
                drawPath(hat, Color(0xFF6A4C93))
            }
            "alien" -> {
                // Большие глаза
                drawCircle(Color.White, 5f, Offset(x + w * 0.35f, y + h * 0.18f))
                drawCircle(Color.White, 5f, Offset(x + w * 0.65f, y + h * 0.18f))
            }
            "pirate" -> {
                // Треуголка
                val hat = Path().apply {
                    moveTo(x + w * 0.1f, y + h * 0.1f)
                    lineTo(x + w * 0.5f, y - h * 0.15f)
                    lineTo(x + w * 0.9f, y + h * 0.1f)
                    close()
                }
                drawPath(hat, Color(0xFF2D2D2D))
                // Глаз-повязка
                drawRect(Color.Black, Offset(x + w * 0.6f, y + h * 0.15f), Size(w * 0.2f, h * 0.08f))
            }
        }

        // Обычные глаза (для всех, кроме alien)
        if (player.sprite != "alien") {
            val eyeDx = player.facing.dx * 3f
            val eyeDy = player.facing.dy * 2f
            drawCircle(Color.Black, 2f, Offset(x + w / 2f - 3f + eyeDx, y + h * 0.18f + eyeDy))
            drawCircle(Color.Black, 2f, Offset(x + w / 2f + 3f + eyeDx, y + h * 0.18f + eyeDy))
        }

        drawPlayerWeapon(player, alpha)
        drawHpBar(x, y - 10f, w, player.hp, player.maxHp, Color(0xFF06D6A0))

        if (player.armor > 0) {
            drawRoundRect(Color(0xFF00B4D8), Offset(x - 2f, y - 2f), Size(w + 4f, h + 4f), CornerRadius(8f), style = Stroke(width = 2f))
        }
    }

    private fun DrawScope.drawPlayerWeapon(player: PlayerState, alpha: Float) {
        val x = player.x
        val y = player.y
        val w = PlayerState.WIDTH
        val h = PlayerState.HEIGHT
        val angle = GamePhysics.directionAngle(player.facing)
        val centerX = x + w / 2f
        val centerY = y + h * 0.6f
        withTransform({
            translate(left = centerX, top = centerY)
            rotate(degrees = angle, pivot = Offset.Zero)
        }) {
            when (player.weapon) {
                WeaponType.PISTOL -> drawRoundRect(Color(0xFF4A4F55).copy(alpha = alpha), Offset(w * 0.3f, -3f), Size(w * 0.5f, 6f), CornerRadius(2f))
                WeaponType.LASER -> {
                    drawRoundRect(Color(0xFF00B4D8).copy(alpha = alpha), Offset(w * 0.3f, -3f), Size(w * 0.7f, 6f), CornerRadius(2f))
                    drawCircle(Color(0xFFEF476F).copy(alpha = alpha), 3f, Offset(w * 1.0f, 0f))
                }
                WeaponType.MELEE -> {
                    drawLine(Color(0xFFD4D4D4).copy(alpha = alpha), Offset(w * 0.3f, 0f), Offset(w * 1.3f, 0f), strokeWidth = 4f)
                    drawCircle(Color(0xFFF9C74F).copy(alpha = alpha), 3f, Offset(w * 0.3f, 0f))
                }
                WeaponType.SHOTGUN -> {
                    drawRoundRect(Color(0xFF8B4513).copy(alpha = alpha), Offset(w * 0.3f, -4f), Size(w * 0.7f, 8f), CornerRadius(2f))
                    drawLine(Color(0xFF4A4F55), Offset(w * 0.9f, -4f), Offset(w * 1.1f, -4f), strokeWidth = 2f)
                    drawLine(Color(0xFF4A4F55), Offset(w * 0.9f, 0f), Offset(w * 1.1f, 0f), strokeWidth = 2f)
                    drawLine(Color(0xFF4A4F55), Offset(w * 0.9f, 4f), Offset(w * 1.1f, 4f), strokeWidth = 2f)
                }
            }
        }
    }

    // ==========================================================
    // ИНТЕРАКТИВНЫЕ ПРЕДМЕТЫ
    // ==========================================================

    private fun DrawScope.drawInteractiveItem(item: InteractiveItemState) {
        val color = parseColor(item.color) ?: Color(0xFFF9C74F)
        val half = InteractiveItemState.SIZE / 2f
        val x = item.x
        val y = item.y

        if (item.isUsed && item.oneTime) {
            // Использованный предмет — полупрозрачный
            drawCircle(Color.Gray.copy(alpha = 0.3f), half * 0.6f, Offset(x, y))
            return
        }

        when (item.type) {
            "chest" -> {
                // Сундук
                drawRoundRect(Color(0xFF8B4513), Offset(x - half, y - half * 0.5f), Size(half * 2f, half), CornerRadius(4f))
                drawRoundRect(Color(0xFFA0522D), Offset(x - half, y - half), Size(half * 2f, half * 0.6f), CornerRadius(4f))
                drawRect(Color(0xFFF9C74F), Offset(x - 4f, y - 4f), Size(8f, 8f))
            }
            "lever" -> {
                // Рычаг
                drawRect(Color(0xFF5C4033), Offset(x - 4f, y), Size(8f, 16f))
                drawLine(Color(0xFFD4D4D4), Offset(x, y), Offset(x + 10f, y - 15f), strokeWidth = 4f)
                drawCircle(Color(0xFFEF476F), 5f, Offset(x + 10f, y - 15f))
            }
            "button" -> {
                // Кнопка
                drawCircle(Color(0xFF6C757D), half * 0.8f, Offset(x, y))
                drawCircle(Color(0xFFEF476F), half * 0.5f, Offset(x, y))
            }
            "npc" -> {
                // NPC — человекоподобный
                drawRoundRect(Color(0xFF4A90E2), Offset(x - half * 0.5f, y - half * 0.3f), Size(half, half * 1.2f), CornerRadius(4f))
                drawCircle(Color(0xFFF4D35E), half * 0.4f, Offset(x, y - half * 0.5f))
                drawCircle(Color.Black, 2f, Offset(x - 3f, y - half * 0.5f))
                drawCircle(Color.Black, 2f, Offset(x + 3f, y - half * 0.5f))
            }
            "door" -> {
                drawRect(Color(0xFF5C4033), Offset(x - half, y - half), Size(half * 2f, half * 2f))
                drawCircle(Color(0xFFF9C74F), 3f, Offset(x + half * 0.5f, y))
            }
            "altar" -> {
                drawRoundRect(Color(0xFF6A4C93), Offset(x - half, y - half * 0.3f), Size(half * 2f, half), CornerRadius(4f))
                drawCircle(Color(0xFFFFD166), half * 0.5f, Offset(x, y - half * 0.5f))
                drawCircle(Color(0xFFFFFFFF), half * 0.2f, Offset(x, y - half * 0.5f))
            }
            else -> drawCircle(color, half * 0.7f, Offset(x, y))
        }

        // Подсказка «E» над предметом, если игрок близко — можно добавить позже
    }

    // ==========================================================
    // ВРАГ, БОСС, ПУЛИ, ЛОВУШКИ, ЗОНЫ, ДЕКОРАЦИИ
    // ==========================================================

    private fun DrawScope.drawEnemy(enemy: EnemyState) {
        val x = enemy.x
        val y = enemy.y
        val w = EnemyState.WIDTH
        val h = EnemyState.HEIGHT
        val bodyColor = when (enemy.aiType) {
            "patrol" -> Color(0xFFD62828)
            "chaser" -> Color(0xFF9D0208)
            "turret" -> Color(0xFF6C757D)
            "coward" -> Color(0xFF8338EC)
            "ambush" -> Color(0xFF3A0CA3)
            else -> Color(0xFFD62828)
        }
        val finalColor = if (enemy.hitFlash > 0f) Color.White else bodyColor

        drawRoundRect(finalColor, Offset(x, y + h * 0.25f), Size(w, h * 0.75f), CornerRadius(6f))
        drawCircle(finalColor.darken(0.3f), w * 0.28f, Offset(x + w / 2f, y + h * 0.18f))

        val dir = enemy.facing
        val eyeDx = dir.dx * 2f
        val eyeDy = dir.dy * 2f
        drawCircle(Color(0xFFFFD166), 2.5f, Offset(x + w / 2f - 4f + eyeDx, y + h * 0.16f + eyeDy))
        drawCircle(Color(0xFFFFD166), 2.5f, Offset(x + w / 2f + 4f + eyeDx, y + h * 0.16f + eyeDy))
        drawCircle(Color.Black, 1.5f, Offset(x + w / 2f - 4f + eyeDx, y + h * 0.16f + eyeDy))
        drawCircle(Color.Black, 1.5f, Offset(x + w / 2f + 4f + eyeDx, y + h * 0.16f + eyeDy))

        // Оружие
        val angle = GamePhysics.directionAngle(enemy.facing)
        val centerX = x + w / 2f
        val centerY = y + h * 0.6f
        withTransform({
            translate(left = centerX, top = centerY)
            rotate(degrees = angle, pivot = Offset.Zero)
        }) {
            when (enemy.weapon) {
                WeaponType.PISTOL -> drawRoundRect(Color(0xFF4A4F55), Offset(w * 0.3f, -3f), Size(w * 0.5f, 6f), CornerRadius(2f))
                WeaponType.LASER -> drawRoundRect(Color(0xFF00B4D8), Offset(w * 0.3f, -3f), Size(w * 0.7f, 6f), CornerRadius(2f))
                WeaponType.MELEE -> drawLine(Color(0xFFD4D4D4), Offset(w * 0.3f, 0f), Offset(w * 1.2f, 0f), strokeWidth = 3f)
                WeaponType.SHOTGUN -> drawRoundRect(Color(0xFF8B4513), Offset(w * 0.3f, -4f), Size(w * 0.6f, 8f), CornerRadius(2f))
            }
        }

        drawHpBar(x, y - 8f, w, enemy.hp, enemy.maxHp, Color(0xFFEF476F))
        if (enemy.invulnerable) {
            drawRoundRect(Color(0xFFFFD166), Offset(x - 2f, y - 2f), Size(w + 4f, h + 4f), CornerRadius(8f), style = Stroke(width = 2f))
        }
    }

    private fun DrawScope.drawBoss(boss: BossState) {
        val x = boss.x
        val y = boss.y
        val w = boss.width
        val h = boss.height
        val phaseColor = when (boss.currentPhase) {
            1 -> Color(0xFF8B0000)
            2 -> Color(0xFFD62828)
            3 -> Color(0xFFFF006E)
            else -> Color(0xFF8B0000)
        }
        val color = if (boss.hitFlash > 0f) Color.White else phaseColor
        drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(10f))
        val eyeR = w * 0.1f
        drawCircle(Color(0xFFFFD166), eyeR, Offset(x + w * 0.3f, y + h * 0.3f))
        drawCircle(Color(0xFFFFD166), eyeR, Offset(x + w * 0.7f, y + h * 0.3f))
        drawCircle(Color.Black, eyeR * 0.5f, Offset(x + w * 0.3f, y + h * 0.3f))
        drawCircle(Color.Black, eyeR * 0.5f, Offset(x + w * 0.7f, y + h * 0.3f))
        drawLine(Color.Black, Offset(x + w * 0.3f, y + h * 0.65f), Offset(x + w * 0.7f, y + h * 0.65f), strokeWidth = 3f)
        if (boss.currentPhase >= 3) {
            val crown = Path().apply {
                moveTo(x + w * 0.2f, y)
                lineTo(x + w * 0.3f, y - h * 0.2f)
                lineTo(x + w * 0.4f, y)
                lineTo(x + w * 0.5f, y - h * 0.25f)
                lineTo(x + w * 0.6f, y)
                lineTo(x + w * 0.7f, y - h * 0.2f)
                lineTo(x + w * 0.8f, y)
                close()
            }
            drawPath(crown, Color(0xFFFFD166))
        }
    }

    private fun DrawScope.drawBullet(bullet: BulletState) {
        val cx = bullet.x + BulletState.WIDTH / 2f
        val cy = bullet.y + BulletState.HEIGHT / 2f
        when (bullet.weapon) {
            WeaponType.PISTOL -> {
                drawCircle(Color(0xFFFFD166), 5f, Offset(cx, cy))
                drawCircle(Color.White, 2f, Offset(cx, cy))
            }
            WeaponType.LASER -> {
                val angle = GamePhysics.directionAngle(bullet.direction)
                withTransform({
                    translate(left = cx, top = cy)
                    rotate(degrees = angle, pivot = Offset.Zero)
                }) {
                    drawRoundRect(Color(0xFF00B4D8), Offset(-20f, -3f), Size(40f, 6f), CornerRadius(3f))
                    drawRoundRect(Color.White, Offset(-15f, -1f), Size(30f, 2f), CornerRadius(1f))
                }
            }
            WeaponType.SHOTGUN -> {
                drawCircle(Color(0xFFFFD166), 3f, Offset(cx, cy))
                drawCircle(Color(0xFFFFD166), 3f, Offset(cx - 4f, cy + 4f))
                drawCircle(Color(0xFFFFD166), 3f, Offset(cx + 4f, cy + 4f))
            }
            else -> drawCircle(Color(0xFFFFD166), 4f, Offset(cx, cy))
        }
        if (bullet.ricochetLeft > 0) drawCircle(Color(0xFF06D6A0), 3f, Offset(cx + 6f, cy - 6f))
    }

    private fun DrawScope.drawMeleeArc(player: PlayerState) {
        val cx = player.x + PlayerState.WIDTH / 2f
        val cy = player.y + PlayerState.HEIGHT / 2f
        val radius = 50f
        val angle = GamePhysics.directionAngle(player.facing)
        drawArc(Color(0xFFFFD166).copy(alpha = 0.7f), angle - 45f, 90f, false,
            Offset(cx - radius, cy - radius), Size(radius * 2, radius * 2),
            style = Stroke(width = 6f))
    }

    private fun DrawScope.drawGate(gate: GateState) {
        val color = if (gate.isOpen)
            parseColor(gate.unlockedColor) ?: Color(0xFF06D6A0)
        else
            parseColor(gate.lockedColor) ?: Color(0xFF8B4513)
        if (gate.isOpen) {
            drawRoundRect(color.copy(alpha = 0.3f), Offset(gate.x - gate.width / 2f, gate.y - gate.height / 2f),
                Size(gate.width, gate.height), CornerRadius(4f), style = Stroke(width = 2f))
        } else {
            drawRoundRect(color, Offset(gate.x - gate.width / 2f, gate.y - gate.height / 2f),
                Size(gate.width, gate.height), CornerRadius(4f))
            for (i in 1..3) {
                val ly = gate.y - gate.height / 2f + (gate.height / 4f) * i
                drawLine(Color.Black.copy(alpha = 0.4f), Offset(gate.x - gate.width / 2f, ly),
                    Offset(gate.x + gate.width / 2f, ly), strokeWidth = 2f)
            }
            if (gate.opensWhen == "key") drawCircle(Color(0xFFF9C74F), 4f, Offset(gate.x, gate.y))
        }
    }

    private fun DrawScope.drawItem(item: ItemState) {
        val color = parseColor(item.color) ?: Color(0xFFF9C74F)
        val half = ItemState.SIZE / 2f
        when (item.type) {
            "key" -> {
                drawCircle(color, radius = half * 0.5f, center = Offset(item.x - half * 0.3f, item.y))
                drawLine(color, Offset(item.x, item.y), Offset(item.x + half, item.y), strokeWidth = 4f)
                drawLine(color, Offset(item.x + half * 0.6f, item.y), Offset(item.x + half * 0.6f, item.y + half * 0.5f), strokeWidth = 3f)
            }
            "health" -> {
                drawRoundRect(Color.White, Offset(item.x - half, item.y - half), Size(ItemState.SIZE, ItemState.SIZE), CornerRadius(4f))
                drawLine(Color.Red, Offset(item.x - half * 0.7f, item.y), Offset(item.x + half * 0.7f, item.y), strokeWidth = 3f)
                drawLine(Color.Red, Offset(item.x, item.y - half * 0.7f), Offset(item.x, item.y + half * 0.7f), strokeWidth = 3f)
            }
            "coin" -> {
                drawCircle(color, radius = half * 0.7f, center = Offset(item.x, item.y))
                drawCircle(Color.White, radius = half * 0.3f, center = Offset(item.x, item.y))
            }
            "armor" -> {
                val path = Path().apply {
                    moveTo(item.x, item.y - half)
                    lineTo(item.x + half, item.y - half * 0.5f)
                    lineTo(item.x + half, item.y + half * 0.5f)
                    lineTo(item.x, item.y + half)
                    lineTo(item.x - half, item.y + half * 0.5f)
                    lineTo(item.x - half, item.y - half * 0.5f)
                    close()
                }
                drawPath(path, Color(0xFF00B4D8))
            }
            else -> drawCircle(color, radius = half * 0.6f, center = Offset(item.x, item.y))
        }
    }

    private fun DrawScope.drawTrap(trap: TrapState) {
        val color = parseColor(trap.color) ?: Color(0xFFEF476F)
        val x = trap.x - trap.width / 2f
        val y = trap.y - trap.height / 2f
        when (trap.type) {
            "spike" -> {
                val count = 4
                val step = trap.width / count
                for (i in 0 until count) {
                    val path = Path().apply {
                        moveTo(x + i * step, y + trap.height)
                        lineTo(x + i * step + step / 2f, y)
                        lineTo(x + (i + 1) * step, y + trap.height)
                        close()
                    }
                    drawPath(path, color)
                }
            }
            "fire" -> {
                drawRoundRect(Color(0xFFFF6B35), Offset(x, y + trap.height * 0.3f), Size(trap.width, trap.height * 0.7f), CornerRadius(8f))
                drawCircle(Color(0xFFFFD166), trap.width * 0.3f, Offset(trap.x, y + trap.height * 0.4f))
            }
            "laser" -> {
                drawLine(Color.Red, Offset(x, trap.y), Offset(x + trap.width, trap.y), strokeWidth = 4f)
                drawLine(Color(0xFFFFD166), Offset(x, trap.y), Offset(x + trap.width, trap.y), strokeWidth = 2f)
            }
            "saw" -> {
                drawCircle(color, trap.width / 2f, Offset(trap.x, trap.y))
                drawCircle(Color(0xFFD4D4D4), trap.width / 4f, Offset(trap.x, trap.y))
            }
            "acid" -> drawOval(Color(0xFF06D6A0), Offset(x, y), Size(trap.width, trap.height))
            else -> drawRect(color, Offset(x, y), Size(trap.width, trap.height))
        }
    }

    private fun DrawScope.drawMovableBlock(block: MovableBlockState) {
        val color = parseColor(block.color) ?: Color(0xFF6C757D)
        drawRoundRect(color, Offset(block.x, block.y), Size(block.width, block.height), CornerRadius(4f))
        drawRoundRect(Color.Black.copy(alpha = 0.4f), Offset(block.x, block.y), Size(block.width, block.height), CornerRadius(4f), style = Stroke(width = 2f))
    }

    private fun DrawScope.drawZone(zone: ZoneState) {
        val color = parseColor(zone.color) ?: Color(0xFF9B59B6)
        drawRect(color.copy(alpha = 0.2f), Offset(zone.x, zone.y), Size(zone.width, zone.height))
        drawRect(color.copy(alpha = 0.6f), Offset(zone.x, zone.y), Size(zone.width, zone.height), style = Stroke(width = 2f))
    }

    private fun DrawScope.drawDecoration(dec: DecorationState) {
        val color = parseColor(dec.color) ?: Color(0xFF2E7D32)
        when (dec.type) {
            "tree" -> {
                drawRect(Color(0xFF5C4033), Offset(dec.x - 3f, dec.y - 10f), Size(6f, 20f))
                drawCircle(color, 14f, Offset(dec.x, dec.y - 18f))
            }
            "rock" -> {
                drawCircle(Color(0xFF6C757D), 12f, Offset(dec.x, dec.y))
                drawCircle(Color(0xFF8B9198), 8f, Offset(dec.x - 3f, dec.y - 3f))
            }
            "torch" -> {
                drawRect(Color(0xFF5C4033), Offset(dec.x - 2f, dec.y - 10f), Size(4f, 20f))
                drawCircle(Color(0xFFFFD166), 6f, Offset(dec.x, dec.y - 14f))
                drawCircle(Color(0xFFFF6B35), 3f, Offset(dec.x, dec.y - 14f))
            }
            "flag" -> {
                drawLine(Color(0xFFD4D4D4), Offset(dec.x, dec.y - 15f), Offset(dec.x, dec.y + 15f), strokeWidth = 2f)
                val flagPath = Path().apply {
                    moveTo(dec.x, dec.y - 15f)
                    lineTo(dec.x + 15f, dec.y - 10f)
                    lineTo(dec.x, dec.y - 5f)
                    close()
                }
                drawPath(flagPath, color)
            }
            else -> drawCircle(color, 10f, Offset(dec.x, dec.y))
        }
    }

    // ==========================================================
    // ЧАСТИЦЫ И ВСПЛЫВАЮЩИЙ ТЕКСТ
    // ==========================================================

    private fun DrawScope.drawParticle(p: ParticleState) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawCircle(Color(p.color).copy(alpha = alpha), p.size, Offset(p.x, p.y))
    }

    private fun DrawScope.drawFloatingText(ft: FloatingTextState) {
        val alpha = (ft.life / 3f).coerceIn(0f, 1f)
        // Рисуем через nativeCanvas, потому что drawText в DrawScope требует TextMeasurer
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                color = ft.color.toInt()
                textSize = 20f * ft.scale
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
                this.alpha = (alpha * 255).toInt()
                textAlign = Paint.Align.CENTER
                setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
            }
            canvas.nativeCanvas.drawText(ft.text, ft.x, ft.y, paint)
        }
    }

    // ==========================================================
    // ПОГОДА
    // ==========================================================

    private fun DrawScope.drawWeather(weather: String) {
        when (weather) {
            "rain" -> for (i in 0..30) {
                val x = (i * 73f) % size.width
                val y = ((i * 53f) % size.height)
                drawLine(Color(0xFF60A5FA).copy(alpha = 0.4f), Offset(x, y), Offset(x - 4f, y + 12f), strokeWidth = 1.5f)
            }
            "snow" -> for (i in 0..20) {
                val x = (i * 97f) % size.width
                val y = (i * 61f) % size.height
                drawCircle(Color.White.copy(alpha = 0.6f), 2f, Offset(x, y))
            }
            "fog" -> drawRect(Color.White.copy(alpha = 0.1f))
        }
    }

    // ==========================================================
    // BOSS BAR и HP BAR
    // ==========================================================

    private fun DrawScope.drawBossBar(boss: BossState) {
        val barWidth = size.width * 0.6f
        val barHeight = 16f
        val barX = (size.width - barWidth) / 2f
        val barY = 20f
        drawRect(Color.Black.copy(alpha = 0.6f), Offset(barX, barY), Size(barWidth, barHeight))
        val ratio = boss.hp.toFloat() / boss.maxHp
        drawRect(Color(0xFFEF476F), Offset(barX, barY), Size(barWidth * ratio, barHeight))
        drawRect(Color.White, Offset(barX, barY), Size(barWidth, barHeight), style = Stroke(width = 2f))
    }

    private fun DrawScope.drawHpBar(x: Float, y: Float, width: Float, hp: Int, maxHp: Int, color: Color) {
        val ratio = (hp.toFloat() / maxHp).coerceIn(0f, 1f)
        val barHeight = 5f
        drawRect(Color.Black.copy(alpha = 0.6f), Offset(x, y), Size(width, barHeight))
        drawRect(color, Offset(x, y), Size(width * ratio, barHeight))
        drawRect(Color.Black, Offset(x, y), Size(width, barHeight), style = Stroke(width = 1f))
    }

    // ==========================================================
    // УТИЛИТЫ
    // ==========================================================

    private fun parseColor(hex: String): Color? = try {
        Color(0xFF000000 or hex.replace("#", "").toLong(16))
    } catch (e: Exception) { null }

    private fun Color.darken(f: Float): Color = Color(
        red = (red * (1f - f)).coerceIn(0f, 1f),
        green = (green * (1f - f)).coerceIn(0f, 1f),
        blue = (blue * (1f - f)).coerceIn(0f, 1f),
        alpha = alpha
    )
}