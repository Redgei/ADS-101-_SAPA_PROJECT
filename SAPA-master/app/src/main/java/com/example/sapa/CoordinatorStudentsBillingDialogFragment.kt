package com.example.sapa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sapa.databinding.DialogCoordinatorStudentsBillingBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class CoordinatorStudentsBillingDialogFragment : DialogFragment() {

    companion object {
        private const val ARG_STUDENT_NAME = "student_name"

        fun newInstance(studentName: String): CoordinatorStudentsBillingDialogFragment {
            val fragment = CoordinatorStudentsBillingDialogFragment()
            val bundle = Bundle()
            bundle.putString(ARG_STUDENT_NAME, studentName)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = DialogCoordinatorStudentsBillingBinding.inflate(inflater, container, false)

        // Get the full name of the student passed to the fragment
        val studentName = arguments?.getString(ARG_STUDENT_NAME) ?: ""

        // Set the student full name in the "Student Name" field
        binding.studentName.setText(studentName)

        // Set up RecyclerView for multiple billing records
        val layoutManager = LinearLayoutManager(context)
        binding.recyclerStudentBillingInfo.layoutManager = layoutManager

        // Fetch billing information for this student
        fetchBillingInfo(studentName, binding)

        // Close button
        binding.btnClose.setOnClickListener { dismiss() }

        return binding.root
    }

    private fun fetchBillingInfo(studentFullName: String, binding: DialogCoordinatorStudentsBillingBinding) {
        val client = OkHttpClient()
        val url = "http://192.168.254.193/sapa_api/add_appointment/get_billing_by_students.php?student_full_name=$studentFullName"

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                activity?.runOnUiThread {
                    Toast.makeText(context, "Failed to fetch billing info: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                activity?.runOnUiThread {
                    if (response.isSuccessful && responseBody != null) {
                        try {
                            val jsonObject = JSONObject(responseBody)
                            val billingList = mutableListOf<StudentBillingInformation>()  // List to store billing info
                            val billingRecords = jsonObject.getJSONArray("billing_records")

                            for (i in 0 until billingRecords.length()) {
                                val record = billingRecords.getJSONObject(i)

                                // Get the ID from the API response
                                val id = record.optInt("id", -1) // Use -1 as a fallback value if ID is not present

                                billingList.add(
                                    StudentBillingInformation(
                                        id = id,  // Include the ID here
                                        hospitalName = record.optString("hospital_name", "Not Available"),
                                        allocationName = record.optString("allocation_name", "Not Available"),
                                        allocationSection = record.optString("allocation_section", "Not Available"),
                                        timeSlot = record.optString("time_slot", "Not Available"),
                                        billingInfo = record.optString("billing_info", "Not Available")
                                    )
                                )
                            }

                            // Set the RecyclerView adapter with updated list including IDs
                            binding.recyclerStudentBillingInfo.adapter =
                                CoordinatorStudentsBillingAdapter(billingList)  // Pass updated list
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error parsing billing info: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Failed to get a valid response", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }


}

