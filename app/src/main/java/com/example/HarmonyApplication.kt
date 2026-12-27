package com.example

import android.app.Application
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.AppContainer

class HarmonyApplication : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    /**
     * Memory- and GPU-tuned ImageLoader specifically calibrated for mid-range
     * MediaTek Helio G99 hardware on Android 14 (reduces GC churn and frame drops).
     */
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.18) // Cap cleanly to physical RAM without over-allocating
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("artwork_disk_cache"))
                    .maxSizeBytes(48L * 1024L * 1024L) // 48 MB capped disk cache
                    .build()
            }
            .bitmapConfig(Bitmap.Config.RGB_565) // Halves decoded album art memory bandwidth
            .allowHardware(true)
            .crossfade(140)
            .respectCacheHeaders(false)
            .build()
    }
}
