package com.example.project_paba.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.project_paba.R
import com.example.project_paba.model.TransactionType
import com.example.project_paba.storage.PreferenceHelper

class ReportActivity : AppCompatActivity() {

    private lateinit var prefHelper: PreferenceHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        prefHelper = PreferenceHelper(this)

        val spinnerMonth = findViewById<Spinner>(R.id.spinnerReportMonth)
        val etYear = findViewById<EditText>(R.id.etReportYear)
        val btnGenerate = findViewById<Button>(R.id.btnGenerateReport)

        val tvIncome = findViewById<TextView>(R.id.tvReportIncome)
        val tvExpense = findViewById<TextView>(R.id.tvReportExpense)
        val tvNet = findViewById<TextView>(R.id.tvReportNet)

        val months = listOf(
            "01 - Januari", "02 - Februari", "03 - Maret", "04 - April",
            "05 - Mei", "06 - Juni", "07 - Juli", "08 - Agustus",
            "09 - September", "10 - Oktober", "11 - November", "12 - Desember"
        )
        spinnerMonth.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, months)
        spinnerMonth.setSelection(11)

        btnGenerate.setOnClickListener {
            val monthCode = months[spinnerMonth.selectedItemPosition].substring(0, 2)
            val year = etYear.text.toString().trim()

            if (year.length != 4) {
                Toast.makeText(this, "Masukkan tahun 4 digit!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefix = "$year-$monthCode"
            val monthlyTrx = prefHelper.getAllTransactions().filter { it.date.startsWith(prefix) }

            val income = monthlyTrx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val expense = monthlyTrx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            val net = income - expense

            tvIncome.text = "Total Pemasukan: Rp${income.toLong()}"
            tvExpense.text = "Total Pengeluaran: Rp${expense.toLong()}"
            tvNet.text = "Selisih Bulanan: Rp${net.toLong()}"
        }
    }
}
