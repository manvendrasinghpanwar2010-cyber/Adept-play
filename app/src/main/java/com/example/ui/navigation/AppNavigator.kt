package com.example.ui.navigation

import androidx.compose.runtime.Composable
import com.example.ui.guide.FirebaseGuideScreen
import com.example.ui.user.*
import com.example.viewmodel.MainViewModel

@Composable
fun AppNavigator(viewModel: MainViewModel) {
    when (viewModel.currentScreen) {
        "user_login" -> LoginScreen(viewModel)
        "user_main" -> {
            when (viewModel.userBottomTab) {
                "home" -> UserHomeScreen(viewModel)
                "my_tournaments" -> MyTournamentsScreen(viewModel)
                "wallet" -> WalletScreen(viewModel)
                "profile" -> ProfileScreen(viewModel)
                else -> UserHomeScreen(viewModel)
            }
        }
        "firebase_guide" -> FirebaseGuideScreen(viewModel)
        else -> LoginScreen(viewModel)
    }
}
