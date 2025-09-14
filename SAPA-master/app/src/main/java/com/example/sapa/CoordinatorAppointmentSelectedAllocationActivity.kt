package com.example.sapa

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sapa.databinding.ActivityCoordinatorAppointmentSelectedAllocationBinding

class CoordinatorAppointmentSelectedAllocationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoordinatorAppointmentSelectedAllocationBinding

    private var hospitalEmail: String = ""
    private var hospitalName: String = ""
    private var hospitalContact: String = ""
    private var hospitalType: String = ""
    private var hospitalAddress: String = ""

    private var allocationId: String = ""
    private var allocationName: String = ""
    private var allocationSection: String = ""
    private var timeSlot: String = ""
    private var billingInfo: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoordinatorAppointmentSelectedAllocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Get all extras
        hospitalEmail = intent.getStringExtra("hospital_email") ?: ""
        hospitalName = intent.getStringExtra("hospital_name") ?: ""
        hospitalContact = intent.getStringExtra("hospital_contact") ?: ""
        hospitalType = intent.getStringExtra("hospital_type") ?: ""
        hospitalAddress = intent.getStringExtra("hospital_address") ?: ""

        allocationId = intent.getStringExtra("allocation_id") ?: ""
        allocationName = intent.getStringExtra("allocation_name") ?: ""
        allocationSection = intent.getStringExtra("allocation_section") ?: ""
        timeSlot = intent.getStringExtra("time_slot") ?: ""
        billingInfo = intent.getStringExtra("billing_info") ?: ""

        // ✅ Populate UI
        binding.allocationName.setText(allocationName)
        binding.allocationSection.setText(allocationSection)
        binding.timeSlot.setText(timeSlot)
        binding.billingInfo.setText(billingInfo)

        // ✅ Cancel → go back
        binding.cancelAllocation.setOnClickListener {
            finish()
        }

        // ✅ Confirm → pass to SelectStudent (CoordinatorSelectSchoolActivity)
        binding.confirmAllocation.setOnClickListener {
            val intent = Intent(this, CoordinatorSelectSchoolActivity::class.java).apply {
                // hospital details
                putExtra("hospital_email", hospitalEmail)
                putExtra("hospital_name", hospitalName)
                putExtra("hospital_contact", hospitalContact)
                putExtra("hospital_type", hospitalType)
                putExtra("hospital_address", hospitalAddress)

                // allocation details
                putExtra("allocation_id", allocationId)
                putExtra("allocation_name", allocationName)
                putExtra("allocation_section", allocationSection)
                putExtra("time_slot", timeSlot)
                putExtra("billing_info", billingInfo)
            }
            startActivity(intent)
            finish()
        }

        // ✅ Back icon if you have one in XML
        binding.btnBack?.setOnClickListener {
            finish()
        }
    }
}
