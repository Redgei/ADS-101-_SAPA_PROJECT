package com.example.sapa

import android.os.Bundle
import android.text.Html
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sapa.databinding.ActivityCoordinatorBillingBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class CoordinatorSchoolBillingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoordinatorBillingBinding
    private lateinit var adapter: CoordinatorSchoolBillingAdapter
    private val billingList = mutableListOf<BillingInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCoordinatorBillingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve the passed data (school name)
        val schoolName = intent.getStringExtra("SCHOOL_NAME") ?: ""

        // Set up the RecyclerView
        setupRecyclerView()

        binding.btnBack.setOnClickListener { finish() }

        // Fetch the billing information based on the school name
        fetchBillingInfo(schoolName)
    }

    private fun setupRecyclerView() {
        adapter = CoordinatorSchoolBillingAdapter(billingList)
        binding.recyclerBillingInfo.layoutManager = LinearLayoutManager(this)
        binding.recyclerBillingInfo.adapter = adapter
    }

    private fun fetchBillingInfo(schoolName: String) {
        val client = OkHttpClient()
        val url = "http://192.168.254.193/sapa_api/add_appointment/get_school_billing.php?school_name=$schoolName"

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@CoordinatorSchoolBillingActivity, "Failed to fetch billing info: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                runOnUiThread {
                    if (response.isSuccessful && responseBody != null) {
                        try {
                            val jsonObject = JSONObject(responseBody)
                            if (jsonObject.has("appointments")) {
                                val appointments = jsonObject.getJSONArray("appointments")
                                billingList.clear() // Clear previous data

                                // Add new data to billingList
                                for (i in 0 until appointments.length()) {
                                    val record = appointments.getJSONObject(i)

                                    // Extract the ID
                                    val id = record.optInt("id", 0)  // Default to 0 if not found

                                    // Clean HTML content
                                    val billingInfoRaw = record.optString("billing_info", "Not Available")
                                    val billingInfoCleaned = cleanHtml(billingInfoRaw)

                                    billingList.add(
                                        BillingInfo(
                                            id = id,
                                            hospitalName = record.optString("hospital_name", "Not Available"),
                                            allocationName = record.optString("allocation_name", "Not Available"),
                                            allocationSection = record.optString("allocation_section", "Not Available"),
                                            timeSlot = record.optString("time_slot", "Not Available"),
                                            billingInfo = billingInfoCleaned
                                        )
                                    )
                                }

                                adapter.updateBillingList(billingList) // Efficiently update the RecyclerView
                            } else {
                                Toast.makeText(this@CoordinatorSchoolBillingActivity, "No billing info found.", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@CoordinatorSchoolBillingActivity, "Error parsing billing info: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@CoordinatorSchoolBillingActivity, "Failed to get a valid response", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }


    // Function to clean HTML content (replace <br> and other unwanted tags)
    private fun cleanHtml(rawHtml: String): String {
        return Html.fromHtml(rawHtml).toString().replace("<br>", "\n") // Converts <br> to newline
    }
}
