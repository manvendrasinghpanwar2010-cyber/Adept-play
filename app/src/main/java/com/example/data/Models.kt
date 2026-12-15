package com.example.data

data class User(
    val id: String,
    val username: String,
    val email: String,
    var password: String,
    var walletBalance: Double = 500.0,
    var upiId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Tournament(
    val id: String,
    val title: String,
    val gameName: String,
    val entryFee: Double,
    val prizePool: Double,
    val matchTime: String,
    var roomId: String = "",
    var roomPassword: String = "",
    var status: String = "Upcoming", // "Upcoming", "Live", "Completed"
    val commissionPercentage: Double = 20.0,
    val createdAt: Long = System.currentTimeMillis()
)

data class Participant(
    val id: String,
    val userId: String,
    val tournamentId: String
)

data class Transaction(
    val id: String,
    val userId: String,
    val amount: Double,
    val type: String, // "credit" or "debit"
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class DepositRequest(
    val id: String,
    val userId: String,
    val amount: Double,
    val transactionId: String,
    var status: String = "Pending", // "Pending", "Completed", "Rejected"
    val createdAt: Long = System.currentTimeMillis()
)

data class WithdrawalRequest(
    val id: String,
    val userId: String,
    val amount: Double,
    var status: String = "Pending", // "Pending", "Completed", "Rejected"
    val createdAt: Long = System.currentTimeMillis()
)

data class AdminSettings(
    var upiId: String = "merchant@upi",
    var qrCodeUrl: String = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=upi://pay?pa=merchant@upi&pn=AdeptPlay"
)
