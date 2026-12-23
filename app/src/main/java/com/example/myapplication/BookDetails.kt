package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.database.BookDatabase
import com.example.myapplication.data.model.BookEntry
import com.example.myapplication.data.repository.BookRepository
import com.example.myapplication.databinding.ActivityBookDetailsBinding
import com.example.myapplication.ui.SetSubjectActivity
import com.example.myapplication.ui.main.SubjectsAdapter
import com.example.myapplication.ui.viewmodel.BookViewModel
import com.example.myapplication.ui.viewmodel.BookViewModelFactory
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class BookDetails : AppCompatActivity() {
    companion object {
        private const val KEY_DRAFT_TITLE = "draft_title"
        private const val KEY_DRAFT_AUTHOR = "draft_author"
        private const val KEY_DRAFT_TOP_SUBJECT = "draft_top_subject"
        private const val KEY_DRAFT_MIDDLE_SUBJECT = "draft_middle_subject"
        private const val KEY_DRAFT_BOTTOM_SUBJECT = "draft_bottom_subject"
    }

    private lateinit var binding: ActivityBookDetailsBinding

    private lateinit var subjectsRecyclerView: RecyclerView
    private lateinit var subjectsAdapter: SubjectsAdapter
    private lateinit var setSubjectLauncher: ActivityResultLauncher<Intent>

    private val bookViewModel: BookViewModel by viewModels {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(this).bookDao()))
    }

    private var bookEntry: BookEntry? = null // Declare bookEntry as a nullable property

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        println("BookDetails onCreate called")

        binding = ActivityBookDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val titleTextBox: EditText = findViewById(R.id.titleTextBox);
        val authorTextBox: EditText = findViewById(R.id.authorTextBox);
        val topSubjectButton: Button = binding.topSubjectButton
        val middleSubjectButton: Button = binding.middleSubjectButton
        val bottomSubjectButton: Button = binding.bottomSubjectButton

        val hasDraftState = savedInstanceState?.containsKey(KEY_DRAFT_TITLE) == true ||
            savedInstanceState?.containsKey(KEY_DRAFT_AUTHOR) == true

        if (savedInstanceState != null) {
            titleTextBox.setText(savedInstanceState.getString(KEY_DRAFT_TITLE, ""))
            authorTextBox.setText(savedInstanceState.getString(KEY_DRAFT_AUTHOR, ""))

            val savedTop = savedInstanceState.getString(KEY_DRAFT_TOP_SUBJECT)
            val savedMiddle = savedInstanceState.getString(KEY_DRAFT_MIDDLE_SUBJECT)
            val savedBottom = savedInstanceState.getString(KEY_DRAFT_BOTTOM_SUBJECT)

            if (!savedTop.isNullOrEmpty()) topSubjectButton.text = savedTop
            if (!savedMiddle.isNullOrEmpty()) middleSubjectButton.text = savedMiddle
            if (!savedBottom.isNullOrEmpty()) bottomSubjectButton.text = savedBottom
        }

        /* Extract the parcelable data that was passed in */
        val bookId = intent.getIntExtra("bookId", -1)

        if (bookId == -1) {
            println("Book ID is -1, returning")
            finish()
            return
        }

        println("About to launch lifecycleScope")
        // Using the bookID, get the book entry from the database
        lifecycleScope.launch {
            val book = bookViewModel.getBookById(bookId)
            book?.let {
                println("BookDetails: Book ID: ${book.bookId}, Title: ${book.title}, Author: ${book.author}")
                bookEntry = book // Assign the fetched book to the property
                if (!hasDraftState) {
                    titleTextBox.setText(book.title)
                    authorTextBox.setText(book.author)
                }
                topSubjectButton.text = book.topSubject
                middleSubjectButton.text = book.middleSubject
                bottomSubjectButton.text = book.bottomSubject

                // Set up button click listeners
                binding.topSubjectButton.setOnClickListener {
                    bookEntry?.let { book ->
                        openSetSubjectsActivity("TOP", binding.topSubjectButton.text.toString(), book)
                    }
                }

                binding.middleSubjectButton.setOnClickListener {
                    bookEntry?.let { book ->
                        openSetSubjectsActivity("MIDDLE", binding.middleSubjectButton.text.toString(), book)
                    }
                }

                binding.bottomSubjectButton.setOnClickListener {
                    bookEntry?.let { book ->
                        openSetSubjectsActivity("BOTTOM", binding.bottomSubjectButton.text.toString(), book)
                    }
                }


            } ?: run {
                println("BookDetails: No book found with ID: $bookId")
            }
        }

        // Register the ActivityResultLauncher
        setSubjectLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val newSubject = result.data?.getStringExtra("selectedSubject")
                val subjectType = result.data?.getStringExtra("subjectType")

                when (subjectType) {
                    "TOP" -> binding.topSubjectButton.text = newSubject
                    "MIDDLE" -> binding.middleSubjectButton.text = newSubject
                    "BOTTOM" -> binding.bottomSubjectButton.text = newSubject
                }
            }
        }


        val saveButton = findViewById<Button>(R.id.saveBook)
        saveButton.setOnClickListener {
            val bookEntryUpdated = bookEntry?.copy(
                title = titleTextBox.text.toString(),
                author = normalizeAuthor(authorTextBox.text.toString()),
                topSubject = topSubjectButton.text.toString(),
                middleSubject = middleSubjectButton.text.toString(),
                bottomSubject = bottomSubjectButton.text.toString()
            )
            //create list of subjects that are in the recycler view
            if (bookEntryUpdated != null) {
                lifecycleScope.launch {
                    bookViewModel.updateBook(bookEntryUpdated)
                }
            }
            finish()
        }

        binding.deleteBook.setOnClickListener {
            lifecycleScope.launch {
                val confirm = confirmDelete()
                if (confirm) {
                    val bookEntry = bookViewModel.getBookById(bookId)
                    if(bookEntry != null) {
                        bookViewModel.removeBook(bookEntry)
                    }
                    finish()
                }
            }
        }
    }

    private suspend fun confirmDelete(): Boolean {
        return suspendCancellableCoroutine { cont ->
            AlertDialog.Builder(this)
                .setTitle("Confirm Delete Book")
                .setMessage("Are you sure you wish to delete this book?")
                .setPositiveButton("Yes") { _, _ ->
                    cont.resume(true)
                }
                .setNegativeButton("No") { dialog, _ ->
                    cont.resume(false)
                }
                .show()
        }
    }

    private fun openSetSubjectsActivity(subjectType: String, currentSubject: String, book: BookEntry){
        val intent = Intent(this, SetSubjectActivity::class.java).apply {
            putExtra("subjectType", subjectType)
            putExtra("currentSubject", currentSubject)
            putExtra("allSubjects", ArrayList(book.subjects))
        }
        setSubjectLauncher.launch(intent)

        //Get the returned subject from the activity
//        return intent.getStringExtra("selectedSubject") ?: currentSubject
    }



