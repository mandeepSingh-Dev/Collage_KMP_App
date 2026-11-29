package com.oem.collagekmpapp.firebase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.posix.exit

@Composable
actual fun rememberAppCloser(): () -> Unit {
    return remember {
        {
            exit(0)
        }
    }
}
