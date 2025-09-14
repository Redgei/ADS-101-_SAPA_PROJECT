package com.example.sapa

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sapa.databinding.ActivityCoordinatorSchoolStudentsBinding
import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class CoordinatorSchoolStudentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoordinatorSchoolStudentsBinding
    private lateinit var adapter: CoordinatorSchoolStudentsAdapter
    private val studentList = mutableListOf<Students>()
    private val filteredList = mutableListOf<Students>()

    // A set to store unique genders, including "All" as default
    private val uniqueGenders = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoordinatorSchoolStudentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val schoolName = intent.getStringExtra("SCHOOL_NAME") ?: ""

        // Set the title dynamically to "School Name Students"
        binding.tvDashboardTitle.setText("$schoolName Students") // This will set the title in the ActionBar

        setupRecyclerView()
        fetchStudentsForSchool(schoolName)

        // Back button action
        binding.btnBack.setOnClickListener {
            onBackPressed()
        }

        // Add filter logic
        binding.editSearchStudent.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, start: Int, count: Int, after: Int) {
                // You can leave this empty if you don’t need it
            }

            override fun onTextChanged(charSequence: CharSequence?, start: Int, before: Int, count: Int) {
                // You can leave this empty if you don’t need it
            }

            override fun afterTextChanged(editable: Editable?) {
                // Trigger filter logic after text is changed
                applyFilters()
            }
        })

        // Gender dropdown item click listener
        binding.dropdownFilter.setOnItemClickListener { parent, view, position, id ->
            applyFilters()
        }
    }

    private fun setupRecyclerView() {
        // Use CoordinatorSchoolStudentsAdapter instead of StudentsAdapter
        adapter = CoordinatorSchoolStudentsAdapter(filteredList) { action, student ->
            when (action) {
                "details" -> {
                    // Pass selected student to dialog for editing
                    val dialog = CoordinatorRegisterStudentDialogFragment.newInstance(student)

                    dialog.setOnStudentUpdatedListener(object : CoordinatorRegisterStudentDialogFragment.OnStudentUpdatedListener {
                        override fun onStudentUpdated(updatedStudent: Students) {
                            updateStudentInList(updatedStudent)
                        }
                    })

                    dialog.show(supportFragmentManager, "StudentDetailsDialog")
                }
                // Inside your CoordinatorSchoolStudentsAdapter
                "bills" -> {
                    val dialog = CoordinatorStudentsBillingDialogFragment.newInstance("${student.studentFirstName} ${student.studentMiddleName} ${student.studentLastName}")
                    dialog.show(supportFragmentManager, "StudentBillingDialog")
                }

            }
        }

        // Set up RecyclerView with LinearLayoutManager and the correct adapter
        binding.recyclerStudent.layoutManager = LinearLayoutManager(this)
        binding.recyclerStudent.adapter = adapter
    }


    private fun updateStudentInList(updatedStudent: Students) {
        val index = studentList.indexOfFirst { it.id == updatedStudent.id }
        if (index != -1) {
            studentList[index] = updatedStudent
            applyFilters()  // Reapply filters to updated list
        }
    }

    private fun fetchStudentsForSchool(schoolName: String) {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url("http://192.168.254.193/sapa_api/add_student/get_all_students.php")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@CoordinatorSchoolStudentsActivity, "Failed to fetch students", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { json ->
                    try {
                        val tempList = mutableListOf<Students>()
                        val arr = JSONArray(json)

                        // Clear unique genders set to include "All" as the default option
                        uniqueGenders.clear()
                        uniqueGenders.add("All")  // Adding "All" option

                        for (i in 0 until arr.length()) {
                            val obj = arr.getJSONObject(i)
                            val studentSchool = obj.getString("school_name")

                            if (studentSchool.equals(schoolName, ignoreCase = true)) {
                                val studentGender = obj.optString("student_gender", "").trim()

                                // Add the gender to the unique set (avoiding duplicates)
                                uniqueGenders.add(studentGender)

                                tempList.add(
                                    Students(
                                        id = obj.getInt("id"),
                                        studentFirstName = obj.getString("student_first_name"),
                                        studentMiddleName = obj.optString("student_middle_name", ""),
                                        studentLastName = obj.getString("student_last_name"),
                                        studentBirthday = obj.optString("student_birthday", ""),
                                        studentGender = studentGender,
                                        studentEmail = obj.optString("student_email", ""),
                                        studentContact = obj.optString("student_contact", ""),
                                        schoolName = studentSchool,
                                        coordinatorEmail = obj.optString("coordinator_email", "")
                                    )
                                )
                            }
                        }

                        // Update the student list and the filtered list
                        runOnUiThread {
                            studentList.clear()
                            studentList.addAll(tempList)
                            filteredList.clear()
                            filteredList.addAll(tempList)
                            adapter.notifyDataSetChanged()

                            // Populate the gender dropdown with available unique genders
                            val genderList = uniqueGenders.toList()
                            val genderAdapter = ArrayAdapter(this@CoordinatorSchoolStudentsActivity, android.R.layout.simple_dropdown_item_1line, genderList)
                            binding.dropdownFilter.setAdapter(genderAdapter)

                            // Set "All" as the default selected value
                            binding.dropdownFilter.setText("All", false)  // false to not show dropdown
                        }

                    } catch (e: Exception) {
                        runOnUiThread {
                            Toast.makeText(this@CoordinatorSchoolStudentsActivity, "Parse error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }

    private fun applyFilters() {
        val filterId = binding.editSearchStudent.text.toString().trim()
        val filterGender = binding.dropdownFilter.text.toString().trim().toLowerCase()

        // If "All" is selected, filterGender will be "all", so we ignore filtering by gender
        val filtered = studentList.filter {
            // Filter by student ID (if the filterId is not empty)
            (filterId.isEmpty() || it.id.toString().contains(filterId)) &&

                    // If "All" is selected, ignore the gender filter
                    (filterGender == "all" || it.studentGender.toLowerCase() == filterGender)
        }

        filteredList.clear()
        filteredList.addAll(filtered)
        adapter.notifyDataSetChanged()
    }

}
