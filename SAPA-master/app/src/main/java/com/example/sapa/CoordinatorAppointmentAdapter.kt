package com.example.sapa

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sapa.databinding.ItemCoordinatorHospitalBinding

// Data model with additional hospitalAddress
data class CoordinatorHospital(
    val id: String,
    val hospitalName: String,
    val hospitalEmail: String,
    val hospitalContact: String,
    val hospitalType: String,
    val hospitalProvince: String,
    val hospitalCity: String,
    val hospitalStreet: String,
) {
    val hospitalAddress: String
        get() = "$hospitalProvince, $hospitalCity, $hospitalStreet"
}

class CoordinatorAppointmentAdapter(
    private val context: Context,
    private val coordinatorHospital: MutableList<CoordinatorHospital>
) : RecyclerView.Adapter<CoordinatorAppointmentAdapter.AppointmentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val binding = ItemCoordinatorHospitalBinding.inflate(LayoutInflater.from(context), parent, false)
        return AppointmentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) {
        val hospital = coordinatorHospital[position]

        holder.binding.hospitalNumber.text = hospital.id
        holder.binding.hospitalName.text = hospital.hospitalName

        holder.binding.btnSelect.setOnClickListener {
            val intent = Intent(context, CoordinatorAppointmentSelectedHospitalActivity::class.java).apply {
                putExtra("hospital_id", hospital.id)
                putExtra("hospital_name", hospital.hospitalName)
                putExtra("hospital_email", hospital.hospitalEmail)
                putExtra("hospital_contact", hospital.hospitalContact)
                putExtra("hospital_type", hospital.hospitalType)
                putExtra("hospital_street", hospital.hospitalStreet)
                putExtra("hospital_city", hospital.hospitalCity)
                putExtra("hospital_province", hospital.hospitalProvince)
                putExtra("hospital_address", hospital.hospitalAddress) // new combined field
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = coordinatorHospital.size

    fun updateList(newHospitals: List<CoordinatorHospital>) {
        coordinatorHospital.clear()
        coordinatorHospital.addAll(newHospitals)
        notifyDataSetChanged()
    }

    inner class AppointmentViewHolder(val binding: ItemCoordinatorHospitalBinding) :
        RecyclerView.ViewHolder(binding.root)
}
