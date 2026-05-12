package com.raktavahini.data.local

/**
 * Entity representing a direct request from a seeker to a donor.
 */
data class BloodRequest(
    val id: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val receiverPhone: String = "",
    val donorId: String = "",
    val donorName: String = "",
    val donorPhone: String = "",
    val bloodGroup: String = "",
    val status: String = "Pending", // Pending, Accepted, Completed
    val timestamp: Long = System.currentTimeMillis()
)
