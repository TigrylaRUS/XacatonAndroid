package com.example.feature.game.engine

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object TextureLoader {

    private val cache = mutableMapOf<String, ImageBitmap>()

    /**
     * Асинхронно загружает картинку по URL и возвращает ImageBitmap.
     * Если картинка уже в кэше — возвращает сразу.
     */
    suspend fun loadTexture(context: Context, url: String?): ImageBitmap? {
        if (url.isNullOrBlank()) return null
        cache[url]?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .allowHardware(false) // Важно для Canvas
                    .build()
                val result = context.imageLoader.execute(request)
                if (result is SuccessResult) {
                    val bitmap: Bitmap = result.drawable.toBitmap()
                    val imageBitmap = bitmap.asImageBitmap()
                    cache[url] = imageBitmap
                    imageBitmap
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * Загружает все текстуры для игры: фон, героя, монету.
     * Вызывается один раз при старте игры.
     */
    suspend fun preloadGameTextures(
        context: Context,
        heroUrl: String?,
        bgUrl: String?,
        coinUrl: String?
    ) {
        loadTexture(context, heroUrl)
        loadTexture(context, bgUrl)
        loadTexture(context, coinUrl)
    }

    /**
     * Синхронно достаёт картинку из кэша (для DrawScope).
     */
    fun getCached(url: String?): ImageBitmap? {
        if (url.isNullOrBlank()) return null
        return cache[url]
    }

    /**
     * Сбрасывает кэш (например, при смене игры).
     */
    fun clear() {
        cache.clear()
    }
}