package com.oem.collagekmpapp

// androidMain

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * A FileProvider of our own (its own class and authority), so it can never clash in the manifest
 * merger with any FileProvider the app or a library already declares.
 * Declared in AndroidManifest.xml with authority "${applicationId}.shareprovider".
 */
class ShareFileProvider : FileProvider()

/**
 * Writes rendered images to cacheDir/shared_images and hands out FileProvider content:// URIs,
 * which social apps (Instagram, WhatsApp, Facebook, ...) can read once FLAG_GRANT_READ_URI_PERMISSION is set.
 */
object ShareImageCache {
    private const val DIR = "shared_images"
    private const val MAX_AGE_MS = 60 * 60 * 1000L // old share files are removed after 1 hour

    fun authority(context: Context): String = "${context.packageName}.shareprovider"

    private fun dir(context: Context): File = File(context.cacheDir, DIR).apply { mkdirs() }

    /** Saves [bitmap] to the share cache, records the URI in [ShareExportMode.lastSharedUri] and returns it. */
    fun save(
        context: Context,
        bitmap: Bitmap,
        compress: Bitmap.CompressFormat,
        quality: Int,
        ext: String,
        prefix: String
    ): Uri? = try {
        val folder = dir(context)
        cleanup(folder)
        val file = File(folder, "${prefix}_${System.currentTimeMillis()}.$ext")
        FileOutputStream(file).use { out ->
            bitmap.compress(compress, quality, out)
            out.flush()
        }
        val uri = FileProvider.getUriForFile(context, authority(context), file)
        ShareExportMode.lastSharedUri = uri.toString()
        uri
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }

    /**
     * Turns whatever string the UI has into a URI another app can read:
     *  - content:// (MediaStore / our FileProvider) -> used as is
     *  - file:// or an absolute path -> FileProvider URI (copied into the share cache if needed)
     *  - anything else -> Uri.parse(raw), same as the old behaviour
     */
    fun toShareableUri(context: Context, raw: String): Uri? {
        if (raw.isBlank()) return null
        if (raw.startsWith("content://")) return Uri.parse(raw)
        val path = when {
            raw.startsWith("file://") -> Uri.parse(raw).path
            raw.startsWith("/") -> raw
            else -> null
        }
        val file = path?.let { File(it) }?.takeIf { it.exists() && it.isFile } ?: return Uri.parse(raw)
        return try {
            FileProvider.getUriForFile(context, authority(context), file)
        } catch (_: IllegalArgumentException) {
            // outside the cache folder -> copy it in
            try {
                val copy = File(dir(context), "Share_${System.currentTimeMillis()}_${file.name}")
                file.copyTo(copy, overwrite = true)
                FileProvider.getUriForFile(context, authority(context), copy)
            } catch (e: Exception) {
                e.printStackTrace()
                Uri.parse(raw)
            }
        }
    }

    private fun cleanup(folder: File) {
        val now = System.currentTimeMillis()
        folder.listFiles()?.forEach { f ->
            if (now - f.lastModified() > MAX_AGE_MS) runCatching { f.delete() }
        }
    }
}