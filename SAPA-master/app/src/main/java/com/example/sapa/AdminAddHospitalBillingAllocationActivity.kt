package com.example.sapa

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sapa.databinding.ActivityAdminAddHospitalBillingAllocationBinding
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class AdminAddHospitalBillingAllocationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAddHospitalBillingAllocationBinding
    private val allocationsList = mutableListOf<AllocationBilling>()

    // Hospital Data
    private var hospitalName: String? = null
    private var hospitalEmail: String? = null
    private var hospitalContact: String? = null
    private var hospitalType: String? = null
    private var hospitalProvince: String? = null
    private var hospitalCity: String? = null
    private var hospitalStreet: String? = null

    // Hospital ID returned from server
    private var hospitalId: Int? = null

    private var nextId = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAddHospitalBillingAllocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve hospital data
        hospitalName = intent.getStringExtra("hospital_name")
        hospitalEmail = intent.getStringExtra("hospital_email")
        hospitalContact = intent.getStringExtra("hospital_contact")
        hospitalType = intent.getStringExtra("hospital_type")
        hospitalProvince = intent.getStringExtra("hospital_province")
        hospitalCity = intent.getStringExtra("hospital_city")
        hospitalStreet = intent.getStringExtra("hospital_street")

        val allocationAdapter = AllocationAdapter(this, allocationsList)
        binding.recylerAllocation.layoutManager = LinearLayoutManager(this)
        binding.recylerAllocation.adapter = allocationAdapter

        binding.btnAddAllocation.setOnClickListener {
            val allocationName = binding.allocationName.text.toString()
            val allocationSection = binding.allocationSection.text.toString()
            val timeSlot = binding.timeSlot.text.toString()
            val billingInfo = binding.billingInfo.text.toString()

            if (allocationName.isNotEmpty() && timeSlot.isNotEmpty() && billingInfo.isNotEmpty()) {
                val newAllocation = AllocationBilling(
                    id = nextId,
                    allocationName = allocationName,
                    allocationSection = allocationSection,
                    allocationTimeSlot = timeSlot,
                    allocationBillingInfo = billingInfo,
                    hospitalId = hospitalId ?: -1
                )
                allocationsList.add(newAllocation)
                allocationAdapter.notifyItemInserted(allocationsList.size - 1)
                nextId++

                binding.allocationName.text?.clear()
                binding.allocationSection.text?.clear()
                binding.timeSlot.text?.clear()
                binding.billingInfo.text?.clear()
            } else {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSave.setOnClickListener {
            if (allocationsList.isNotEmpty()) {
                saveDataToDatabase()
            } else {
                Toast.makeText(this, "No allocations to save", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnBack.setOnClickListener { finishWithResult() }
    }

    private fun finishWithResult() {
        val resultIntent = Intent().apply {
            putExtra("hospital_name", hospitalName)
            putExtra("hospital_email", hospitalEmail)
            putExtra("hospital_contact", hospitalContact)
            putExtra("hospital_type", hospitalType)
            putExtra("hospital_province", hospitalProvince)
            putExtra("hospital_city", hospitalCity)
            putExtra("hospital_street", hospitalStreet)

        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    private fun saveDataToDatabase() {
        val client = OkHttpClient()

        val hospitalFormBody = FormBody.Builder()
            .add("hospital_name", hospitalName.orEmpty())
            .add("hospital_email", hospitalEmail.orEmpty())
            .add("hospital_contact", hospitalContact.orEmpty())
            .add("hospital_type", hospitalType.orEmpty())
            .add("hospital_province", hospitalProvince.orEmpty())
            .add("hospital_city", hospitalCity.orEmpty())
            .add("hospital_street", hospitalStreet.orEmpty())

            .build()

        val hospitalRequest = Request.Builder()
            .url("http://192.168.254.193/sapa_api/add_hospital/add_hospital.php")
            .post(hospitalFormBody)
            .build()

        client.newCall(hospitalRequest).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@AdminAddHospitalBillingAllocationActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
                Log.d("HospitalResponse", responseData ?: "")

                val json = JSONObject(responseData ?: "{}")
                hospitalId = json.optInt("hospital_id", -1)

                if (hospitalId != null && hospitalId!! > 0) {
                    saveAllocations(client, hospitalId!!)
                } else {
                    runOnUiThread {
                        Toast.makeText(this@AdminAddHospitalBillingAllocationActivity, "Failed to get Hospital ID", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    private fun saveAllocations(client: OkHttpClient, hospitalId: Int) {
        var successCount = 0
        var failedCount = 0

        allocationsList.forEach { allocation ->
            val allocationFormBody = FormBody.Builder()
                .add("allocation_name", allocation.allocationName)
                .add("allocation_section", allocation.allocationSection)
                .add("time_slot", allocation.allocationTimeSlot)
                .add("billing_info", allocation.allocationBillingInfo)
                .add("hospital_email", hospitalEmail.orEmpty()) // send email
                .add("hospital_id", hospitalId.toString())      // send id
                .build()


            val allocationRequest = Request.Builder()
                .url("http://192.168.254.193/sapa_api/add_hospital/add_allocation_billing.php")
                .post(allocationFormBody)
                .build()

            client.newCall(allocationRequest).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    failedCount++
                    checkCompletion(successCount, failedCount)
                }

                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) successCount++ else failedCount++
                    checkCompletion(successCount, failedCount)
                }

                fun checkCompletion(success: Int, fail: Int) {
                    if (success + fail == allocationsList.size) {
                        runOnUiThread {
                            Toast.makeText(
                                this@AdminAddHospitalBillingAllocationActivity,
                                "Saved $success out of ${allocationsList.size} allocations",
                                Toast.LENGTH_SHORT
                            ).show()
                            navigateBackToAdminHospitalFragment()
                        }
                    }
                }
            })
        }
    }

    private fun navigateBackToAdminHospitalFragment() {
        val intent = Intent(this, AdminDashboardActivity::class.java).apply {
            putExtra("show_fragment", "AdminHospitalFragment")
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}
