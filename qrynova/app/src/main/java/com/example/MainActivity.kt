package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.QrynovaApp
import com.example.ui.theme.QrynovaTheme
import com.example.ui.viewmodel.QrynovaViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: QrynovaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QrynovaTheme {
                QrynovaApp(viewModel = viewModel)
            }
        }
    }
}
