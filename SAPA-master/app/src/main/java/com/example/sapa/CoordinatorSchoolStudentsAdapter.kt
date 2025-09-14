package com.example.sapa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CoordinatorSchoolStudentsAdapter(
    private var studentList: List<Students>,
    private val onActionClick: (String, Students) -> Unit
) : RecyclerView.Adapter<CoordinatorSchoolStudentsAdapter.StudentViewHolder>() {

    // ViewHolder for the Student item view
    class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNumber: TextView = itemView.findViewById(R.id.txtNumber)
        val txtName: TextView = itemView.findViewById(R.id.txtStudentName)
        val btnViewDetails: ImageView = itemView.findViewById(R.id.btnViewDetails)
        val btnBills: ImageView = itemView.findViewById(R.id.btnBills)
    }

    // Create ViewHolder for each item in the RecyclerView
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    // Bind data to each view holder
    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = studentList[position]

        // Set the student ID and full name
        holder.txtNumber.text = student.id.toString()
        holder.txtName.text = "${student.studentFirstName} ${student.studentMiddleName} ${student.studentLastName}"

        // Set the click listener for the details button
        holder.btnViewDetails.setOnClickListener {
            // Corrected: Passing the correct 'student' object instead of the non-existent 'students' variable
            onActionClick("details", student)
        }

        // On click for "Bills" button (btnBills)
        holder.btnBills.setOnClickListener {
            onActionClick("bills", student)  // Send action "bills" and student data
        }
    }

    // Return the total number of items in the list
    override fun getItemCount(): Int = studentList.size

    // Update the student list and notify the adapter of data change
    fun updateList(newList: List<Students>) {
        studentList = newList
        notifyDataSetChanged()
    }
}
