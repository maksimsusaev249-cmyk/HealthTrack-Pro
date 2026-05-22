package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val steps: Int = 0,
    val calories: Int = 0,
    val sleep: Float = 0f,
    val heartRate: Int = 0,
    val photoUri: String? = null,
    val weight: Float = 0f,
    val mealMorning: String = "",
    val mealAfternoon: String = "",
    val mealEvening: String = "",
    val notes: String = ""
)
