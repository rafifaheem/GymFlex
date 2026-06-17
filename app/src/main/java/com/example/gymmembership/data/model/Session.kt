package com.example.gymmembership.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int,
    val checkInDate: String,
    val notes: String = ""
)