//    private fun showSelectSubjectDialog() {
//        lifecycleScope.launch {
//            // Fetch existing subjects from the database
//            val existingSubjects = bookViewModel.getAllSubjects()
//
//            // Convert to an array for the dialog
//            val subjectNames = existingSubjects.map { it.subjectName }.toMutableList()
//            val selectedSubjects = MutableList(subjectNames.size) { false }
//
//            // Create a custom layout with a scrollable ListView
//            val listView = ListView(this@BookDetails).apply {
//                adapter = ArrayAdapter(
//                    this@BookDetails,
//                    android.R.layout.simple_list_item_multiple_choice,
//                    subjectNames
//                )
//                choiceMode = ListView.CHOICE_MODE_MULTIPLE
//                for (i in selectedSubjects.indices) {
//                    setItemChecked(i, selectedSubjects[i])
//                }
//                setOnItemClickListener { _, _, position, _ ->
//                    selectedSubjects[position] = !selectedSubjects[position]
//                }
//            }
//
//            AlertDialog.Builder(this@BookDetails)
//                .setTitle("Select or Add Subjects")
//                .setView(listView) // Set the scrollable ListView as the dialog content
//                .setPositiveButton("Add Selected") { _, _ ->
//                    // Add selected subjects to the adapter
//                    val newSubjects = subjectNames.filterIndexed { index, _ -> selectedSubjects[index] }
//                    val newSubjectEntities = newSubjects.map { subjectName -> Subject(subjectName = subjectName) }
//                    lifecycleScope.launch {
//                        newSubjectEntities.forEach { subject ->
//                            bookViewModel.insertSubject(subject)
//                        }
//                    }
//                    subjectsAdapter.addSubjects(newSubjects)
//                    subjectsAdapter.notifyDataSetChanged()
//                }
//                .setNegativeButton("Cancel", null)
//                .setNeutralButton("Add Custom") { _, _ ->
//                    showAddCustomSubjectDialog(subjectNames, selectedSubjects)
//                }
//                .show()
//        }
//    }

    override fun onBackPressed() {
        // Custom logic before the activity is closed
        println("Back button pressed")

        if(bookEntry == null)
        {
            super.onBackPressed()
        }
        // Check if the title is empty, if it is, we delete the book from the database
        if (bookEntry?.title?.isEmpty() == true) {
            lifecycleScope.launch {
                val bookEntry = bookViewModel.getBookById(bookEntry?.bookId ?: -1)
                if(bookEntry != null) {
                    bookViewModel.removeBook(bookEntry)
                }
            }
        }
        // Call the superclass method to handle the default behavior
        super.onBackPressed()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_DRAFT_TITLE, binding.titleTextBox.text?.toString().orEmpty())
        outState.putString(KEY_DRAFT_AUTHOR, binding.authorTextBox.text?.toString().orEmpty())
        outState.putString(KEY_DRAFT_TOP_SUBJECT, binding.topSubjectButton.text?.toString().orEmpty())
        outState.putString(KEY_DRAFT_MIDDLE_SUBJECT, binding.middleSubjectButton.text?.toString().orEmpty())
        outState.putString(KEY_DRAFT_BOTTOM_SUBJECT, binding.bottomSubjectButton.text?.toString().orEmpty())
    }
}
