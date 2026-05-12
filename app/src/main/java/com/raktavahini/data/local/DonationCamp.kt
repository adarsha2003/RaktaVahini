package com.raktavahini.data.local

data class DonationCamp(
    val id: String = "",
    val title: String = "",
    val organizer: String = "",
    val address: String = "",
    val dateStr: String = "",
    val startTime: String = "09:00 AM",
    val endTime: String = "05:00 PM",
    val availableBloodTypes: List<String> = listOf("A+", "B+", "O+", "AB+"),
    val timeSlots: List<String> = listOf("09:00 AM - 11:00 AM", "11:00 AM - 01:00 PM", "02:00 PM - 04:00 PM"),
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946
)
