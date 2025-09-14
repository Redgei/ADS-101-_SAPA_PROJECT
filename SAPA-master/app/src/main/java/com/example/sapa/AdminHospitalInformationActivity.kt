package com.example.sapa

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sapa.databinding.ActivityAdminHospitalInformationBinding
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class AdminHospitalInformationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminHospitalInformationBinding
    private var isEditing = false
    private var selectedAllocationId: Int? = null
    private var hospitalId: Int = -1
    private var originalAllocation: HospitalAllocation? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminHospitalInformationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Prevent double spaces in inputs
        preventDoubleSpaces(binding.allocationName)
        preventDoubleSpaces(binding.allocationSection)
        preventDoubleSpaces(binding.timeSlot)
        preventDoubleSpaces(binding.hospitalName)
        preventDoubleSpaces(binding.hospitalEmail)
        preventDoubleSpaces(binding.hospitalProvince)
        preventDoubleSpaces(binding.hospitalCity)
        preventDoubleSpaces(binding.hospitalStreet)

        // Load hospital info from intent
        loadHospitalInfo()

        // Disable allocation inputs if empty
        disableAllocationFieldsIfEmpty()

        // Set fields initially non-editable
        setFieldsEditable(false)

        // Back button
        binding.backIcon.setOnClickListener { finish() }

        // Edit/Save hospital info
        binding.editButton.setOnClickListener { handleEditButtonClick() }

        // Clear allocation button
        binding.clearAllocation.setOnClickListener { clearAllocationFields() }

        // Update allocation button
        binding.updateAllocation.setOnClickListener {
            if (selectedAllocationId == null) {
                Toast.makeText(this, "Please select an allocation to update", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            updateAllocation()
        }

        // Fetch hospital allocations
        fetchHospitalAllocations()
    }

    // ------------------- HOSPITAL INFO -------------------

    private fun loadHospitalInfo() {
        hospitalId = intent.getIntExtra("hospitalId", -1)
        binding.hospitalName.setText(intent.getStringExtra("hospitalName"))
        binding.hospitalEmail.setText(intent.getStringExtra("hospitalEmail"))
        binding.hospitalContact.setText(intent.getStringExtra("contact"))
        binding.hospitalType.setText(intent.getStringExtra("type"))
        binding.hospitalProvince.setText(intent.getStringExtra("province"))
        binding.hospitalCity.setText(intent.getStringExtra("city"))
        binding.hospitalStreet.setText(intent.getStringExtra("street"))

    }

    private fun disableAllocationFieldsIfEmpty() {
        if (binding.allocationName.text!!.isNullOrBlank() &&
            binding.allocationSection.text!!.isNullOrBlank() &&
            binding.timeSlot.text!!.isNullOrBlank() &&
            binding.billingInfo.text!!.isNullOrBlank()
        ) {
            binding.allocationName.isEnabled = false
            binding.allocationSection.isEnabled = false
            binding.timeSlot.isEnabled = false
            binding.billingInfo.isEnabled = false
        }
    }

    private fun handleEditButtonClick() {
        if (isEditing) {
            showConfirmationDialog()
        } else {
            setFieldsEditable(true)
            binding.editButton.text = "Update Changes"
            isEditing = true
        }
    }

    private fun hasHospitalInfoChanged(): Boolean {
        return binding.hospitalName.text.toString() != intent.getStringExtra("hospitalName") ||
                binding.hospitalEmail.text.toString() != intent.getStringExtra("hospitalEmail") ||
                binding.hospitalContact.text.toString() != intent.getStringExtra("contact") ||
                binding.hospitalType.text.toString() != intent.getStringExtra("type") ||
                binding.hospitalProvince.text.toString() != intent.getStringExtra("province") ||
                binding.hospitalCity.text.toString() != intent.getStringExtra("city") ||
                binding.hospitalStreet.text.toString() != intent.getStringExtra("street")

    }

    private fun setFieldsEditable(editable: Boolean) {
        binding.hospitalName.isEnabled = editable
        binding.hospitalEmail.isEnabled = editable
        binding.hospitalContact.isEnabled = editable
        binding.hospitalType.isEnabled = editable
        binding.hospitalProvince.isEnabled = editable
        binding.hospitalCity.isEnabled = editable
        binding.hospitalStreet.isEnabled = editable

    }

    private fun showConfirmationDialog() {
        if (!hasHospitalInfoChanged()) {
            Toast.makeText(this, "No changes detected", Toast.LENGTH_SHORT).show()
            setFieldsEditable(false)
            binding.editButton.text = "Edit Hospital Information"
            isEditing = false
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirm Update")
            .setMessage("Are you sure you want to save the changes?")
            .setPositiveButton("Yes") { _, _ -> updateHospitalInfo() }
            .setNegativeButton("No", null)
            .show()
    }

    private fun checkEmailExists(email: String, callback: (exists: Boolean) -> Unit) {
        val url = "http://192.168.254.193/sapa_api/add_hospital/check_email_exists.php"
        val client = OkHttpClient()

        val formBody = FormBody.Builder()
            .add("hospital_email", email)
            .build()

        val request = Request.Builder().url(url).post(formBody).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@AdminHospitalInformationActivity, "Network error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                callback(false)
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { responseBody ->
                    try {
                        val json = JSONObject(responseBody)
                        val exists = json.optBoolean("exists", false)
                        runOnUiThread { callback(exists) }
                    } catch (e: Exception) {
                        runOnUiThread { callback(false) }
                    }
                } ?: runOnUiThread { callback(false) }
            }
        })
    }

    private fun updateHospitalInfo() {
        val email = binding.hospitalEmail.text.toString().trim()

        checkEmailExists(email) { exists ->
            if (exists && email != intent.getStringExtra("hospital_email")) {
                Toast.makeText(this, "Email already exists", Toast.LENGTH_LONG).show()
                return@checkEmailExists
            }

            val url = "http://192.168.254.193/sapa_api/add_hospital/update_hospital_info.php"
            val client = OkHttpClient()
            val json = JSONObject().apply {
                put("hospitalId", hospitalId)
                put("hospitalName", binding.hospitalName.text.toString())
                put("hospitalEmail", email)
                put("contact", binding.hospitalContact.text.toString())
                put("city", binding.hospitalCity.text.toString())
                put("type", binding.hospitalType.text.toString())
                put("street", binding.hospitalStreet.text.toString())
                put("province", binding.hospitalProvince.text.toString())
            }

            val requestBody = RequestBody.create(
                "application/json; charset=utf-8".toMediaTypeOrNull(),
                json.toString()
            )

            val request = Request.Builder().url(url).post(requestBody).build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this@AdminHospitalInformationActivity, "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    response.body?.string()?.let { responseBody ->
                        val obj = JSONObject(responseBody)
                        runOnUiThread {
                            if (obj.optBoolean("success")) {
                                Toast.makeText(this@AdminHospitalInformationActivity, "Hospital info updated!", Toast.LENGTH_SHORT).show()
                                setFieldsEditable(false)
                                binding.editButton.text = "Edit"
                                isEditing = false
                            } else {
                                Toast.makeText(this@AdminHospitalInformationActivity, obj.optString("message"), Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            })
        }
    }

    // ------------------- ALLOCATION -------------------

    private fun fetchHospitalAllocations() {
        val url = "http://192.168.254.193/sapa_api/add_hospital/get_allocation_by_hospital.php"
        val client = OkHttpClient()

        val formBody = FormBody.Builder()
            .add("hospital_id", hospitalId.toString())
            .build()

        val request = Request.Builder().url(url).post(formBody).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) { /* handle */ }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { responseData ->
                    val allocationList = mutableListOf<HospitalAllocation>()
                    val jsonArray = JSONObject(responseData).optJSONArray("allocations") ?: JSONArray()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        allocationList.add(
                            HospitalAllocation(
                                id = obj.getInt("id"),
                                allocationName = obj.getString("allocation_name"),
                                allocationSection = obj.getString("allocation_section"),
                                timeSlot = obj.getString("time_slot"),
                                billingInfo = obj.getString("billing_info")
                            )
                        )
                    }

                    runOnUiThread {
                        binding.recylerHospitalAllocation.layoutManager = LinearLayoutManager(this@AdminHospitalInformationActivity)
                        binding.recylerHospitalAllocation.adapter = AdminHospitalInformationActivityAdapter(
                            allocationList,
                            onDelete = { allocation -> deleteAllocation(allocation) },
                            onEdit = { allocation -> editAllocation(allocation) }
                        )
                    }
                }
            }
        })
    }

    private fun editAllocation(allocation: HospitalAllocation) {
        binding.allocationName.setText(allocation.allocationName)
        binding.allocationSection.setText(allocation.allocationSection)
        binding.timeSlot.setText(allocation.timeSlot)
        binding.billingInfo.setText(allocation.billingInfo)
        selectedAllocationId = allocation.id
        originalAllocation = allocation

        binding.allocationName.isEnabled = true
        binding.allocationSection.isEnabled = true
        binding.timeSlot.isEnabled = true
        binding.billingInfo.isEnabled = true
    }

    private fun hasAllocationChanged(): Boolean {
        val alloc = originalAllocation ?: return true
        return alloc.allocationName != binding.allocationName.text.toString() ||
                alloc.allocationSection != binding.allocationSection.text.toString() ||
                alloc.timeSlot != binding.timeSlot.text.toString() ||
                alloc.billingInfo != binding.billingInfo.text.toString()
    }

    private fun updateAllocation() {
        if (selectedAllocationId == null) {
            Toast.makeText(this, "Please select an allocation to update", Toast.LENGTH_SHORT).show()
            return
        }

        val name = binding.allocationName.text.toString().trim()
        val section = binding.allocationSection.text.toString().trim()
        val time = binding.timeSlot.text.toString().trim()
        val billing = binding.billingInfo.text.toString().trim()

        when {
            name.isEmpty() -> { Toast.makeText(this, "Allocation Name is required", Toast.LENGTH_SHORT).show(); return }
            section.isEmpty() -> { Toast.makeText(this, "Allocation Section is required", Toast.LENGTH_SHORT).show(); return }
            time.isEmpty() -> { Toast.makeText(this, "Time Slot is required", Toast.LENGTH_SHORT).show(); return }
            billing.isEmpty() -> { Toast.makeText(this, "Billing Info is required", Toast.LENGTH_SHORT).show(); return }
        }

        if (!hasAllocationChanged()) {
            Toast.makeText(this, "No changes detected", Toast.LENGTH_SHORT).show()
            return
        }

        fun String.normalize(): String = this.lowercase().replace("\\s+".toRegex(), "").trim()
        val newSection = section.normalize()
        val allocations = (binding.recylerHospitalAllocation.adapter as? AdminHospitalInformationActivityAdapter)?.getAllocations() ?: emptyList()
        val duplicate = allocations.any { it.allocationSection.normalize() == newSection && it.id != selectedAllocationId }

        if (duplicate) {
            Toast.makeText(this, "Allocation section already exists. Update aborted.", Toast.LENGTH_LONG).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirm Update")
            .setMessage("Are you sure you want to update allocation?")
            .setPositiveButton("Yes") { _, _ -> performAllocationUpdate(name, section, time, billing) }
            .setNegativeButton("No", null)
            .show()
    }

    private fun performAllocationUpdate(name: String, section: String, time: String, billing: String) {
        val url = "http://192.168.254.193/sapa_api/add_hospital/update_allocation.php"
        val client = OkHttpClient()
        val json = JSONObject().apply {
            put("id", selectedAllocationId)
            put("allocation_name", name)
            put("allocation_section", section)
            put("time_slot", time)
            put("billing_info", billing)
        }

        val requestBody = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder().url(url).post(requestBody).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@AdminHospitalInformationActivity, "Failed to update", Toast.LENGTH_SHORT).show() }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { responseBody ->
                    val obj = JSONObject(responseBody)
                    runOnUiThread {
                        if (obj.optBoolean("success")) {
                            Toast.makeText(this@AdminHospitalInformationActivity, "Updated successfully", Toast.LENGTH_SHORT).show()
                            fetchHospitalAllocations()
                            clearAllocationFields()
                            selectedAllocationId = null
                            originalAllocation = null
                        } else {
                            Toast.makeText(this@AdminHospitalInformationActivity, obj.optString("message"), Toast.LENGTH_LONG).show()
                        }
                    }
                } ?: runOnUiThread { Toast.makeText(this@AdminHospitalInformationActivity, "No response from server", Toast.LENGTH_SHORT).show() }
            }
        })
    }

    private fun clearAllocationFields() {
        binding.allocationName.text?.clear()
        binding.allocationSection.text?.clear()
        binding.timeSlot.text?.clear()
        binding.billingInfo.text?.clear()
        binding.allocationName.isEnabled = false
        binding.allocationSection.isEnabled = false
        binding.timeSlot.isEnabled = false
        binding.billingInfo.isEnabled = false
    }

    private fun deleteAllocation(allocation: HospitalAllocation) {
        val url = "http://192.168.254.193/sapa_api/add_hospital/delete_allocation.php"
        val client = OkHttpClient()
        val formBody = FormBody.Builder().add("id", allocation.id.toString()).build()
        val request = Request.Builder().url(url).post(formBody).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@AdminHospitalInformationActivity, "Failed to delete", Toast.LENGTH_SHORT).show() }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@AdminHospitalInformationActivity, "Deleted successfully", Toast.LENGTH_SHORT).show()
                        (binding.recylerHospitalAllocation.adapter as? AdminHospitalInformationActivityAdapter)?.removeAllocation(allocation)
                    } else {
                        Toast.makeText(this@AdminHospitalInformationActivity, "Failed to delete", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    // ------------------- HELPER -------------------

    private fun preventDoubleSpaces(editText: EditText) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                s?.let {
                    val text = it.toString()
                    if (text.contains("  ")) {
                        val corrected = text.replace("  ", " ")
                        editText.setText(corrected)
                        editText.setSelection(corrected.length)
                    }
                }
            }
        })
    }
}
