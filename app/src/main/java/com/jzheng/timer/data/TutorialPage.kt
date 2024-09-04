package com.jzheng.timer.data

import androidx.compose.runtime.Composable

data class TutorialPage(
    val title: String,
    val description: String,
    var isNextEnabled: Boolean,
    val content: @Composable () -> Unit
)