package com.example.project_paba.storage

import android.content.Context
import com.example.project_paba.model.Category
import com.example.project_paba.model.Transaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferenceHelper(context: Context) {
    private val prefs = context.getSharedPreferences("finance_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getAllCategories(): MutableList<Category> {
        val json = prefs.getString("categories", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Category>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveCategories(list: List<Category>) {
        prefs.edit().putString("categories", gson.toJson(list)).apply()
    }

    fun getAllTransactions(): MutableList<Transaction> {
        val json = prefs.getString("transactions", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Transaction>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveTransactions(list: List<Transaction>) {
        prefs.edit().putString("transactions", gson.toJson(list)).apply()
    }

    fun deleteTransaction(id: String) {
        val list = getAllTransactions()
        list.removeAll { it.id == id }
        saveTransactions(list)
    }
}
