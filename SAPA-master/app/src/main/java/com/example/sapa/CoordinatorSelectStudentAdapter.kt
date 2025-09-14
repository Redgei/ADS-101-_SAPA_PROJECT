package com.example.sapa

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.widget.ImageView


data class SelectStudents(
    val id: Int,
    val studentFirstName: String,
    val studentMiddleName: String,
    val studentLastName: String,
    val studentEmail: String,
    val schoolName: String,
    val studentBirthday: String,
    val studentGender: String,
    val studentContact: String
) {
    val studentFullName: String
        get() = listOf(studentFirstName, studentMiddleName, studentLastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
}


class CoordinatorSelectStudentAdapter(
    private var studentsList: List<SelectStudents>
) : RecyclerView.Adapter<CoordinatorSelectStudentAdapter.StudentsViewHolder>() {

    private val selectedStudents = mutableSetOf<SelectStudents>()

    class StudentsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNumber: TextView = itemView.findViewById(R.id.txtNumber)
        val txtName: TextView = itemView.findViewById(R.id.txtStudentName)
        val checkbox: CheckBox = itemView.findViewById(R.id.checkboxSelectStudent)
        val btnSelect: ImageView = itemView.findViewById(R.id.btnSelect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_select_student, parent, false)
        return StudentsViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentsViewHolder, position: Int) {
        val student = studentsList[position]

        holder.txtNumber.text = student.id.toString()
        holder.txtName.text = student.studentFullName

        // Remove previous listener to avoid flicker
        holder.checkbox.setOnCheckedChangeListener(null)
        holder.checkbox.isChecked = selectedStudents.contains(student)

        // Checkbox logic
        holder.checkbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedStudents.add(student) else selectedStudents.remove(student)
        }

        // Toggle checkbox when clicking row
        holder.itemView.setOnClickListener {
            holder.checkbox.isChecked = !holder.checkbox.isChecked
        }

        // 👉 Select button → open details activity
        holder.btnSelect.setOnClickListener {
            val intent = Intent(holder.itemView.context, CoordinatorAppointmentSelectedStudentActivity::class.java).apply {
                putExtra("id", student.id)
                putExtra("firstName", student.studentFirstName)
                putExtra("middleName", student.studentMiddleName)
                putExtra("lastName", student.studentLastName)
                putExtra("email", student.studentEmail)
                putExtra("school", student.schoolName)
                putExtra("birthday", student.studentBirthday)
                putExtra("gender", student.studentGender)
                putExtra("contact", student.studentContact)
            }
            holder.itemView.context.startActivity(intent)
        }



    }

    override fun getItemCount(): Int = studentsList.size

    fun updateList(newList: List<SelectStudents>) {
        studentsList = newList
        selectedStudents.clear()
        notifyDataSetChanged()
    }

    fun getSelectedStudents(): List<SelectStudents> = selectedStudents.toList()

    fun selectAll() {
        selectedStudents.clear()
        selectedStudents.addAll(studentsList)
        notifyDataSetChanged()
    }

    fun clearSelection() {
        selectedStudents.clear()
        notifyDataSetChanged()
    }

    fun isAllSelected(): Boolean =
        studentsList.isNotEmpty() && selectedStudents.size == studentsList.size
}