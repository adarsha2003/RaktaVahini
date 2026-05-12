package com.raktavahini.data.local

/**
 * Entity representing a Blood Donor.
 * Tracks identity, location, and full donation history.
 */
data class Donor(
    val id: String = "",
    val name: String = "",
    val bloodGroup: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val address: String = "",
    val password: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val lastDonationDate: Long = 0L,
    val lastHealthDeclarationDate: Long = 0L,
    val isEligible: Boolean = true,
    val donationHistory: List<Long> = emptyList(), // List of all donation timestamps
    val rating: Float = 0.0f,
    val ratingCount: Int = 0,
    val reportCount: Int = 0,
    val reportReasons: List<String> = emptyList(),
    val isVerified: Boolean = false
)
