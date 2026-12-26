package com.jcrash.lspace.ui

import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.jcrash.lspace.data.database.BookDatabase
import com.jcrash.lspace.data.repository.BookRepository
import com.jcrash.lspace.databinding.ActivityViewBooksBinding
import com.jcrash.lspace.ui.main.BookAdapter
import com.jcrash.lspace.ui.viewmodel.BookViewModel
import com.jcrash.lspace.ui.viewmodel.BookViewModelFactory

class ViewBooksActivity : AppCompatActivity() {
    private lateinit var binding: ActivityViewBooksBinding
    private lateinit var bookAdapter: BookAdapter

    private val bookViewModel: BookViewModel by viewModels {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(this).bookDao()))
    }

}