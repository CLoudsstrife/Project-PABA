package com.example.project_paba.storage

import android.content.Context
import com.example.project_paba.model.Category
import com.example.project_paba.model.Transaction
import com.example.project_paba.model.TransactionType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferenceHelper(context: Context) {
    private val prefs = context.getSharedPreferences("finance_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getCategories(type: TransactionType? = null): MutableList<Category> {
        val json = prefs.getString("categories", null)
        val allList: MutableList<Category> = if (json == null) {
            mutableListOf()
        } else {
            val typeToken = object : TypeToken<MutableList<Category>>() {}.type
            gson.fromJson(json, typeToken)
        }
        return if (type != null) {
            allList.filter { it.type == type }.toMutableList()
        } else {
            allList
        }
    }

    fun getAllCategories(): MutableList<Category> = getCategories(null)

    fun saveCategories(list: List<Category>) {
        prefs.edit().putString("categories", gson.toJson(list)).apply()
    }

    fun addCategory(category: Category) {
        val list = getAllCategories()
        list.add(category)
        saveCategories(list)
    }

    fun deleteCategory(category: Category) {
        val list = getAllCategories()
        list.removeAll { it.id == category.id }
        saveCategories(list)
    }

    fun deleteCategory(id: String) {
        val list = getAllCategories()
        list.removeAll { it.id == id }
        saveCategories(list)
    }

    fun getAllTransactions(): MutableList<Transaction> {
        val json = prefs.getString("transactions", null) ?: return mutableListOf()
        val typeToken = object : TypeToken<MutableList<Transaction>>() {}.type
        return gson.fromJson(json, typeToken)
    }

    fun saveTransactions(list: List<Transaction>) {
        prefs.edit().putString("transactions", gson.toJson(list)).apply()
    }

    fun addTransaction(transaction: Transaction) {
        val list = getAllTransactions()
        list.add(transaction)
        saveTransactions(list)
    }

    fun updateTransaction(transaction: Transaction) {
        val list = getAllTransactions()
        val index = list.indexOfFirst { it.id == transaction.id }
        if (index != -1) {
            list[index] = transaction
            saveTransactions(list)
        }
    }

    fun deleteTransaction(id: String) {
        val list = getAllTransactions()
        list.removeAll { it.id == id }
        saveTransactions(list)
    }

    fun getTransactionById(id: String): Transaction? {
        return getAllTransactions().find { it.id == id }
    }
}
