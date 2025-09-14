package com.example.sapa

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sapa.databinding.ActivityCoordinatorAppointmentSelectedHospitalBinding

class CoordinatorAppointmentSelectedHospitalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoordinatorAppointmentSelectedHospitalBinding

    private var hospitalId: String = ""
    private var hospitalName: String = ""
    private var hospitalEmail: String = ""
    private var hospitalContact: String = ""
    private var hospitalType: String = ""
    private var hospitalProvince: String = ""
    private var hospitalCity: String = ""
    private var hospitalStreet: String = ""
    private var hospitalAddress: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoordinatorAppointmentSelectedHospitalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 🔹 Get all data from intent
        hospitalId = intent.getStringExtra("hospital_id") ?: ""
        hospitalName = intent.getStringExtra("hospital_name") ?: ""
        hospitalEmail = intent.getStringExtra("hospital_email") ?: ""
        hospitalContact = intent.getStringExtra("hospital_contact") ?: ""
        hospitalType = intent.getStringExtra("hospital_type") ?: ""
        hospitalProvince = intent.getStringExtra("hospital_province") ?: ""
        hospitalCity = intent.getStringExtra("hospital_city") ?: ""
        hospitalStreet = intent.getStringExtra("hospital_street") ?: ""
        hospitalAddress = intent.getStringExtra("hospital_address") ?: ""

        // 🔹 Populate UI fields
        binding.hospitalName.setText(hospitalName)
        binding.hospitalEmail.setText(hospitalEmail)
        binding.hospitalContact.setText(hospitalContact)
        binding.hospitalType.setText(hospitalType)
        binding.hospitalProvince.setText(hospitalProvince)
        binding.hospitalCity.setText(hospitalCity)
        binding.hospitalStreet.setText(hospitalStreet)

        // 🔹 Cancel → back to list
        binding.cancelHospital.setOnClickListener {
            finish()
        }

        // 🔹 Confirm → pass data to CoordinatorAllocationActivity
        binding.confirmHospital.setOnClickListener {
            val intent = Intent(this, CoordinatorAllocationActivity::class.java).apply {
                putExtra("hospital_id", hospitalId)
                putExtra("hospital_name", hospitalName)
                putExtra("hospital_email", hospitalEmail)
                putExtra("hospital_contact", hospitalContact)
                putExtra("hospital_type", hospitalType)
                putExtra("hospital_province", hospitalProvince)
                putExtra("hospital_city", hospitalCity)
                putExtra("hospital_street", hospitalStreet)
                putExtra("hospital_address", hospitalAddress)
            }
            startActivity(intent)
            finish()
        }

        // 🔹 Back icon
        binding.backIcon.setOnClickListener {
            finish()
        }
    }
}
