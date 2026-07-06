package com.tertiaryinfotech.daodejing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tertiaryinfotech.daodejing.speech.SpeechManager
import com.tertiaryinfotech.daodejing.ui.DaoDeJingTheme
import com.tertiaryinfotech.daodejing.ui.RootScreen

class MainActivity : ComponentActivity() {

    private lateinit var speech: SpeechManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        speech = SpeechManager(this)
        setContent {
            DaoDeJingTheme {
                RootScreen(speech = speech)
            }
        }
    }

    override fun onDestroy() {
        speech.shutdown()
        super.onDestroy()
    }
}
