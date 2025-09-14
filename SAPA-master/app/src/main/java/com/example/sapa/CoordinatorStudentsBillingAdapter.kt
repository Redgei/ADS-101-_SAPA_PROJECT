package com.example.sapa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class StudentBillingInformation(
    val id: Int,
    val hospitalName: String,
    val allocationName: String,
    val allocationSection: String,
    val timeSlot: String,
    val billingInfo: String
)

class CoordinatorStudentsBillingAdapter(private val billingList: List<StudentBillingInformation>) :
    RecyclerView.Adapter<CoordinatorStudentsBillingAdapter.BillingInfoViewHolder>() {

    class BillingInfoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Only binding allocationName now
        val txtNumber: TextView = itemView.findViewById(R.id.txtNumber)
        val allocationName: TextView = itemView.findViewById(R.id.billingInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillingInfoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_coordinator_students_billing, parent, false)
        return BillingInfoViewHolder(view)
    }

    override fun onBindViewHolder(holder: BillingInfoViewHolder, position: Int) {
        // Bind only allocationName to the TextView
        val billing = billingList[position]
        holder.txtNumber.text = billing.id.toString()
        holder.allocationName.text = billing.allocationName
    }

    override fun getItemCount(): Int = billingList.size
}



