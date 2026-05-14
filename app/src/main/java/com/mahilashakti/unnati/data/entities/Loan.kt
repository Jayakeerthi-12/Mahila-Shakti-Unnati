package com.mahilashakti.unnati.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "loans",
    foreignKeys = [
        ForeignKey(
            entity = Member::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Loan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int,
    val principalAmount: Double,
    val interestRate: Double,
    val issueDate: Long,
    val isPaidOff: Boolean = false,
    val totalPaid: Double = 0.0
)
