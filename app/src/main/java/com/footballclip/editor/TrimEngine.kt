package com.footballclip.editor

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

/**
 * Membungkus androidx.media3.transformer.Transformer untuk keperluan
 * memotong (trim) sebuah video ke rentang waktu tertentu.
 *
 * Ke depan, fungsi ini bisa dikembangkan untuk:
 * - Menggabungkan beberapa EditedMediaItem dalam satu EditedMediaItemSequence
 *   (highlight reel dari beberapa klip)
 * - Menambahkan efek kecepatan (slow-motion) lewat Effects/SpeedProvider
 * - Menambahkan overlay teks (misal skor atau nama pemain) lewat OverlayEffect
 */
object TrimEngine {

    fun trim(
        context: Context,
        inputUri: Uri,
        startMs: Long,
        endMs: Long,
        onSuccess: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val outputFile = File(
            context.getExternalFilesDir(null),
            "clip_${System.currentTimeMillis()}.mp4"
        )

        val clippingConfig = MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs(startMs)
            .setEndPositionMs(endMs)
            .build()

        val mediaItem = MediaItem.Builder()
            .setUri(inputUri)
            .setClippingConfiguration(clippingConfig)
            .build()

        val editedMediaItem = EditedMediaItem.Builder(mediaItem).build()

        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(
                    composition: Composition,
                    exportResult: ExportResult
                ) {
                    Handler(Looper.getMainLooper()).post {
                        onSuccess(outputFile.absolutePath)
                    }
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    Handler(Looper.getMainLooper()).post {
                        onError(exportException)
                    }
                }
            })
            .build()

        transformer.start(editedMediaItem, outputFile.absolutePath)
    }
}
