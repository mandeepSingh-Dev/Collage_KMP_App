package com.oem.collagekmpapp

/**
 * commonMain
 *
 * Switch used by the Fast Share buttons of [UnifiedExportScreen].
 *
 * While [active] is true, the exporters render the full edited image exactly like "Save to Gallery"
 * (filters, adjustments, background, stickers, text, doodles, watermark) but write it to a private
 * share cache instead of MediaStore. The cache file is exposed through a FileProvider and its
 * content:// URI is stored in [lastSharedUri].
 *
 * When [active] is false (the default), nothing changes: every exporter saves to the Gallery as before.
 */
object ShareExportMode {
    @kotlin.concurrent.Volatile
    var active: Boolean = false

    /** content:// URI of the last image rendered for sharing (null until a share render finishes). */
    @kotlin.concurrent.Volatile
    var lastSharedUri: String? = null
}