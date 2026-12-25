package com.example.assignment01.model

data class Score(
    val name: String,
    val score: Int,
    val timestamp: Long,
    // null = the location is unknown (0.0 is a real place on the map):
    val lat: Double? = null,
    val lng: Double? = null
) {
    val hasLocation: Boolean
        get() = lat != null && lng != null
}
