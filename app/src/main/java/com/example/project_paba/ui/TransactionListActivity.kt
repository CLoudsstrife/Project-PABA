package com.example.project_paba.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_paba.R
import com.example.project_paba.model.Transaction
import com.example.project_paba.model.TransactionType
import com.example.project_paba.storage.PreferenceHelper

class TransactionListActivity : AppCompatActivity() {

    private lateinit var prefHelper: PreferenceHelper
    private lateinit var adapter: TransactionAdapter

    private var searchQuery = ""
    private var selectedFilter = "Semua"
    private var selectedSort = "Terbaru"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction_list)

        prefHelper = PreferenceHelper(this)

        val etSearch = findViewById<EditText>(R.id.etSearchTransaction)
        val spinnerFilter = findViewById<Spinner>(R.id.spinnerFilterType)
        val spinnerSort = findViewById<Spinner>(R.id.spinnerSortBy)
        val rvTransactions = findViewById<RecyclerView>(R.id.rvTransactions)

        val filterOptions = listOf("Semua", "INCOME", "EXPENSE")
        spinnerFilter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, filterOptions)

        val sortOptions = listOf("Terbaru", "Terlama", "Nominal Tertinggi", "Nominal Terendah")
        spinnerSort.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sortOptions)

        adapter = TransactionAdapter(
            items = emptyList(),
            onEdit = { trx ->
                // Trigger ubah mengarah ke TransactionFormActivity yang sudah ada
                val intent = Intent(this, TransactionFormActivity::class.java).apply {
                    putExtra("EXTRA_TYPE", trx.type.name)
                    putExtra("EXTRA_TRANSACTION_ID", trx.id)
                }
                startActivity(intent)
            },
            onDelete = { trx ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus Transaksi")
                    .setMessage("Yakin ingin menghapus transaksi '${trx.note}'?")
                    .setPositiveButton("Hapus") { _, _ ->
                        prefHelper.deleteTransaction(trx.id)
                        applySearchFilterSort()
                        Toast.makeText(this, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s.toString().trim()
                applySearchFilterSort()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedFilter = filterOptions[position]
                applySearchFilterSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedSort = sortOptions[position]
                applySearchFilterSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    override fun onResume() {
        super.onResume()
        applySearchFilterSort()
    }

    private fun applySearchFilterSort() {
        var result = prefHelper.getAllTransactions().toList()

        if (searchQuery.isNotEmpty()) {
            result = result.filter {
                it.note.contains(searchQuery, ignoreCase = true) ||
                        it.categoryName.contains(searchQuery, ignoreCase = true)
            }
        }

        if (selectedFilter != "Semua") {
            val type = TransactionType.valueOf(selectedFilter)
            result = result.filter { it.type == type }
        }

        result = when (selectedSort) {
            "Terbaru" -> result.sortedByDescending { it.date }
            "Terlama" -> result.sortedBy { it.date }
            "Nominal Tertinggi" -> result.sortedByDescending { it.amount }
            "Nominal Terendah" -> result.sortedBy { it.amount }
            else -> result
        }

        adapter.updateList(result)
    }
}
