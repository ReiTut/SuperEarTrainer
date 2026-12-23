package com.reitut.supereartrainer.design

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

/** Shows [message] once in a snackbar, then calls [onShown]. */
@Composable
fun messageHost(message: String?, onShown: () -> Unit): SnackbarHostState {
    val host = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message != null) { host.showSnackbar(message); onShown() }
    }
    return host
}
