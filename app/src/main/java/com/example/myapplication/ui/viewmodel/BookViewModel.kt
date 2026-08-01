package com.example.myapplication.ui.viewmodel

import entities.BookEntry
import com.example.myapplication.data.repository.BookRepository
import androidx.lifecycle.*
import dao.GroupedSubject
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

    fun filterBooks(filterTop: String, filterMiddle: String, filterBottom: String) {
        filteredBooks = allBooks.switchMap { books ->
            val filteredList = books.filter { book ->
                (filterTop.isEmpty() || book.topSubject == filterTop) &&
                        (filterMiddle.isEmpty() || book.middleSubject == filterMiddle) &&
                        (filterBottom.isEmpty() || book.bottomSubject == filterBottom)
            }
            MutableLiveData(filteredList)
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

    fun getAllTopSubjects(filterMiddle: String, filterBottom: String): LiveData<List<String>> {
        return repository.getAllTopSubjects(filterMiddle, filterBottom).map { subjectUsages ->
            subjectUsages.map { it.subjectName }
        }
    }

    fun getGroupedSubjects(): LiveData<List<GroupedSubject>> {
        return repository.getGroupedSubjects()
    }

    fun getAllMiddleSubjects(filterTop: String, filterBottom: String): LiveData<List<String>> {
        return repository.getAllMiddleSubjects(filterTop, filterBottom).map { subjectUsages ->
            subjectUsages.map { it.subjectName }
        }
    }

    fun getAllBottomSubjects(filterTop: String, filterMiddle: String): LiveData<List<String>> {
        return repository.getAllBottomSubjects(filterTop, filterMiddle).map { subjectUsages ->
            subjectUsages.map { it.subjectName }
        }
    }
}