package com.jzheng.timer

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.jzheng.timer.receiver.ScreenStateReceiver
import com.jzheng.timer.ui.navigation.Navigation
import com.jzheng.timer.ui.theme.TimerTheme

class MainActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth

    private val screenStateReceiver = ScreenStateReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TimerTheme {
                Navigation()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)

        auth = Firebase.auth
    }

    public override fun onStart() {
        super.onStart()
        auth.signInAnonymously()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d("Authentication", "signInAnonymously:success")
                } else {
                    Log.w("Authentication", "signInAnonymously:failure", task.exception)
                }
            }
    }


}










