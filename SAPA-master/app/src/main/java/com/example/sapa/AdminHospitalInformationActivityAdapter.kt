package com.example.sapa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.sapa.databinding.ItemAdminHospitalInformationAdapterBinding

// Data class for allocations
data class HospitalAllocation(
    val id: Int,
    val allocationName: String,
    val allocationSection: String,
    val timeSlot: String,
    val billingInfo: String
)

class AdminHospitalInformationActivityAdapter(
    private val allocations: MutableList<HospitalAllocation>,
    private val onDelete: (HospitalAllocation) -> Unit,
    private val onEdit: (HospitalAllocation) -> Unit
) : RecyclerView.Adapter<AdminHospitalInformationActivityAdapter.AllocationViewHolder>() {

    inner class AllocationViewHolder(val binding: ItemAdminHospitalInformationAdapterBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllocationViewHolder {
        val binding = ItemAdminHospitalInformationAdapterBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AllocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AllocationViewHolder, position: Int) {
        val allocation = allocations[position]
        holder.binding.txtNumber.text = (position + 1).toString()
        holder.binding.allocationName.text = allocation.allocationName

        // Edit click → populate fields
        holder.binding.btnEdit.setOnClickListener {
            onEdit(allocation)
        }

        // Delete click
        holder.binding.btnDelete.setOnClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete this allocation?")
                .setPositiveButton("Yes") { _, _ ->
                    onDelete(allocation)
                }
                .setNegativeButton("No", null)
                .show()
        }
    }

    override fun getItemCount(): Int = allocations.size

    // Remove allocation from the list
    fun removeAllocation(allocation: HospitalAllocation) {
        val index = allocations.indexOfFirst { it.id == allocation.id }
        if (index != -1) {
            allocations.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun getAllocations(): List<HospitalAllocation> {
        return allocations
    }


    // Update allocation in the list
    fun updateAllocation(updated: HospitalAllocation) {
        val index = allocations.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            allocations[index] = updated
            notifyItemChanged(index)
        }
    }
}


