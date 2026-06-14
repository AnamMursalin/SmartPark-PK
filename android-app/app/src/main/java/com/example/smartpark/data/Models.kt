package com.example.smartpark.data

data class Vehicle(
    val name: String,
    val plate: String,
    val isDefault: Boolean = false,
    val type: String = "car", // car | bike | ev | suv
)

enum class BookingStatus { UPCOMING, COMPLETED, CANCELLED }

data class Booking(
    val id: String,
    val location: String,
    val slot: String,
    val date: String,
    val time: String,
    val price: Int,
    val status: BookingStatus,
)

data class BookingSession(
    val location: String,
    val address: String,
    val startTime: String,
    val endTime: String,
    val duration: Double,
    val price: Int,
    val zone: String,
    val slot: String?,
    val vehicleType: String,
)
