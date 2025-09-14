package com.example.sapa

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sapa.databinding.ActivityCoordinatorSelectStudentBinding
import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class CoordinatorSelectStudentActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCoordinatorSelectStudentBinding
    private lateinit var adapter: CoordinatorSelectStudentAdapter
    private lateinit var loadingLayout: LinearLayout

    private val studentsList = mutableListOf<SelectStudents>()

    // ✅ School info
    private var selectedSchoolId: Int = -1
    private var selectedSchoolName: String? = null
    private var selectedSchoolEmail: String? = null
    private var selectedSchoolStreet: String? = null
    private var selectedSchoolCity: String? = null
    private var selectedSchoolProvince: String? = null
    private var selectedSchoolContact: String? = null
    private var selectedSchoolAddress: String? = null

    // ✅ Hospital info
    private var hospitalId: String? = null
    private var hospitalName: String? = null
    private var hospitalEmail: String? = null
    private var hospitalContact: String? = null
    private var hospitalType: String? = null
    private var hospitalProvince: String? = null
    private var hospitalCity: String? = null
    private var hospitalStreet: String? = null
    private var hospitalAddress: String? = null

    // ✅ Allocation info
    private var allocationId: String? = null
    private var allocationName: String? = null
    private var allocationSection: String? = null
    private var allocationTimeSlot: String? = null
    private var allocationBillingInfo: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoordinatorSelectStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Receive all passed data from Intent
        selectedSchoolId = intent.getIntExtra("school_id", -1)
        selectedSchoolName = intent.getStringExtra("school_name")
        selectedSchoolEmail = intent.getStringExtra("school_email")
        selectedSchoolStreet = intent.getStringExtra("school_street")
        selectedSchoolCity = intent.getStringExtra("school_city")
        selectedSchoolProvince = intent.getStringExtra("school_province")
        selectedSchoolContact = intent.getStringExtra("school_contact")
        selectedSchoolAddress = intent.getStringExtra("school_address")

        hospitalId = intent.getStringExtra("hospital_id")
        hospitalName = intent.getStringExtra("hospital_name")
        hospitalEmail = intent.getStringExtra("hospital_email")
        hospitalContact = intent.getStringExtra("hospital_contact")
        hospitalType = intent.getStringExtra("hospital_type")
        hospitalProvince = intent.getStringExtra("hospital_province")
        hospitalCity = intent.getStringExtra("hospital_city")
        hospitalStreet = intent.getStringExtra("hospital_street")
        hospitalAddress = intent.getStringExtra("hospital_address")

        allocationId = intent.getStringExtra("allocation_id")
        allocationName = intent.getStringExtra("allocation_name")
        allocationSection = intent.getStringExtra("allocation_section")
        allocationTimeSlot = intent.getStringExtra("time_slot")
        allocationBillingInfo = intent.getStringExtra("billing_info")

        setupRecycler()
        setupSearchBar()
        fetchStudents()

        binding.btnBack.setOnClickListener { onBackPressed() }

        binding.btnSubmit.setOnClickListener {
            val selectedStudents = adapter.getSelectedStudents()
            if (selectedStudents.isEmpty()) {
                Toast.makeText(this, "No students selected", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            sendSelectedStudentsToServer(selectedStudents)
        }

        binding.checkboxSelectAll.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) adapter.selectAll() else adapter.clearSelection()
        }

        binding.btnReviewAppointments.setOnClickListener {
            val selectedStudents = adapter.getSelectedStudents()

            if (selectedStudents.isEmpty()) {
                Toast.makeText(this, "Please select at least one student", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, CoordinatorAppointmentReviewActivity::class.java).apply {
                // ---------------- Hospital info ----------------

                putExtra("hospital_name", hospitalName)
                putExtra("hospital_email", hospitalEmail)
                putExtra("hospital_contact", hospitalContact)
                putExtra("hospital_type", hospitalType)
                putExtra("hospital_address", hospitalAddress) // combined address

                // ---------------- Allocation info ----------------
                putExtra("allocation_name", allocationName)
                putExtra("allocation_section", allocationSection)
                putExtra("time_slot", allocationTimeSlot)
                putExtra("billing_info", allocationBillingInfo)


                putExtra("school_name", selectedSchoolName)
                putExtra("school_email", selectedSchoolEmail)
                putExtra("school_contact", selectedSchoolContact) // if you have it
                putExtra("school_address", selectedSchoolAddress) // combined address

                // ---------------- Students JSON ----------------
                putExtra("students_json", JSONArray().apply {
                    selectedStudents.forEach { s ->
                        put(JSONObject().apply {
                            put("id", s.id)
                            put("student_name", listOf(s.studentFirstName, s.studentLastName)
                                .filter { it.isNotBlank() }
                                .joinToString(" ")) // only first + last name
                        })
                    }
                }.toString())
            }

            startActivity(intent)
        }


    }

    private fun fetchStudents() {
        val sharedPref = getSharedPreferences("SAPA_PREFS", MODE_PRIVATE)
        val coordinatorEmailSession = sharedPref.getString("coordinator_email", null)

        val client = OkHttpClient()
        val request = Request.Builder()
            .url("http://192.168.254.193/sapa_api/add_student/get_students.php")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@CoordinatorSelectStudentActivity, "Failed to fetch students", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { json ->
                    try {
                        val tempList = mutableListOf<SelectStudents>()

                        if (json.trim().startsWith("[")) {
                            val arr = JSONArray(json)
                            for (i in 0 until arr.length()) {
                                val obj = arr.getJSONObject(i)
                                val id = obj.getInt("id")
                                val firstName = obj.getString("student_first_name")
                                val middleName = obj.optString("student_middle_name", "")
                                val lastName = obj.getString("student_last_name")
                                val email = obj.optString("student_email", "")
                                val schoolName = obj.getString("school_name")
                                val birthday = obj.optString("student_birthday", "")
                                val gender = obj.optString("student_gender", "")
                                val contact = obj.optString("student_contact", "")
                                val coordinatorEmail = obj.optString("coordinator_email", "")

                                if (
                                    coordinatorEmail.equals(coordinatorEmailSession, ignoreCase = true) &&
                                    schoolName.equals(selectedSchoolName, ignoreCase = true)
                                ) {
                                    tempList.add(
                                        SelectStudents(
                                            id,
                                            firstName,
                                            middleName,
                                            lastName,
                                            email,
                                            schoolName,
                                            birthday,
                                            gender,
                                            contact
                                        )
                                    )
                                }
                            }
                        }

                        runOnUiThread {
                            studentsList.clear()
                            studentsList.addAll(tempList)
                            adapter.updateList(studentsList)
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            Toast.makeText(this@CoordinatorSelectStudentActivity, "Parse error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }

    private fun setupRecycler() {
        adapter = CoordinatorSelectStudentAdapter(studentsList)
        binding.recyclerStudent.layoutManager = LinearLayoutManager(this)
        binding.recyclerStudent.adapter = adapter
    }

    private fun setupSearchBar() {
        binding.searchId.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                val filtered = studentsList.filter {
                    it.id.toString().contains(query) ||
                            it.studentFullName.contains(query, ignoreCase = true) ||
                            it.studentEmail.contains(query, ignoreCase = true)
                }
                adapter.updateList(filtered)
            }
        })
    }

    private fun sendSelectedStudentsToServer(selectedStudents: List<SelectStudents>) {
        val client = OkHttpClient()
        val sharedPref = getSharedPreferences("SAPA_PREFS", MODE_PRIVATE)
        val coordinatorEmailSession = sharedPref.getString("coordinator_email", null)

        val formBuilder = FormBody.Builder()

        // ✅ School info: only use school_address
        formBuilder.add("school_id", selectedSchoolId.toString())
        formBuilder.add("school_name", selectedSchoolName ?: "")
        formBuilder.add("school_email", selectedSchoolEmail ?: "")
        formBuilder.add("school_contact", selectedSchoolContact ?: "")
        formBuilder.add("school_address", selectedSchoolAddress ?: "") // <-- replace province, city, street

        // ✅ Hospital info
        formBuilder.add("hospital_id", hospitalId ?: "")
        formBuilder.add("hospital_name", hospitalName ?: "")
        formBuilder.add("hospital_email", hospitalEmail ?: "")
        formBuilder.add("hospital_contact", hospitalContact ?: "")
        formBuilder.add("hospital_type", hospitalType ?: "")
        formBuilder.add("hospital_address", hospitalAddress ?: "")

        // ✅ Allocation info
        formBuilder.add("allocation_id", allocationId ?: "")
        formBuilder.add("allocation_name", allocationName ?: "")
        formBuilder.add("allocation_section", allocationSection ?: "")
        formBuilder.add("time_slot", allocationTimeSlot ?: "")
        formBuilder.add("billing_info", allocationBillingInfo ?: "")
        formBuilder.add("appointment_status", "Pending")

        // ✅ Coordinator info
        formBuilder.add("coordinator_email", coordinatorEmailSession ?: "")

        // ✅ Students JSON array
        val studentsJsonArray = JSONArray()
        for (student in selectedStudents) {
            val obj = JSONObject()
            obj.put("id", student.id)
            obj.put("first_name", student.studentFirstName)
            obj.put("middle_name", student.studentMiddleName)
            obj.put("last_name", student.studentLastName)
            obj.put("email", student.studentEmail)
            obj.put("school", student.schoolName)
            obj.put("birthday", student.studentBirthday)
            obj.put("gender", student.studentGender)
            obj.put("contact", student.studentContact)
            studentsJsonArray.put(obj)
        }
        Log.d("DEBUG_APPOINTMENT", "JSON to send: ${studentsJsonArray.toString()}")
        formBuilder.add("students", studentsJsonArray.toString())

        val formBody = formBuilder.build()

        val request = Request.Builder()
            .url("http://192.168.254.193/sapa_api/add_appointment/add_appointment.php")
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("DEBUG_APPOINTMENT", "Network failure: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@CoordinatorSelectStudentActivity, "Failed to save appointments", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                Log.d("DEBUG_APPOINTMENT", "Server response: $responseBody")

                runOnUiThread {
                    if (response.isSuccessful && responseBody != null) {
                        try {
                            val json = JSONObject(responseBody)
                            val success = json.optBoolean("success", false)
                            val message = json.optString("message", "No message")

                            if (success) {
                                Toast.makeText(this@CoordinatorSelectStudentActivity, "Appointments saved successfully", Toast.LENGTH_SHORT).show()
                                adapter.clearSelection()
                                val intent = Intent(this@CoordinatorSelectStudentActivity, CoordinatorDashboardActivity::class.java)
                                startActivity(intent)
                            } else {
                                Toast.makeText(this@CoordinatorSelectStudentActivity, "Error: $message", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@CoordinatorSelectStudentActivity, "Invalid response format", Toast.LENGTH_LONG).show()
                            Log.e("DEBUG_APPOINTMENT", "JSON parse error: ${e.message}")
                        }
                    } else {
                        Toast.makeText(this@CoordinatorSelectStudentActivity, "HTTP Error: ${response.code}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }


}
