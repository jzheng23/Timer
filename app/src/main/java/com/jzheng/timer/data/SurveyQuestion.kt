package com.jzheng.timer.data

data class SurveyQuestion(
    val text: String,
    val options: List<String> = listOf(
        "Strongly disagree",
        "Somewhat disagree",
        "Neither agree nor disagree",
        "Somewhat agree",
        "Strongly agree"
    ),
    var isExpanded: Boolean = false,
    var selectedOption: String? = null
)
