package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.data.*
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val playerPrefs = application.getSharedPreferences("adept_player_session", Context.MODE_PRIVATE)
    private val adminPrefs = application.getSharedPreferences("adept_admin_session", Context.MODE_PRIVATE)

    // Auth & Navigation State
    var currentUser by mutableStateOf<User?>(null)
        private set

    var isAdminLoggedIn by mutableStateOf(false)
        private set

    var currentScreen by mutableStateOf("user_login") // "user_login", "user_main", "admin_login", "admin_main", "firebase_guide"
        private set

    var userBottomTab by mutableStateOf("home") // "home", "my_tournaments", "wallet", "profile"

    var adminBottomTab by mutableStateOf("dashboard") // "dashboard", "tournaments", "users", "requests", "settings"

    var selectedAdminTournamentId by mutableStateOf<String?>(null)
        private set

    // Data Lists
    var users = mutableListOf(
        User("u1", "player_one", "player1@adept.com", "123456", 1250.0, "player1@okaxis"),
        User("u2", "gamer_pro", "gamer@adept.com", "123456", 450.0, "gamer@ybl")
    )
        private set

    var tournaments = mutableListOf(
        Tournament(
            id = "t1",
            title = "Free Fire Clash Squad Pro #1",
            gameName = "Garena Free Fire",
            entryFee = 30.0,
            prizePool = 1500.0,
            matchTime = "Today, 08:00 PM",
            roomId = "FFROOM882",
            roomPassword = "adept",
            status = "Live"
        ),
        Tournament(
            id = "t2",
            title = "Free Fire Bermuda Full Map Battle",
            gameName = "Garena Free Fire",
            entryFee = 50.0,
            prizePool = 3000.0,
            matchTime = "Tomorrow, 07:00 PM",
            status = "Upcoming"
        ),
        Tournament(
            id = "t3",
            title = "Free Fire Solo Rush Championship",
            gameName = "Garena Free Fire",
            entryFee = 20.0,
            prizePool = 1000.0,
            matchTime = "Tomorrow, 09:30 PM",
            status = "Upcoming"
        )
    )
        private set

    var participants = mutableListOf(
        Participant("p1", "u1", "t1")
    )
        private set

    var transactions = mutableListOf(
        Transaction("tx1", "u1", 500.0, "credit", "Initial Welcome Bonus", System.currentTimeMillis() - 86400000),
        Transaction("tx2", "u1", 50.0, "debit", "Entry Fee: Free Fire Pro", System.currentTimeMillis() - 43200000)
    )
        private set

    var depositRequests = mutableListOf(
        DepositRequest("d1", "u1", 500.0, "UPI123456789", "Pending")
    )
        private set

    var withdrawalRequests = mutableListOf(
        WithdrawalRequest("w1", "u1", 200.0, "Pending")
    )
        private set

    var adminSettings = AdminSettings(
        upiId = "adeptplay@upi",
        qrCodeUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=upi://pay?pa=adeptplay@upi&pn=AdeptPlay"
    )
        private set

    // Notifications & Messages
    var message by mutableStateOf<String?>(null)
        private set
    var isError by mutableStateOf(false)
        private set

    init {
        restoreSession()
    }

    private fun restoreSession() {
        // Restore player session
        val savedUserId = playerPrefs.getString("saved_user_id", null)
        if (savedUserId != null) {
            val foundUser = users.find { it.id == savedUserId }
            if (foundUser != null) {
                currentUser = foundUser
                currentScreen = "user_main"
            }
        }

        // Restore admin session
        val adminLoggedIn = adminPrefs.getBoolean("admin_logged_in", false)
        if (adminLoggedIn) {
            isAdminLoggedIn = true
            currentScreen = "admin_main"
        }
    }

    fun clearMessage() {
        message = null
    }

    fun setScreen(screen: String) {
        currentScreen = screen
    }

    fun setSelectedAdminTournament(id: String?) {
        selectedAdminTournamentId = id
        if (id != null) {
            currentScreen = "admin_manage_tournament"
        }
    }

    fun userLogin(emailOrUser: String, pass: String): Boolean {
        val found = users.find { (it.email == emailOrUser || it.username == emailOrUser) && it.password == pass }
        if (found != null) {
            currentUser = found
            currentScreen = "user_main"
            userBottomTab = "home"
            playerPrefs.edit().putString("saved_user_id", found.id).apply()
            message = "Welcome back, ${found.username}!"
            isError = false
            return true
        } else {
            message = "Invalid username/email or password."
            isError = true
            return false
        }
    }

    fun userSignup(username: String, email: String, pass: String): Boolean {
        if (username.isBlank() || email.isBlank() || pass.isBlank()) {
            message = "Please fill in all fields."
            isError = true
            return false
        }
        if (users.any { it.email == email || it.username == username }) {
            message = "Username or Email already exists."
            isError = true
            return false
        }
        val newUser = User(
            id = "u_${UUID.randomUUID().toString().substring(0, 6)}",
            username = username,
            email = email,
            password = pass,
            walletBalance = 100.0
        )
        users.add(newUser)
        currentUser = newUser
        transactions.add(Transaction("tx_${System.currentTimeMillis()}", newUser.id, 100.0, "credit", "Signup Welcome Bonus"))
        playerPrefs.edit().putString("saved_user_id", newUser.id).apply()
        currentScreen = "user_main"
        userBottomTab = "home"
        message = "Account created successfully! ₹100 bonus added."
        isError = false
        return true
    }

    fun userLogout() {
        currentUser = null
        playerPrefs.edit().remove("saved_user_id").apply()
        currentScreen = "user_login"
        message = "Logged out successfully."
        isError = false
    }

    fun adminLogin(user: String, pass: String): Boolean {
        if (user == "admin" && pass == "admin123") {
            isAdminLoggedIn = true
            adminPrefs.edit().putBoolean("admin_logged_in", true).apply()
            currentScreen = "admin_main"
            adminBottomTab = "dashboard"
            message = "Admin login successful."
            isError = false
            return true
        } else {
            message = "Invalid admin credentials (try admin / admin123)."
            isError = true
            return false
        }
    }

    fun adminLogout() {
        isAdminLoggedIn = false
        adminPrefs.edit().remove("admin_logged_in").apply()
        currentScreen = "admin_login"
        message = "Admin logged out."
        isError = false
    }

    // Tournament Joining
    fun joinTournament(tournamentId: String) {
        val user = currentUser ?: return
        val t = tournaments.find { it.id == tournamentId } ?: return

        if (participants.any { it.userId == user.id && it.tournamentId == tournamentId }) {
            message = "You have already joined this tournament!"
            isError = true
            return
        }

        if (user.walletBalance < t.entryFee) {
            message = "Insufficient balance! Please add money to your wallet."
            isError = true
            return
        }

        user.walletBalance -= t.entryFee
        participants.add(Participant("p_${UUID.randomUUID().toString().substring(0, 6)}", user.id, t.id))
        transactions.add(Transaction("tx_${System.currentTimeMillis()}", user.id, t.entryFee, "debit", "Entry Fee: ${t.title}"))
        
        message = "Successfully joined ${t.title}!"
        isError = false
    }

    // Wallet Actions
    fun requestDeposit(amountStr: String, txnId: String) {
        val user = currentUser ?: return
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0 || txnId.isBlank()) {
            message = "Please enter valid amount and UPI Transaction ID."
            isError = true
            return
        }
        depositRequests.add(
            DepositRequest("d_${UUID.randomUUID().toString().substring(0, 6)}", user.id, amount, txnId, "Pending")
        )
        message = "Deposit request submitted successfully! Awaiting admin verification."
        isError = false
    }

    fun requestWithdrawal(amountStr: String) {
        val user = currentUser ?: return
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            message = "Please enter a valid withdrawal amount."
            isError = true
            return
        }
        if (user.upiId.isBlank()) {
            message = "Please set your UPI ID in your Profile first!"
            isError = true
            return
        }
        if (user.walletBalance < amount) {
            message = "Insufficient wallet balance for withdrawal."
            isError = true
            return
        }
        withdrawalRequests.add(
            WithdrawalRequest("w_${UUID.randomUUID().toString().substring(0, 6)}", user.id, amount, "Pending")
        )
        message = "Withdrawal request submitted successfully."
        isError = false
    }

    fun updateProfileUpi(newUpi: String) {
        val user = currentUser ?: return
        user.upiId = newUpi
        message = "UPI ID updated successfully."
        isError = false
    }

    fun updatePassword(oldPass: String, newPass: String): Boolean {
        val user = currentUser ?: return false
        if (user.password != oldPass) {
            message = "Current password is incorrect."
            isError = true
            return false
        }
        if (newPass.length < 6) {
            message = "New password must be at least 6 characters."
            isError = true
            return false
        }
        user.password = newPass
        message = "Password changed successfully."
        isError = false
        return true
    }

    // Admin Actions
    fun createTournament(title: String, gameName: String, entryFeeStr: String, prizePoolStr: String, matchTime: String, commissionStr: String) {
        val entryFee = entryFeeStr.toDoubleOrNull() ?: 0.0
        val prizePool = prizePoolStr.toDoubleOrNull() ?: 0.0
        val commission = commissionStr.toDoubleOrNull() ?: 20.0

        if (title.isBlank() || gameName.isBlank() || matchTime.isBlank()) {
            message = "Please fill in all tournament fields."
            isError = true
            return
        }

        val newT = Tournament(
            id = "t_${UUID.randomUUID().toString().substring(0, 6)}",
            title = title,
            gameName = gameName,
            entryFee = entryFee,
            prizePool = prizePool,
            matchTime = matchTime,
            commissionPercentage = commission,
            status = "Upcoming"
        )
        tournaments.add(newT)
        message = "Tournament '$title' created successfully!"
        isError = false
    }

    fun updateTournamentRoom(tournamentId: String, roomId: String, roomPass: String, status: String) {
        val t = tournaments.find { it.id == tournamentId } ?: return
        t.roomId = roomId
        t.roomPassword = roomPass
        t.status = status
        message = "Tournament room credentials updated."
        isError = false
    }

    fun declareWinner(tournamentId: String, winnerUserId: String) {
        val t = tournaments.find { it.id == tournamentId } ?: return
        val winnerUser = users.find { it.id == winnerUserId }

        if (winnerUser != null) {
            winnerUser.walletBalance += t.prizePool
            transactions.add(
                Transaction("tx_${System.currentTimeMillis()}", winnerUser.id, t.prizePool, "credit", "Prize Winnings: ${t.title}")
            )
        }
        t.status = "Completed"
        message = "Winner declared! ₹${t.prizePool} credited to ${winnerUser?.username ?: "Winner"}."
        isError = false
    }

    fun approveDeposit(depositId: String) {
        val d = depositRequests.find { it.id == depositId } ?: return
        if (d.status != "Pending") return
        d.status = "Completed"
        val u = users.find { it.id == d.userId }
        if (u != null) {
            u.walletBalance += d.amount
            transactions.add(
                Transaction("tx_${System.currentTimeMillis()}", u.id, d.amount, "credit", "UPI Deposit Verified (${d.transactionId})")
            )
        }
        message = "Deposit approved and credited."
        isError = false
    }

    fun rejectDeposit(depositId: String) {
        val d = depositRequests.find { it.id == depositId } ?: return
        d.status = "Rejected"
        message = "Deposit rejected."
        isError = false
    }

    fun approveWithdrawal(withdrawalId: String) {
        val w = withdrawalRequests.find { it.id == withdrawalId } ?: return
        if (w.status != "Pending") return
        w.status = "Completed"
        val u = users.find { it.id == w.userId }
        if (u != null) {
            if (u.walletBalance >= w.amount) {
                u.walletBalance -= w.amount
                transactions.add(
                    Transaction("tx_${System.currentTimeMillis()}", u.id, w.amount, "debit", "UPI Withdrawal Completed")
                )
            }
        }
        message = "Withdrawal marked completed."
        isError = false
    }

    fun rejectWithdrawal(withdrawalId: String) {
        val w = withdrawalRequests.find { it.id == withdrawalId } ?: return
        w.status = "Rejected"
        message = "Withdrawal rejected."
        isError = false
    }

    fun updateAdminSettings(upiId: String, qrUrl: String) {
        adminSettings.upiId = upiId
        adminSettings.qrCodeUrl = qrUrl
        message = "Admin UPI settings updated successfully."
        isError = false
    }
}
