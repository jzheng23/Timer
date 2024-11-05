package com.jzheng.timer.data

data class SurveyResponse(
    val timestamp: Long,
    val responses: Map<String, Int>  // questionId -> selectionId
)