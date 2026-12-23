package com.example.myapplication.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.SubjectUsage

class SubjectsAdapter(
    private val subjects: MutableList<SubjectUsage>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<SubjectsAdapter.SubjectViewHolder>() {

    inner class SubjectViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val subjectTextView: TextView = itemView.findViewById(R.id.subjectTextView)
        private val numberOfBooksTextView: TextView = itemView.findViewById(R.id.numberOfBooksTextView)

        fun bind(subjects : SubjectUsage) {
            subjectTextView.text = subjects.subjectName
            numberOfBooksTextView.text = subjects.count.toString()
            itemView.setOnClickListener {
                onItemClick(subjects.subjectName)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubjectViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject, parent, false) // Use item_subject.xml here
        return SubjectViewHolder(view)
    }

    override fun onBindViewHolder(holder: SubjectViewHolder, position: Int) {
        holder.bind(subjects[position])
    }

    override fun getItemCount(): Int = subjects.size
}