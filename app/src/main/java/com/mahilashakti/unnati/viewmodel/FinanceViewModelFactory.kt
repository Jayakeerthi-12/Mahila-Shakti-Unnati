package com.mahilashakti.unnati.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mahilashakti.unnati.data.dao.FinanceDao

/**
 * Factory needed because FinanceViewModel takes a constructor argument (dao).
 * Without this, Android's default ViewModelProvider cannot instantiate it.
 */
class FinanceViewModelFactory(private val dao: FinanceDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            return FinanceViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
