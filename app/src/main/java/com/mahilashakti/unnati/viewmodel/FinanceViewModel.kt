package com.mahilashakti.unnati.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahilashakti.unnati.data.dao.FinanceDao
import com.mahilashakti.unnati.data.entities.Loan
import com.mahilashakti.unnati.data.entities.Member
import com.mahilashakti.unnati.data.entities.Repayment
import com.mahilashakti.unnati.data.entities.SavingsEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FinanceViewModel(private val dao: FinanceDao) : ViewModel() {

    /** All active members as a cold Flow — collect in Compose with collectAsState(). */
    val members = dao.getAllActiveMembers()

    /**
     * Simple Interest = (Principal × Rate × Time) / 100
     * Time is in months.
     */
    fun calculateSimpleInterest(
        principal: Double,
        rate: Double,
        timeInMonths: Double
    ): Double = (principal * rate * timeInMonths) / 100.0

    fun addMember(name: String, phone: String, photoUri: String?, role: String) {
        viewModelScope.launch {
            val member = Member(
                name = name,
                phone = phone,
                photoUri = photoUri,
                joinDate = System.currentTimeMillis(),
                role = role
            )
            dao.insertMember(member)
        }
    }

    fun addSavingsEntry(
        memberId: Int,
        amount: Double,
        weekNumber: Int,
        status: String
    ) {
        viewModelScope.launch {
            val entry = SavingsEntry(
                memberId = memberId,
                amount = amount,
                weekNumber = weekNumber,
                status = status,
                timestamp = System.currentTimeMillis()
            )
            dao.insertSavingsEntry(entry)
        }
    }

    /**
     * Issue a loan only when the member has no active (unpaid) loan.
     *
     * FIX: The original code called `collect {}` inside `launch {}`, which
     * never returns and leaks the coroutine.  Using `.first()` reads exactly
     * one emission and then suspends cleanly.
     */
    fun issueLoan(memberId: Int, principalAmount: Double, interestRate: Double) {
        viewModelScope.launch {
            val activeLoan = dao.getActiveLoanForMember(memberId).first()
            if (activeLoan == null) {
                val loan = Loan(
                    memberId = memberId,
                    principalAmount = principalAmount,
                    interestRate = interestRate,
                    issueDate = System.currentTimeMillis()
                )
                dao.insertLoan(loan)
            }
        }
    }

    fun recordRepayment(loanId: Int, amountPaid: Double) {
        viewModelScope.launch {
            val loan = dao.getLoanById(loanId) ?: return@launch
            val repayment = Repayment(
                loanId = loanId,
                amountPaid = amountPaid,
                timestamp = System.currentTimeMillis()
            )
            dao.insertRepayment(repayment)

            val newPaid = loan.totalPaid + amountPaid
            val isPaidOff = newPaid >= loan.principalAmount
            dao.updateLoan(loan.copy(totalPaid = newPaid, isPaidOff = isPaidOff))
        }
    }
}
