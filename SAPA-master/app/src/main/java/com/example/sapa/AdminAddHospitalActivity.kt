package com.example.sapa

import android.content.Intent
import androidx.appcompat.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sapa.databinding.ActivityAdminAddHospitalBinding

class AdminAddHospitalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAddHospitalBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAddHospitalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Dropdown for hospital type
        val hospitalTypes = listOf("Private", "Public")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, hospitalTypes)
        binding.hospitalTypeDropdown.setAdapter(adapter)

        // Restore values when navigating back
        binding.hospitalName.setText(intent.getStringExtra("hospital_name"))
        binding.hospitalEmail.setText(intent.getStringExtra("hospital_email"))
        binding.hospitalContact.setText(intent.getStringExtra("hospital_contact"))
        binding.hospitalTypeDropdown.setText(intent.getStringExtra("hospital_type"))
        binding.hospitalProvince.setText(intent.getStringExtra("hospital_province"))
        binding.hospitalCity.setText(intent.getStringExtra("hospital_city"))
        binding.hospitalStreet.setText(intent.getStringExtra("hospital_street"))


        binding.buttonNext.setOnClickListener {
            val hospitalName = binding.hospitalName.text.toString()
            val hospitalEmail = binding.hospitalEmail.text.toString()
            val hospitalContact = binding.hospitalContact.text.toString()
            val hospitalType = binding.hospitalTypeDropdown.text.toString()
            val hospitalProvince = binding.hospitalProvince.text.toString()
            val hospitalCity = binding.hospitalCity.text.toString()
            val hospitalStreet = binding.hospitalStreet.text.toString()

            if (hospitalName.isNotEmpty() && hospitalEmail.isNotEmpty() &&
                hospitalContact.isNotEmpty() && hospitalType.isNotEmpty()
            ) {
                sendHospitalDataToNextActivity(
                    hospitalName,
                    hospitalEmail,
                    hospitalContact,
                    hospitalType,
                    hospitalProvince,
                    hospitalCity,
                    hospitalStreet


                )
            } else {
                Toast.makeText(this, "Please fill out all required fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.backIcon.setOnClickListener { navigateBackToFragment() }
    }

    private fun sendHospitalDataToNextActivity(
        hospitalName: String,
        hospitalEmail: String,
        hospitalContact: String,
        hospitalType: String,
        hospitalProvince: String,
        hospitalCity: String,
        hospitalStreet: String

    ) {
        val intent = Intent(this, AdminAddHospitalBillingAllocationActivity::class.java).apply {
            putExtra("hospital_name", hospitalName)
            putExtra("hospital_email", hospitalEmail)
            putExtra("hospital_contact", hospitalContact)
            putExtra("hospital_type", hospitalType)
            putExtra("hospital_province", hospitalProvince)
            putExtra("hospital_city", hospitalCity)
            putExtra("hospital_street", hospitalStreet)

        }
        startActivityForResult(intent, 2001)
    }

    private fun navigateBackToFragment() {
        val isAnyFieldFilled = listOf(
            binding.hospitalName.text.toString(),
            binding.hospitalEmail.text.toString(),
            binding.hospitalContact.text.toString(),
            binding.hospitalTypeDropdown.text.toString(),
            binding.hospitalProvince.text.toString(),
            binding.hospitalCity.text.toString(),
            binding.hospitalStreet.text.toString()
        ).any { it.isNotBlank() }

        if (isAnyFieldFilled) {
            AlertDialog.Builder(this)
                .setTitle("Discard Changes?")
                .setMessage("You have unsaved changes. Are you sure you want to go back?")
                .setPositiveButton("Yes, discard") { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
                .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
                .show()
        } else {
            finish()
        }
    }
}
