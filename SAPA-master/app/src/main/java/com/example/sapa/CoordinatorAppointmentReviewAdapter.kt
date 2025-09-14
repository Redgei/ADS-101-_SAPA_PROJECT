package com.example.sapa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class Student(
    val id: Int,
    val studentName: String,
)

class CoordinatorAppointmentReviewAdapter(
    private val students: List<Student>
) : RecyclerView.Adapter<CoordinatorAppointmentReviewAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNumber: TextView = view.findViewById(R.id.txtNumber)
        val txtStudentName: TextView = view.findViewById(R.id.txtStudentName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review_students, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val student = students[position]
        holder.txtNumber.text = student.id.toString()
        holder.txtStudentName.text = student.studentName
    }

    override fun getItemCount(): Int = students.size
}
