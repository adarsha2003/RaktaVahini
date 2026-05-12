package com.raktavahini.data.local

/**
 * Represents an emergency blood request broadcasted to the network.
 */
data class EmergencyAlert(
    val id: String = "",
    val bloodGroup: String = "",
    val urgency: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val senderId: String = "",
    val senderName: String = "Anonymous",
    val senderPhone: String = ""
)
