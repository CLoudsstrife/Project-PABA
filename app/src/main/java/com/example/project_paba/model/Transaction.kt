package com.example.project_paba.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TransactionType {
    INCOME, EXPENSE
}

data class Transaction(
    val id: String = System.currentTimeMillis().toString(),
    val type: TransactionType,
    val amount: Double,
    val categoryName: String,
    val note: String,
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
)
