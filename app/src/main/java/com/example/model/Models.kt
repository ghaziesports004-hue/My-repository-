package com.example.model

import com.google.firebase.firestore.PropertyName

data class User(
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val gameId: String = "",
    val gameUid: String = "",
    val profileImage: String = "",
    @get:PropertyName("isAdmin") @set:PropertyName("isAdmin") @field:PropertyName("isAdmin") var isAdmin: Boolean = false,
    @get:PropertyName("isBanned") @set:PropertyName("isBanned") @field:PropertyName("isBanned") var isBanned: Boolean = false,
    val banReason: String = "",
    val deviceId: String = "",
    val availableCoins: Int = 0,
    val winningCoins: Int = 0,
    val totalMatches: Int = 0,
    val totalWins: Int = 0
) {
    val checkIsAdmin: Boolean
        get() = isAdmin || email.equals("muhammadhassangamingffpl@gmail.com", ignoreCase = true) || email.equals("admin@fsbattle.com", ignoreCase = true)
}

data class SliderImage(
    val id: String = "",
    val imageUrl: String = "",
    val webLink: String = ""
)

data class Transaction(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val amount: Int = 0,
    val type: String = "", // Deposit or Withdraw
    val accountType: String = "",
    val accountHolder: String = "",
    val accountNumber: String = "",
    val transactionId: String = "",
    val status: String = "Pending", // Pending, Accepted, Rejected
    val timestamp: Long = System.currentTimeMillis()
)

data class Category(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = ""
)

data class Match(
    val id: String = "",
    val title: String = "",
    val categoryId: String = "",
    val imageUrl: String = "",
    val mapName: String = "",
    val matchTime: Long = 0L,
    val mode: String = "Solo",
    val minSlots: Int = 10,
    val maxPlayers: Int = 100,
    val entryFee: Int = 10,
    val killReward: Int = 5,
    val matchRules: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val status: String = "Upcoming" // Upcoming, Live, Completed
)

data class Registration(
    val id: String = "",
    val matchId: String = "",
    val userId: String = "",
    val gameId: String = "",
    val teamName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
