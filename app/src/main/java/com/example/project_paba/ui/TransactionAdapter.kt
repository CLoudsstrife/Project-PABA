package com.example.project_paba.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_paba.R
import com.example.project_paba.model.Transaction
import com.example.project_paba.model.TransactionType

class TransactionAdapter(
    private var items: List<Transaction>,
    private val onEdit: (Transaction) -> Unit,
    private val onDelete: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategoryNote: TextView = view.findViewById(R.id.tvItemCategoryNote)
        val tvDate: TextView = view.findViewById(R.id.tvItemDate)
        val tvAmount: TextView = view.findViewById(R.id.tvItemAmount)
        val btnEdit: Button = view.findViewById(R.id.btnEditTrx)
        val btnDelete: Button = view.findViewById(R.id.btnDeleteTrx)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val trx = items[position]
        holder.tvCategoryNote.text = "${trx.categoryName} (${trx.note})"
        holder.tvDate.text = trx.date

        if (trx.type == TransactionType.INCOME) {
            holder.tvAmount.text = "+ Rp${trx.amount.toLong()}"
            holder.tvAmount.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.tvAmount.text = "- Rp${trx.amount.toLong()}"
            holder.tvAmount.setTextColor(Color.parseColor("#C62828"))
        }

        holder.btnEdit.setOnClickListener { onEdit(trx) }
        holder.btnDelete.setOnClickListener { onDelete(trx) }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<Transaction>) {
        items = newItems
        notifyDataSetChanged()
    }
}
