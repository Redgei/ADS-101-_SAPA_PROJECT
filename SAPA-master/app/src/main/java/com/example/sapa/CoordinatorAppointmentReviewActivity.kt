package com.example.sapa

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sapa.databinding.ActivityCoordinatorReviewAppointmentsBinding
import org.json.JSONArray

class CoordinatorAppointmentReviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoordinatorReviewAppointmentsBinding
    private lateinit var adapter: CoordinatorAppointmentReviewAdapter
    private val studentList = mutableListOf<Student>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoordinatorReviewAppointmentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ---------------- Hospital ----------------
        binding.hospitalName.setText(intent.getStringExtra("hospital_name"))
        binding.hospitalEmail.setText(intent.getStringExtra("hospital_email"))
        binding.hospitalContact.setText(intent.getStringExtra("hospital_contact"))
        binding.hospitalType.setText(intent.getStringExtra("hospital_type"))
        binding.hospitalAddress.setText(intent.getStringExtra("hospital_address"))

        // ---------------- Allocation ----------------
        binding.allocationName.setText(intent.getStringExtra("allocation_name"))
        binding.allocationSection.setText(intent.getStringExtra("allocation_section"))
        binding.timeSlot.setText(intent.getStringExtra("time_slot"))
        binding.billingInfo.setText(intent.getStringExtra("billing_info"))

        // ---------------- School ----------------
        binding.schoolName.setText(intent.getStringExtra("school_name"))
        binding.schoolEmail.setText(intent.getStringExtra("school_email"))
        binding.schoolContact.setText(intent.getStringExtra("school_contact"))
        binding.schoolfullAdress.setText(intent.getStringExtra("school_address"))

        // ---------------- Back ----------------
        binding.backIcon.setOnClickListener { finish() }

        // ---------------- Submit ----------------
        binding.submitAppointment.setOnClickListener { finish() }
    }
}
