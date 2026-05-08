package com.rom.chamaup.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chamaId: Int,
    val userId: Int = 0, // Added to link to User entity
    val name: String,
    val contribution: Double
)
