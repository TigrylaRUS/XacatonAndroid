package com.example.engine

import com.example.engine.model.CellType
import com.example.engine.model.Direction
import com.example.engine.model.GateState
import com.example.engine.model.MovableBlockState

object GamePhysics {

    // ==========================================================
    // МИРОВЫЕ РАЗМЕРЫ (фиксированные, 20×15 клеток по 40px)
    // ==========================================================

    const val CELL_SIZE = 40f
    const val GRID_COLS = 20
    const val GRID_ROWS = 15
    const val WORLD_WIDTH = GRID_COLS * CELL_SIZE   // 800
    const val WORLD_HEIGHT = GRID_ROWS * CELL_SIZE  // 600

    // ==========================================================
    // ЧТЕНИЕ КЛЕТОК
    // ==========================================================

    fun cellAt(grid: List<String>, col: Int, row: Int): CellType {
        if (row !in grid.indices) return CellType.STEEL
        val line = grid[row]
        if (col !in line.indices) return CellType.STEEL
        return when (line[col]) {
            'S' -> CellType.STEEL
            'B' -> CellType.BRICK
            'W' -> CellType.WATER
            'F' -> CellType.BASE
            'E' -> CellType.SPAWN
            'G' -> CellType.GATE
            'K' -> CellType.KEY
            'H' -> CellType.HEALTH
            'C' -> CellType.COIN
            'P' -> CellType.EMPTY
            else -> CellType.EMPTY
        }
    }

    // ==========================================================
    // БЛОКИРОВКА
    // ==========================================================

    /** Блокирует ли клетка движение персонажа */
    fun isBlockingMovement(cell: CellType): Boolean = when (cell) {
        CellType.BRICK, CellType.STEEL, CellType.WATER, CellType.BASE, CellType.GATE -> true
        else -> false
    }

    /** Блокирует ли клетка полёт пули (вода — нет, ворота — да, если закрыты) */
    fun isBlockingBullet(cell: CellType, gates: List<GateState>, col: Int, row: Int): Boolean = when (cell) {
        CellType.BRICK, CellType.STEEL -> true
        CellType.GATE -> {
            // Ворота блокируют пулю, только если закрыты
            val gate = gates.find { gate ->
                val gCol = (gate.x / CELL_SIZE).toInt()
                val gRow = (gate.y / CELL_SIZE).toInt()
                gCol <= col && col < gCol + (gate.width / CELL_SIZE).toInt() &&
                        gRow <= row && row < gRow + (gate.height / CELL_SIZE).toInt()
            }
            gate != null && !gate.isOpen
        }
        else -> false
    }

    // ==========================================================
    // AABB
    // ==========================================================

    fun aabb(
        x1: Float, y1: Float, w1: Float, h1: Float,
        x2: Float, y2: Float, w2: Float, h2: Float
    ): Boolean = x1 < x2 + w2 && x1 + w1 > x2 && y1 < y2 + h2 && y1 + h1 > y2

    // ==========================================================
    // КОЛЛИЗИИ С СЕТКОЙ (с учётом ворот и движущихся блоков)
    // ==========================================================

    fun collidesWithGridMovement(
        x: Float, y: Float, w: Float, h: Float,
        grid: List<String>,
        gates: List<GateState>,
        movableBlocks: List<MovableBlockState>
    ): Boolean {
        val leftCol = (x / CELL_SIZE).toInt().coerceAtLeast(0)
        val rightCol = ((x + w - 0.01f) / CELL_SIZE).toInt()
        val topRow = (y / CELL_SIZE).toInt().coerceAtLeast(0)
        val bottomRow = ((y + h - 0.01f) / CELL_SIZE).toInt()

        // 1. Коллизии с клетками сетки
        for (row in topRow..bottomRow) {
            for (col in leftCol..rightCol) {
                val cell = cellAt(grid, col, row)
                if (cell == CellType.GATE) {
                    // Ворота блокируют, если закрыты
                    val gate = findGateAt(gates, col, row)
                    if (gate != null && !gate.isOpen) return true
                } else if (isBlockingMovement(cell)) {
                    return true
                }
            }
        }

        // 2. Коллизии с движущимися блоками
        movableBlocks.forEach { block ->
            if (aabb(x, y, w, h, block.x, block.y, block.width, block.height)) {
                return true
            }
        }

        return false
    }

    // ==========================================================
    // КОЛЛИЗИИ ПУЛИ С СЕТКОЙ
    // ==========================================================

    fun collidesWithGridBullet(
        x: Float, y: Float, w: Float, h: Float,
        grid: List<String>,
        gates: List<GateState>
    ): Boolean {
        val leftCol = (x / CELL_SIZE).toInt().coerceAtLeast(0)
        val rightCol = ((x + w - 0.01f) / CELL_SIZE).toInt()
        val topRow = (y / CELL_SIZE).toInt().coerceAtLeast(0)
        val bottomRow = ((y + h - 0.01f) / CELL_SIZE).toInt()

        for (row in topRow..bottomRow) {
            for (col in leftCol..rightCol) {
                val cell = cellAt(grid, col, row)
                if (isBlockingBullet(cell, gates, col, row)) return true
            }
        }
        return false
    }

