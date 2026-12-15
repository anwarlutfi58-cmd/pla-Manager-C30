package com.arthenica.ffmpegkit

import android.content.Context
import com.arthenica.mobileffmpeg.Config

/**
 * Jembatan FFmpegKitConfig untuk varian 32-bit — HANYA ada di
 * source-set g32. Meniru bentuk FFmpegKit asli (yang dipakai varian
 * g64) untuk pipa bernama FFmpeg: pratinjau editor audio real time
 * mengalirkan PCM lewat pipa ini. Di baliknya MobileFFmpeg 4.4
 * menyediakan padanannya persis (Config.registerNewFFmpegPipe /
 * closeFFmpegPipe).
 */
object FFmpegKitConfig {

    @JvmStatic
    fun registerNewFFmpegPipe(context: Context): String {
        return Config.registerNewFFmpegPipe(context)
    }

    @JvmStatic
    fun closeFFmpegPipe(pipePath: String) {
        try {
            Config.closeFFmpegPipe(pipePath)
        } catch (_: Throwable) {
        }
    }
}
