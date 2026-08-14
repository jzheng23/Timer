package com.jzheng.timer.ui.navigation

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase
import com.jzheng.timer.data.HostManager

import com.jzheng.timer.data.Survey
import com.jzheng.timer.data.SurveyResponse
import com.jzheng.timer.tools.MyPreferenceManager

class SurveyViewModel : ViewModel() {
    var currentPage by mutableIntStateOf(0)
    val responses = mutableStateMapOf<Int, List<String?>>()

    fun onPageComplete(newPageIndex: Int, pageResponses: List<String?>) {
        responses[currentPage] = pageResponses
        currentPage = newPageIndex
    }

    fun submitSurvey(survey: Survey, context: Context, onComplete: () -> Unit) {
        val userId = MyPreferenceManager.getString(context, "UID", "")
        val uidValid = MyPreferenceManager.getBoolean(context, "UID_valid", false)

        if (uidValid) {
            val responsesToFirebase = mutableMapOf<String, java.io.Serializable>()
            var globalQuestionId = 0

            // Fix 1 & 3: Correct mapping logic using individual page metadata
            // Iterating by survey structure ensures we use the correct options for each question
            for (pageIndex in survey.pages.indices) {
                val page = survey.pages[pageIndex]
                val pageAnswers = responses[pageIndex] ?: emptyList()

                for (answer in pageAnswers) {
                    val value = if (page.isOpenEnded) {
                        answer ?: ""
                    } else {
                        // Use the options list specific to this page
                        page.options.indexOf(answer)
                    }
                    responsesToFirebase[globalQuestionId.toString()] = value as java.io.Serializable
                    globalQuestionId++
                }
            }

            val surveyResponse = SurveyResponse(
                timestamp = System.currentTimeMillis(),
                responses = responsesToFirebase
            )

            val host = HostManager.getHost(context)

            FirebaseDatabase.getInstance().reference
                .child("responses")
                .child(userId).child(host)
                .child(survey.id.toString())
                .setValue(surveyResponse)
        }
        onComplete()
    }
}
