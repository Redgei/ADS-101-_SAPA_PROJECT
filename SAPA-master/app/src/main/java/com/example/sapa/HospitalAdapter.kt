package com.example.sapa

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.sapa.databinding.ItemAllocationBlockBinding
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

// AllocationBilling data model (using hospitalId)
data class AllocationBilling(
    val id: Int,                     // Auto-increment ID (from DB)
    val allocationName: String,
    val allocationTimeSlot: String,
    val allocationBillingInfo: String,
    val hospitalId: Int,             // ✅ hospitalId instead of email
    val allocationSection: String
)

class AllocationAdapter(
    private val context: Context,
    private val allocations: MutableList<AllocationBilling>
) : RecyclerView.Adapter<AllocationAdapter.AllocationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllocationViewHolder {
        val binding = ItemAllocationBlockBinding.inflate(LayoutInflater.from(context), parent, false)
        return AllocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AllocationViewHolder, position: Int) {
        val allocation = allocations[position]

        // Show allocation info
        holder.binding.txtNumber.text = (position + 1).toString()
        holder.binding.allocatioName.text = allocation.allocationName

        // Delete button → confirm & delete
        holder.binding.btnDelete.setOnClickListener {
            showConfirmationDialog(allocation.id, allocation.hospitalId, position)
        }
    }

    override fun getItemCount(): Int = allocations.size

    // Add new allocation
    fun addAllocation(allocation: AllocationBilling) {
        allocations.add(allocation)
        notifyItemInserted(allocations.size - 1)
    }

    // Refresh all data
    fun updateData(newAllocations: List<AllocationBilling>) {
        allocations.clear()
        allocations.addAll(newAllocations)
        notifyDataSetChanged()
    }

    // Delete allocation from server + list
    private fun deleteAllocation(allocationId: Int, hospitalId: Int, position: Int) {
        thread {
            try {
                val url = URL("http://192.168.254.193/sapa_api/add_allocation/delete_allocation.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true

                val params = "allocation_id=$allocationId&hospital_id=$hospitalId"  // ✅ send hospitalId
                conn.outputStream.write(params.toByteArray())

                val responseCode = conn.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    (context as? Activity)?.runOnUiThread {
                        allocations.removeAt(position)
                        notifyItemRemoved(position)
                        Toast.makeText(context, "Allocation deleted", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e("Delete Error", "Failed response: $responseCode")
                    (context as? Activity)?.runOnUiThread {
                        Toast.makeText(context, "Failed to delete allocation", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                (context as? Activity)?.runOnUiThread {
                    Toast.makeText(context, "Error deleting allocation", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Confirm before delete
    private fun showConfirmationDialog(allocationId: Int, hospitalId: Int, position: Int) {
        AlertDialog.Builder(context)
            .setTitle("Confirm Delete")
            .setMessage("Are you sure you want to delete this allocation?")
            .setPositiveButton("Yes") { _, _ ->
                deleteAllocation(allocationId, hospitalId, position)
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    inner class AllocationViewHolder(val binding: ItemAllocationBlockBinding) :
        RecyclerView.ViewHolder(binding.root)
}
