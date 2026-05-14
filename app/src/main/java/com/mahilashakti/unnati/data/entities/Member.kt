package com.mahilashakti.unnati.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val photoUri: String?,
    val joinDate: Long,
    val isActive: Boolean = true,
    val role: String = "MEMBER" // ADMIN or MEMBER
)
