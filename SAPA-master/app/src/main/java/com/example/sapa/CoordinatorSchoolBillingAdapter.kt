package com.example.sapa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sapa.databinding.ItemCoordinatorSchoolBillingBinding

data class BillingInfo(
    val id: Int,
    val hospitalName: String,
    val allocationName: String,
    val allocationSection: String,
    val timeSlot: String,
    val billingInfo: String
)

class CoordinatorSchoolBillingAdapter(
    private val billingList: MutableList<BillingInfo> // Make the list mutable
) : RecyclerView.Adapter<CoordinatorSchoolBillingAdapter.BillingViewHolder>() {

    // ViewHolder now uses the generated ViewBinding object
    class BillingViewHolder(val binding: ItemCoordinatorSchoolBillingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillingViewHolder {
        // Inflate the view using ViewBinding
        val binding = ItemCoordinatorSchoolBillingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BillingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BillingViewHolder, position: Int) {
        // Get the billing info for the current position
        val billingInfo = billingList[position]

        // Bind the cleaned billing info to the TextView
        holder.binding.txtNumber.text = billingInfo.id.toString()
        holder.binding.billingInfo.text = billingInfo.billingInfo
    }

    override fun getItemCount(): Int {
        return billingList.size
    }

    // Function to update the data list
    fun updateBillingList(newBillingList: List<BillingInfo>) {
        billingList.clear() // Clear the existing data
        billingList.addAll(newBillingList) // Add the new data
        notifyDataSetChanged() // Notify the adapter that the data has changed
    }
}
