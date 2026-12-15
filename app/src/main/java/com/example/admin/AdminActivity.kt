package com.example.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

class AdminActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Default to admin login for the Admin App
        viewModel.setScreen("admin_login")
        setContent {
            MyApplicationTheme {
                AdminAppNavigator(viewModel = viewModel)
            }
        }
    }
}
