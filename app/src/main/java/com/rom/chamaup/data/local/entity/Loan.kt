package com.rom.chamaup.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "loans")
data class Loan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chamaId: Int,
    val memberId: Int,
    val memberName: String,
    val amount: Double,
    val interest: Double,
    val status: String = "PENDING" // PENDING, APPROVED, REJECTED
)
