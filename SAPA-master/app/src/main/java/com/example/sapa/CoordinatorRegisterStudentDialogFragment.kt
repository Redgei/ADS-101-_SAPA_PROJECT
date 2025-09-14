package com.example.sapa

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Patterns
import android.view.*
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.sapa.databinding.DialogCoordinatorRegisterStudentBinding
import com.google.android.material.textfield.TextInputEditText
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.util.*

class CoordinatorRegisterStudentDialogFragment : DialogFragment() {

    private var _binding: DialogCoordinatorRegisterStudentBinding? = null
    private val binding get() = _binding!!
    private val client = OkHttpClient()

    interface OnStudentAddedListener {
        fun onStudentAdded(newStudent: Students)
    }

    interface OnStudentUpdatedListener {
        fun onStudentUpdated(updatedStudent: Students)
    }

    private var addListener: OnStudentAddedListener? = null
    private var updateListener: OnStudentUpdatedListener? = null

    fun setOnStudentAddedListener(listener: OnStudentAddedListener) {
        this.addListener = listener
    }

    fun setOnStudentUpdatedListener(listener: OnStudentUpdatedListener) {
        this.updateListener = listener
    }

    private lateinit var spinnerDialog: Dialog
    private var spinnerMessageView: TextView? = null
    private var isEditMode = false
    private var editStudentId: Int = -1

    companion object {
        fun newInstance(student: Students?): CoordinatorRegisterStudentDialogFragment {
            val fragment = CoordinatorRegisterStudentDialogFragment()
            val args = Bundle()
            student?.let {
                args.putInt("id", it.id)
                args.putString("first_name", it.studentFirstName)
                args.putString("middle_name", it.studentMiddleName)
                args.putString("last_name", it.studentLastName)
                args.putString("birthday", it.studentBirthday)
                args.putString("gender", it.studentGender)
                args.putString("email", it.studentEmail)
                args.putString("contact", it.studentContact)
                args.putString("school_name", it.schoolName)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_NoActionBar)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogCoordinatorRegisterStudentBinding.inflate(inflater, container, false)

        createSpinnerDialog()
        setupFields()
        fetchApprovedSchools()

        return binding.root
    }

    private fun setupFields() {
        // Check if editing
        arguments?.let {
            if (it.containsKey("id")) {
                isEditMode = true
                editStudentId = it.getInt("id")
                binding.studentFirstName.setText(it.getString("first_name"))
                binding.studentMiddleName.setText(it.getString("middle_name"))
                binding.studentLastName.setText(it.getString("last_name"))
                binding.studentBirthday.setText(it.getString("birthday"))
                binding.studentGender.setText(it.getString("gender"))
                binding.studentEmail.setText(it.getString("email"))
                binding.studentContact.setText(it.getString("contact"))
                binding.schoolName.setText(it.getString("school_name"), false)
                binding.btnAdd.text = "Update"

                if (it.getString("gender")?.equals("Male", true) == false &&
                    it.getString("gender")?.equals("Female", true) == false) {
                    binding.studentOtherGender.editText?.setText(it.getString("gender"))
                    binding.studentOtherGender.visibility = View.VISIBLE
                }
            }
        }

        binding.btnBack.setOnClickListener { dismiss() }
        binding.btnAdd.setOnClickListener {
            if (isEditMode) updateStudent() else saveStudent()
        }

        // Auto format name fields
        formatField(binding.studentFirstName)
        formatField(binding.studentMiddleName)
        formatField(binding.studentLastName)

        // Contact input filter
        binding.studentContact.filters = arrayOf(InputFilter.LengthFilter(11))

        // Email validation
        binding.studentEmail.addTextChangedListener(SimpleTextWatcher { s ->
            binding.studentEmail.error =
                if (s.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(s).matches()) null else "Invalid email"
        })

        // Contact validation
        binding.studentContact.addTextChangedListener(SimpleTextWatcher { s ->
            binding.studentContact.error =
                if (!s.matches(Regex("^09[0-9]{9}$"))) "Must start with 09 and be 11 digits" else null
        })

        // Birthday picker
        binding.studentBirthday.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(requireContext(),
                { _, y, m, d -> binding.studentBirthday.setText(String.format("%04d-%02d-%02d", y, m + 1, d)) },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePicker.show()
        }

        // Gender dropdown
        val genders = listOf("Male", "Female", "Other")
        val genderAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, genders)
        binding.studentGender.setAdapter(genderAdapter)
        binding.studentGender.setOnItemClickListener { _, _, pos, _ ->
            binding.studentOtherGender.visibility = if (genders[pos] == "Other") View.VISIBLE else View.GONE
        }
    }

