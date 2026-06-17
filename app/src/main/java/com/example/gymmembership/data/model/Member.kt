package com.example.gymmembership.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MemberPackage(val label: String, val durationMonths: Int) {
    BASIC("Basic - 1 Bulan", 1),
    SILVER("Silver - 3 Bulan", 3),
    GOLD("Gold - 6 Bulan", 6)
}

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val packageType: String,
    val startDate: String,
    val expiredDate: String
)
