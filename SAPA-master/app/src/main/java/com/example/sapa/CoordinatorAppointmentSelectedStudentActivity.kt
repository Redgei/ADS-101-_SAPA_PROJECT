package com.example.sapa

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sapa.databinding.ActivityCoordinatorAppointmentSelectedStudentBinding

class CoordinatorAppointmentSelectedStudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoordinatorAppointmentSelectedStudentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoordinatorAppointmentSelectedStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get data from intent
        val firstName = intent.getStringExtra("firstName") ?: ""
        val middleName = intent.getStringExtra("middleName") ?: ""
        val lastName = intent.getStringExtra("lastName") ?: ""
        val email = intent.getStringExtra("email") ?: ""
        val school = intent.getStringExtra("school") ?: ""
        val birthday = intent.getStringExtra("birthday") ?: ""
        val gender = intent.getStringExtra("gender") ?: ""
        val contact = intent.getStringExtra("contact") ?: ""

        // Display in input fields
        binding.studentFirstName.setText(firstName)
        binding.studentMiddleName.setText(middleName)
        binding.studentLastName.setText(lastName)
        binding.studentEmail.setText(email)
        binding.studentSchool.setText(school)
        binding.studentBirthday.setText(birthday)
        binding.studentGender.setText(gender)
        binding.studentContact.setText(contact)

        // Back button
        binding.backIcon.setOnClickListener {
            finish()
        }
    }
}
