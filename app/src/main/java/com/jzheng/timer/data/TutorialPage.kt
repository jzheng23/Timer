package com.jzheng.timer.data

import androidx.compose.runtime.Composable

data class TutorialPage(
    val title: String,
    val description: String,
    val content: @Composable () -> Unit
)