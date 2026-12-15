package com.example.admin

import androidx.compose.runtime.Composable
import com.example.ui.admin.*
import com.example.viewmodel.MainViewModel

@Composable
fun AdminAppNavigator(viewModel: MainViewModel) {
    // If not logged in as admin yet, show admin login, else admin main
    when (viewModel.currentScreen) {
        "admin_login" -> AdminLoginScreen(viewModel)
        "admin_main" -> {
            when (viewModel.adminBottomTab) {
                "dashboard" -> AdminDashboardScreen(viewModel)
                "tournaments" -> TournamentManagementScreen(viewModel)
                "users" -> UsersManagementScreen(viewModel)
                "requests" -> DepositWithdrawalRequestsScreen(viewModel)
                "settings" -> AdminSettingsScreen(viewModel)
                else -> AdminDashboardScreen(viewModel)
            }
        }
        "admin_manage_tournament" -> ManageSingleTournamentScreen(viewModel)
        else -> AdminLoginScreen(viewModel)
    }
}
