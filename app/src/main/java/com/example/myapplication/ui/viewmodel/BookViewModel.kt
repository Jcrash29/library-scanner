package com.example.myapplication.ui.viewmodel

import entities.BookEntry
import com.example.myapplication.data.repository.BookRepository
import androidx.lifecycle.*
import dao.SubjectUsage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class BookViewModel(private val repository: BookRepository) : ViewModel() {
    val allBooks: LiveData<List<BookEntry>> = repository.allBooks
    var filteredBooks: LiveData<List<BookEntry>> = allBooks

    init {
        viewModelScope.launch {
        }
    }

    fun filterBooks(selectedSubjects: List<String>) {
        filteredBooks = if (selectedSubjects.isEmpty()) {
            allBooks
        } else {
            allBooks.switchMap() { books ->
                println("BookViewModel: Filtering not enabled yet -- returning all books")
                allBooks
//                books.filter {
//                    it.subjects.any { subject ->
//                        selectedSubjects.contains(subject.subjectName)
//                    }
//                }.let {
//                    MutableLiveData(it)
//                }
            }
        }
    }

    suspend fun addBook(book: BookEntry): Long {
        println("BookViewModel Inserted book: ${book.title}")
        return repository.addBook(book)
    }

    suspend fun isDuplicate(newBook: BookEntry): Boolean {
        return withContext(Dispatchers.IO) {
            repository.isDuplicate(newBook)
        }
    }

    suspend fun getBookById(bookId: Int): BookEntry? {
        return repository.getBookById(bookId)
    }

    suspend fun removeBook(book: BookEntry) = viewModelScope.launch {
        println("BookViewModel: Removing book: ${book.title}")

        // Remove the book from the repository
        repository.removeBook(book)
    }

    suspend fun updateBook(book: BookEntry) = viewModelScope.launch {
        repository.update(book)
    }

    fun getAllSubjects() : LiveData<List<SubjectUsage>> {
        return repository.getAllSubjectsUsage()
    }
}