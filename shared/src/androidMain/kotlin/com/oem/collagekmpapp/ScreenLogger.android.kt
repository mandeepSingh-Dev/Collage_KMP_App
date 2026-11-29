package com.oem.collagekmpapp

import android.util.Log

actual fun logScreen(tag: String, fileName: String) {
    Log.d(tag, "Screen Opened: $fileName")
    println("[$tag] Screen Opened: $fileName")
}
