package com.rom.chamaup.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contributions")
data class Contribution(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chamaId: Int,
    val memberId: Int,
    val memberName: String,
    val amount: Double,
    val paid: Boolean,
    val phoneNumber: String = "",
    val transactionId: String = ""
)