    private fun formatField(field: TextInputEditText) {
        field.addTextChangedListener(SimpleTextWatcher { s ->
            if (s.isNotEmpty()) {
                val formatted = s.lowercase(Locale.getDefault())
                    .split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.titlecase(Locale.getDefault()) } }
                if (formatted != s) {
                    field.setText(formatted)
                    field.setSelection(formatted.length)
                }
            }
        })
    }

    private fun createSpinnerDialog() {
        spinnerDialog = Dialog(requireContext())
        spinnerDialog.setContentView(R.layout.coordinator_dialog_spinner)
        spinnerDialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        spinnerDialog.setCancelable(false)
        spinnerDialog.window?.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        spinnerDialog.window?.setGravity(Gravity.CENTER)
        spinnerMessageView = spinnerDialog.findViewById(R.id.progressMessage)
    }

    private fun showSpinner(message: String) {
        spinnerMessageView?.text = message
        spinnerDialog.show()
    }

    private fun fetchApprovedSchools() {
        val request = Request.Builder()
            .url("http://192.168.254.193/sapa_api/add_school/get_schools.php")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                requireActivity().runOnUiThread {
                    spinnerDialog.dismiss()
                    Toast.makeText(requireContext(), "Failed to load schools", Toast.LENGTH_SHORT).show()
                    dismiss()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                requireActivity().runOnUiThread {
                    if (!responseBody.isNullOrEmpty()) {
                        try {
                            val jsonArray = org.json.JSONArray(responseBody)
                            val sharedPref = requireActivity().getSharedPreferences("SAPA_PREFS", Context.MODE_PRIVATE)
                            val sessionEmail = sharedPref.getString("coordinator_email", "") ?: ""
                            val schools = mutableListOf<String>()
                            for (i in 0 until jsonArray.length()) {
                                val obj = jsonArray.getJSONObject(i)
                                val status = obj.getString("school_status")
                                if (status.equals("approved", true) &&
                                    obj.getString("coordinator_email").equals(sessionEmail, true)) {
                                    schools.add(obj.getString("school_name"))
                                }
                            }

                            if (schools.isNotEmpty()) {
                                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, schools)
                                binding.schoolName.setAdapter(adapter)
                            } else {
                                Toast.makeText(requireContext(), "No schools available", Toast.LENGTH_LONG).show()
                                dismiss()
                            }

                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Invalid school data", Toast.LENGTH_SHORT).show()
                            dismiss()
                        }
                    } else {
                        Toast.makeText(requireContext(), "Empty response from server", Toast.LENGTH_SHORT).show()
                        dismiss()
                    }
                }
            }
        })
    }

    private fun saveStudent() {
        val student = gatherStudentData() ?: return
        showSpinner("Adding student...")

        val formBody = FormBody.Builder()
            .add("student_first_name", student.studentFirstName)
            .add("student_middle_name", student.studentMiddleName)
            .add("student_last_name", student.studentLastName)
            .add("student_birthday", student.studentBirthday)
            .add("student_gender", student.studentGender)
            .add("school_name", student.schoolName)
            .add("student_email", student.studentEmail)
            .add("student_contact", student.studentContact)
            .add("coordinator_email", student.coordinatorEmail)
            .build()

        val request = Request.Builder()
            .url("http://192.168.254.193/sapa_api/add_student/add_student.php")
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                requireActivity().runOnUiThread {
                    spinnerDialog.dismiss()
                    Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                requireActivity().runOnUiThread {
                    spinnerDialog.dismiss()
                    if (!responseBody.isNullOrEmpty()) {
                        try {
                            val json = JSONObject(responseBody)
                            val message = json.getString("message")
                            if (json.getString("response") == "success") {
                                val newStudent = student.copy(id = json.getInt("id"))
                                addListener?.onStudentAdded(newStudent)
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                                dismiss()
                            } else {
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Invalid response", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }

    private fun updateStudent() {
        val student = gatherStudentData() ?: return
        showSpinner("Updating student...")

        val formBody = FormBody.Builder()
            .add("id", editStudentId.toString())
            .add("student_first_name", student.studentFirstName)
            .add("student_middle_name", student.studentMiddleName)
            .add("student_last_name", student.studentLastName)
            .add("student_birthday", student.studentBirthday)
            .add("student_gender", student.studentGender)
            .add("school_name", student.schoolName)
            .add("student_email", student.studentEmail)
            .add("student_contact", student.studentContact)
            .build()

        val request = Request.Builder()
            .url("http://192.168.254.193/sapa_api/add_student/update_student.php")
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                requireActivity().runOnUiThread {
                    spinnerDialog.dismiss()
                    Toast.makeText(requireContext(), "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                requireActivity().runOnUiThread {
                    spinnerDialog.dismiss()
                    if (!responseBody.isNullOrEmpty()) {
                        try {
                            val json = JSONObject(responseBody)
                            val message = json.getString("message")
                            if (json.getString("response") == "success") {
                                val updatedStudent = student.copy(id = editStudentId)
                                updateListener?.onStudentUpdated(updatedStudent)
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                                dismiss()
                            } else {
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Invalid server response", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }

    private fun gatherStudentData(): Students? {
        val first = binding.studentFirstName.text.toString().trim()
        val middle = binding.studentMiddleName.text.toString().trim()
        val last = binding.studentLastName.text.toString().trim()
        val birthday = binding.studentBirthday.text.toString().trim()
        val gender = binding.studentGender.text.toString().trim()
        val otherGender = binding.studentOtherGender.isSelected.toString().trim()
        val school = binding.schoolName.text.toString().trim()
        val email = binding.studentEmail.text.toString().trim()
        val contact = binding.studentContact.text.toString().trim()
        val sharedPref = requireActivity().getSharedPreferences("SAPA_PREFS", Context.MODE_PRIVATE)
        val coordinatorEmail = sharedPref.getString("coordinator_email", "") ?: ""

        if (first.isEmpty() || last.isEmpty() || birthday.isEmpty() || gender.isEmpty() ||
            school.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            Toast.makeText(requireContext(), "All required fields must be filled", Toast.LENGTH_SHORT).show()
            return null
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(requireContext(), "Invalid email format", Toast.LENGTH_SHORT).show()
            return null
        }

        if (!contact.matches(Regex("^09[0-9]{9}$"))) {
            Toast.makeText(requireContext(), "Contact must start with 09 and be 11 digits", Toast.LENGTH_SHORT).show()
            return null
        }

        val finalGender = if (gender == "Other") otherGender else gender

        return Students(
            id = -1,
            studentFirstName = first,
            studentMiddleName = middle,
            studentLastName = last,
            studentBirthday = birthday,
            studentGender = finalGender,
            studentEmail = email,
            studentContact = contact,
            schoolName = school,
            coordinatorEmail = coordinatorEmail
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class SimpleTextWatcher(val after: (String) -> Unit) : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            after.invoke(s?.toString()?.trim() ?: "")
        }
    }
}
