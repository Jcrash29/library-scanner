package com.example.myapplication.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

data class GroupedSubjectDisplay(
    val combinedSubjects: String,
    val count: Int
)

class GroupedSubjectsAdapter(
    private val groupedSubjects: MutableList<GroupedSubjectDisplay>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<GroupedSubjectsAdapter.GroupedSubjectViewHolder>() {

    inner class GroupedSubjectViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val subjectsTextView: TextView = itemView.findViewById(R.id.subjectsTextView)
        private val countTextView: TextView = itemView.findViewById(R.id.subjectCountTextView)

        fun bind(groupedSubject: GroupedSubjectDisplay) {
            subjectsTextView.text = groupedSubject.combinedSubjects
            countTextView.text = groupedSubject.count.toString()
            itemView.setOnClickListener {
                onItemClick(groupedSubject.combinedSubjects)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupedSubjectViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_grouped_subject, parent, false)
        return GroupedSubjectViewHolder(view)
    }

    override fun onBindViewHolder(holder: GroupedSubjectViewHolder, position: Int) {
        holder.bind(groupedSubjects[position])
    }

    override fun getItemCount(): Int = groupedSubjects.size

    fun updateGroupedSubjects(newGroupedSubjects: List<GroupedSubjectDisplay>) {
        groupedSubjects.clear()
        groupedSubjects.addAll(newGroupedSubjects)
        notifyDataSetChanged()
    }
}