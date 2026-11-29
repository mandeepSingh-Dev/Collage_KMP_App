package com.oem.collagekmpapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

const val SCREEN_LOG_TAG = "ScreenLogger"

expect fun logScreen(tag: String, fileName: String)

@Composable
fun LogScreenFile(fileName: String) {
    LaunchedEffect(fileName) {
        logScreen(SCREEN_LOG_TAG, fileName)
    }
}
