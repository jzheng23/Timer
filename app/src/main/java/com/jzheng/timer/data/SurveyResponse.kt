package com.jzheng.timer.data

data class SurveyResponse(
    val timestamp: Long,
    val responses: Map<String, java.io.Serializable>  // Can hold both Int and String
)