package com.example.sapa

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sapa.databinding.ActivityCoordinatorAppointmentSelectedSchoolBinding

class CoordinatorAppointmentSelectedSchoolActivity: AppCompatActivity() {

    private lateinit var binding: ActivityCoordinatorAppointmentSelectedSchoolBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoordinatorAppointmentSelectedSchoolBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Receive all data
        val schoolId = intent.getIntExtra("school_id", -1)
        val schoolName = intent.getStringExtra("school_name")
        val schoolEmail = intent.getStringExtra("school_email")
        val schoolContact = intent.getStringExtra("school_contact")
        val schoolStreet = intent.getStringExtra("school_street")
        val schoolCity = intent.getStringExtra("school_city")
        val schoolProvince = intent.getStringExtra("school_province")
        val schoolAddress = intent.getStringExtra("school_address")

        val hospitalEmail = intent.getStringExtra("hospital_email")
        val hospitalName = intent.getStringExtra("hospital_name")
        val hospitalContact = intent.getStringExtra("hospital_contact")
        val hospitalType = intent.getStringExtra("hospital_type")
        val hospitalAddress = intent.getStringExtra("hospital_address")

        val allocationName = intent.getStringExtra("allocation_name")
        val allocationSection = intent.getStringExtra("allocation_section")
        val allocationTimeSlot = intent.getStringExtra("time_slot")
        val allocationBillingInfo = intent.getStringExtra("billing_info")

        // ✅ Fill in fields
        binding.schoolName.setText(schoolName)
        binding.schoolEmail.setText(schoolEmail)
        binding.schoolContact.setText(schoolContact)
        binding.schoolStreet.setText(schoolStreet)
        binding.schoolCity.setText(schoolCity)
        binding.schoolProvince.setText(schoolProvince)

        // ✅ Back button
        binding.backIcon.setOnClickListener { finish() }

        // ✅ Cancel button
        binding.cancelSchool.setOnClickListener { finish() }

        // ✅ Confirm button → open select student
        binding.confirmSchool.setOnClickListener {
            val intent = Intent(this, CoordinatorSelectStudentActivity::class.java)
            // Pass all school details
            intent.putExtra("school_id", schoolId)
            intent.putExtra("school_name", schoolName)
            intent.putExtra("school_email", schoolEmail)
            intent.putExtra("school_contact", schoolContact)
            intent.putExtra("school_province", schoolProvince)
            intent.putExtra("school_city", schoolCity)
            intent.putExtra("school_street", schoolStreet)
            intent.putExtra("school_address", schoolAddress)

            // Pass hospital details
            intent.putExtra("hospital_email", hospitalEmail)
            intent.putExtra("hospital_name", hospitalName)
            intent.putExtra("hospital_contact",hospitalContact)
            intent.putExtra("hospital_type", hospitalType)
            intent.putExtra("hospital_address", hospitalAddress)

            // Pass allocation details
            intent.putExtra("allocation_name", allocationName)
            intent.putExtra("allocation_section", allocationSection)
            intent.putExtra("time_slot", allocationTimeSlot)
            intent.putExtra("billing_info", allocationBillingInfo)

            startActivity(intent)
            finish()
        }
    }
}
