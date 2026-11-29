package com.oem.collagekmpapp

actual fun logScreen(tag: String, fileName: String) {
    println("[$tag] Screen Opened: $fileName")
}