    // ==========================================================
    // ПОИСК ВОРОТ ПО КЛЕТКЕ
    // ==========================================================

    fun findGateAt(gates: List<GateState>, col: Int, row: Int): GateState? {
        return gates.find { gate ->
            val gCol = (gate.x / CELL_SIZE).toInt()
            val gRow = (gate.y / CELL_SIZE).toInt()
            val gW = (gate.width / CELL_SIZE).toInt().coerceAtLeast(1)
            val gH = (gate.height / CELL_SIZE).toInt().coerceAtLeast(1)
            col in gCol until (gCol + gW) && row in gRow until (gRow + gH)
        }
    }

    // ==========================================================
    // НАПРАВЛЕНИЯ СТРЕЛЬБЫ (8 направлений)
    // ==========================================================

    /** Вектор направления (нормализованный) */
    fun directionVector(dir: Direction): Pair<Float, Float> = dir.dx to dir.dy

    /** Угол в градусах (для отрисовки) */
    fun directionAngle(dir: Direction): Float = when (dir) {
        Direction.RIGHT -> 0f
        Direction.UP_RIGHT -> -45f
        Direction.UP -> -90f
        Direction.UP_LEFT -> -135f
        Direction.LEFT -> 180f
        Direction.DOWN_LEFT -> 135f
        Direction.DOWN -> 90f
        Direction.DOWN_RIGHT -> 45f
    }

    // ==========================================================
    // КООРДИНАТЫ
    // ==========================================================

    fun colOf(x: Float): Int = (x / CELL_SIZE).toInt().coerceIn(0, GRID_COLS - 1)
    fun rowOf(y: Float): Int = (y / CELL_SIZE).toInt().coerceIn(0, GRID_ROWS - 1)

    fun cellCenter(col: Int, row: Int): Pair<Float, Float> =
        (col * CELL_SIZE + CELL_SIZE / 2f) to (row * CELL_SIZE + CELL_SIZE / 2f)

    // ==========================================================
    // МАСШТАБИРОВАНИЕ ПОД ЭКРАН
    // ==========================================================

    /**
     * Возвращает масштаб, чтобы мир 800×600 вписался в экран (viewportW × viewportH).
     * Итоговый масштаб — min(viewportW / WORLD_WIDTH, viewportH / WORLD_HEIGHT).
     */
    fun fitScale(viewportW: Float, viewportH: Float): Float {
        if (viewportW <= 0f || viewportH <= 0f) return 1f
        return minOf(viewportW / WORLD_WIDTH, viewportH / WORLD_HEIGHT)
    }

    /**
     * Смещение (offsetX, offsetY) для центрирования мира в viewport.
     */
    fun fitOffset(viewportW: Float, viewportH: Float, scale: Float): Pair<Float, Float> {
        val scaledW = WORLD_WIDTH * scale
        val scaledH = WORLD_HEIGHT * scale
        return ((viewportW - scaledW) / 2f) to ((viewportH - scaledH) / 2f)
    }

    // ==========================================================
    // ЛОВУШКИ / ЗОНЫ
    // ==========================================================

    /** Проверяет, попал ли персонаж в ловушку */
    fun isInTrap(
        px: Float, py: Float, pw: Float, ph: Float,
        trapX: Float, trapY: Float, trapW: Float, trapH: Float
    ): Boolean = aabb(px, py, pw, ph, trapX, trapY, trapW, trapH)

    /** Проверяет, попал ли персонаж в зону */
    fun isInZone(
        px: Float, py: Float, pw: Float, ph: Float,
        zoneX: Float, zoneY: Float, zoneW: Float, zoneH: Float
    ): Boolean = aabb(px, py, pw, ph, zoneX, zoneY, zoneW, zoneH)

    // ==========================================================
    // УГОЛ ПУЛИ
    // ==========================================================

    /** Вычисляет скорость пули из направления и базовой скорости */
    fun bulletVelocity(dir: Direction, speed: Float): Pair<Float, Float> {
        return (dir.dx * speed) to (dir.dy * speed)
    }

    /** Нормализует вектор */
    fun normalize(dx: Float, dy: Float): Pair<Float, Float> {
        val len = kotlin.math.sqrt(dx * dx + dy * dy)
        if (len == 0f) return 0f to 0f
        return (dx / len) to (dy / len)
    }

    // ==========================================================
    // ДВИЖЕНИЕ С УЧЁТОМ СКОРОСТИ И ГРАНИЦ
    // ==========================================================

    fun clampX(x: Float, width: Float): Float =
        x.coerceIn(0f, WORLD_WIDTH - width)

    fun clampY(y: Float, height: Float): Float =
        y.coerceIn(0f, WORLD_HEIGHT - height)
}