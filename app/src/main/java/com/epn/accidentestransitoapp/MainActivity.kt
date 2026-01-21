package com.epn.accidentestransitoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.epn.accidentestransitoapp.ui.theme.AccidentesTransitoAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AccidentesTransitoAppTheme {
                Surface(modifier = Modifier) {
                    FormAccidente()
                }
            }
        }
    }
}

