package com.example.myapplication.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.database.BookDatabase
import com.example.myapplication.data.repository.BookRepository
import com.example.myapplication.databinding.ActivitySetSubjectBinding
import com.example.myapplication.ui.main.SubjectsAdapter
import com.example.myapplication.ui.viewmodel.BookViewModel
import com.example.myapplication.ui.viewmodel.BookViewModelFactory
import com.example.myapplication.data.model.SubjectUsage

class SetSubjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetSubjectBinding

    private val bookViewModel: BookViewModel by viewModels {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(this).bookDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        // Use ViewBinding to inflate the layout
        binding = ActivitySetSubjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val subjectType = intent.getStringExtra("subjectType") // TOP, MIDDLE, BOTTOM
        val currentSubject = intent.getStringExtra("currentSubject") // Current subject name
        val thisBooksSubjects = intent.getStringArrayListExtra("allSubjects") // List of all subjects

        val subjectsForType: LiveData<List<SubjectUsage>> = when (subjectType) {
            "TOP" -> bookViewModel.getAllTopSubjectUsage("", "")
            "MIDDLE" -> bookViewModel.getAllMiddleSubjectUsage("", "")
            "BOTTOM" -> bookViewModel.getAllBottomSubjectUsage("", "")
            else -> bookViewModel.getAllSubjects()
        }
        initializeRecyclerViewForAllBooks(subjectsForType)

        // Get the edit text box: selectedSubjectEditText
        val selectedSubjectEditText = binding.selectedSubjectEditText

        // Set initial text for subject position
        binding.subjectPositionTextView.text = subjectType

        // Initialize RecyclerView
        if (thisBooksSubjects != null) {
            initializeRecyclerViewForThisBooksSubjects(thisBooksSubjects)
        }
        // Set up listeners for buttons
        binding.acceptButton.setOnClickListener {
            // Handle Accept button click
            val selectedSubject = selectedSubjectEditText.text.toString().uppercase()
            selectedSubjectEditText.setText(selectedSubject)
            val resultIntent = Intent().apply {
                putExtra("selectedSubject", selectedSubject)
                putExtra("subjectType", subjectType)
            }
            setResult(RESULT_OK, resultIntent)
            finish() // Close the activity
        }

        binding.cancelButton.setOnClickListener {
            // Handle Cancel button click
            val resultIntent = Intent().apply {
                putExtra("selectedSubject", currentSubject)
                putExtra("subjectType", subjectType)
            }
            setResult(RESULT_OK, resultIntent)
            finish() // Close the activity
        }
    }

    private fun initializeRecyclerViewForThisBooksSubjects(allSubjects: ArrayList<String>) {
        // Set a LayoutManager for the RecyclerView
        binding.currentBookSubjectsRecyclerView.layoutManager = LinearLayoutManager(this)

        // Convert to normalized, deduplicated subjects for this book.
        val allSubjectsAndCount = allSubjects
            .map { normalizeSubjectName(it) }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedBy { it }
            .map { subjectName ->
                SubjectUsage(subjectName, 0)
            }

        // Add each subject to the RecyclerView
        val subjectsAdapter = SubjectsAdapter(allSubjectsAndCount.toMutableList()) { subjectUsage ->
            binding.selectedSubjectEditText.setText(subjectUsage)
        }

        binding.currentBookSubjectsRecyclerView.adapter = subjectsAdapter
    }

    private fun initializeRecyclerViewForAllBooks(allSubjects: LiveData<List<SubjectUsage>>) {
        binding.allSubjectsRecyclerView.layoutManager = LinearLayoutManager(this)

        allSubjects.observe(this) { subjectUsageList ->
            val deduplicatedSubjectUsageList = subjectUsageList
                .map { SubjectUsage(normalizeSubjectName(it.subjectName), it.count) }
                .filter { it.subjectName.isNotEmpty() }
                .groupBy { it.subjectName }
                .map { (subjectName, usages) ->
                    SubjectUsage(subjectName, usages.sumOf { it.count })
                }
                .sortedBy { it.subjectName }

            val subjectsAdapter = SubjectsAdapter(deduplicatedSubjectUsageList.toMutableList()) { subjectUsage ->
                binding.selectedSubjectEditText.setText(subjectUsage)
            }
            binding.allSubjectsRecyclerView.adapter = subjectsAdapter
        }
    }

    private fun normalizeSubjectName(subject: String): String {
        return subject.trim().uppercase()
    }
}

