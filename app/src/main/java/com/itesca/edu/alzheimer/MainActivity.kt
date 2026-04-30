package com.itesca.edu.alzheimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.itesca.edu.alzheimer.ui.navigation.AlzheimerNavGraph
import com.itesca.edu.alzheimer.ui.theme.AlzheimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlzheimerTheme {
                AlzheimerNavGraph()
            }
        }
    }
}
