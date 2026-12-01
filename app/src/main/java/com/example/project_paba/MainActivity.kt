package com.example.project_paba

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.project_paba.model.Transaction
import com.example.project_paba.model.TransactionType
import com.example.project_paba.storage.PreferenceHelper
import com.example.project_paba.ui.CategoryActivity
import com.example.project_paba.ui.ReportActivity
import com.example.project_paba.ui.TransactionFormActivity
import com.example.project_paba.ui.TransactionListActivity

class MainActivity : AppCompatActivity() {

    private lateinit var prefHelper: PreferenceHelper
    private lateinit var lvRecent: ListView
    private lateinit var tvBalance: TextView
    private lateinit var tvTotalIncome: TextView
    private lateinit var tvTotalExpense: TextView
    private var transactionList = mutableListOf<Transaction>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefHelper = PreferenceHelper(this)
        lvRecent = findViewById(R.id.lvRecentTransactions)
        tvBalance = findViewById(R.id.tvCurrentBalance)
        tvTotalIncome = findViewById(R.id.tvTotalIncome)
        tvTotalExpense = findViewById(R.id.tvTotalExpense)

        findViewById<Button>(R.id.btnManageCategory).setOnClickListener {
            startActivity(Intent(this, CategoryActivity::class.java))
        }

        findViewById<Button>(R.id.btnAddIncome).setOnClickListener {
            val intent = Intent(this, TransactionFormActivity::class.java).apply {
                putExtra("EXTRA_TYPE", TransactionType.INCOME.name)
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnAddExpense).setOnClickListener {
            val intent = Intent(this, TransactionFormActivity::class.java).apply {
                putExtra("EXTRA_TYPE", TransactionType.EXPENSE.name)
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnAllTransactions).setOnClickListener {
            startActivity(Intent(this, TransactionListActivity::class.java))
        }

        findViewById<Button>(R.id.btnMonthlyReport).setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }

        lvRecent.setOnItemClickListener { _, _, position, _ ->
            if (position in transactionList.indices) {
                val selected = transactionList[position]
                val intent = Intent(this, TransactionFormActivity::class.java).apply {
                    putExtra("EXTRA_TYPE", selected.type.name)
                    putExtra("EXTRA_TRANSACTION_ID", selected.id)
                }
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboardAndTransactions()
    }

    private fun loadDashboardAndTransactions() {
        transactionList = prefHelper.getAllTransactions().toMutableList()

        val totalIncome = transactionList.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = transactionList.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val currentBalance = totalIncome - totalExpense

        tvTotalIncome.text = "Rp${totalIncome.toLong()}"
        tvTotalExpense.text = "Rp${totalExpense.toLong()}"
        tvBalance.text = "Rp${currentBalance.toLong()}"

        val displayList = transactionList.map { trx ->
            val sign = if (trx.type == TransactionType.INCOME) "+" else "-"
            "$sign Rp${trx.amount.toLong()} | ${trx.categoryName} (${trx.note})"
        }
        lvRecent.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayList)
    }
}
