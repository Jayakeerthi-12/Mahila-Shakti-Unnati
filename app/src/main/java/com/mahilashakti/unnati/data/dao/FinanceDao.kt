package com.mahilashakti.unnati.data.dao

import androidx.room.*
import com.mahilashakti.unnati.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member)

    @Update
    suspend fun updateMember(member: Member)

    @Query("SELECT * FROM members WHERE isActive = 1")
    fun getAllActiveMembers(): Flow<List<Member>>

    @Insert
    suspend fun insertSavingsEntry(entry: SavingsEntry)

    @Query("SELECT * FROM savings_entries WHERE memberId = :memberId")
    fun getSavingsForMember(memberId: Int): Flow<List<SavingsEntry>>

    @Insert
    suspend fun insertLoan(loan: Loan)

    @Query("SELECT * FROM loans WHERE memberId = :memberId AND isPaidOff = 0")
    fun getActiveLoanForMember(memberId: Int): Flow<Loan?>

    @Insert
    suspend fun insertRepayment(repayment: Repayment)
    
    @Query("SELECT * FROM loans WHERE id = :loanId")
    suspend fun getLoanById(loanId: Int): Loan?

    @Update
    suspend fun updateLoan(loan: Loan)
}
