package com.example.myapplication.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.AuthorUsage

class AuthorAdapter(
    private val authors: MutableList<AuthorUsage>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<AuthorAdapter.AuthorViewHolder>() {

    inner class AuthorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val authorTextView: TextView = itemView.findViewById(R.id.subjectTextView)
        private val numberOfBooksTextView: TextView = itemView.findViewById(R.id.numberOfBooksTextView)

        fun bind(author: AuthorUsage) {
            authorTextView.text = author.authorName
            numberOfBooksTextView.text = author.count.toString()
            itemView.setOnClickListener {
                onItemClick(author.authorName)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AuthorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject, parent, false)
        return AuthorViewHolder(view)
    }

    override fun onBindViewHolder(holder: AuthorViewHolder, position: Int) {
        holder.bind(authors[position])
    }

    override fun getItemCount(): Int = authors.size
}