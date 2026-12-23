package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.BookEntry
import com.example.myapplication.data.repository.BookRepository
import androidx.lifecycle.*
import com.example.myapplication.data.model.AuthorUsage
import com.example.myapplication.data.model.GroupedSubject
import com.example.myapplication.data.model.SubjectUsage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class SubjectFilter(
    val top: String = "",
    val middle: String = "",
    val bottom: String = "",
    val author: String = ""
)

class BookViewModel(private val repository: BookRepository) : ViewModel() {
    val allBooks: LiveData<List<BookEntry>> = repository.allBooks
    private val activeFilter = MutableLiveData(SubjectFilter())
    val filteredBooks: LiveData<List<BookEntry>> = MediatorLiveData<List<BookEntry>>().apply {
        fun publishFilteredBooks() {
            val books = allBooks.value.orEmpty()
            val filter = activeFilter.value ?: SubjectFilter()

            value = books.filter { book ->
                (filter.top.isEmpty() || book.topSubject == filter.top) &&
                    (filter.middle.isEmpty() || book.middleSubject == filter.middle) &&
                    (filter.bottom.isEmpty() || book.bottomSubject == filter.bottom) &&
                    (filter.author.isEmpty() || book.author == filter.author)
            }
        }

        addSource(allBooks) {
            publishFilteredBooks()
        }

        addSource(activeFilter) {
            publishFilteredBooks()
        }
    }

    init {
        viewModelScope.launch {
        }
    }

    fun filterBooks(filterTop: String, filterMiddle: String, filterBottom: String, filterAuthor: String = "") {
        activeFilter.value = SubjectFilter(filterTop, filterMiddle, filterBottom, filterAuthor)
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

    fun getAllTopSubjectUsage(filterMiddle: String, filterBottom: String): LiveData<List<SubjectUsage>> {
        return repository.getAllTopSubjects(filterMiddle, filterBottom)
    }

    fun getGroupedSubjects(): LiveData<List<GroupedSubject>> {
        return repository.getGroupedSubjects()
    }

    fun getAllMiddleSubjects(filterTop: String, filterBottom: String): LiveData<List<String>> {
        return repository.getAllMiddleSubjects(filterTop, filterBottom).map { subjectUsages ->
            subjectUsages.map { it.subjectName }
        }
    }

    fun getAllMiddleSubjectUsage(filterTop: String, filterBottom: String): LiveData<List<SubjectUsage>> {
        return repository.getAllMiddleSubjects(filterTop, filterBottom)
    }

    fun getAllBottomSubjects(filterTop: String, filterMiddle: String): LiveData<List<String>> {
        return repository.getAllBottomSubjects(filterTop, filterMiddle).map { subjectUsages ->
            subjectUsages.map { it.subjectName }
        }
    }

    fun getAllBottomSubjectUsage(filterTop: String, filterMiddle: String): LiveData<List<SubjectUsage>> {
        return repository.getAllBottomSubjects(filterTop, filterMiddle)
    }

    fun getAllAuthorsUsage(): LiveData<List<AuthorUsage>> {
        return repository.getAllAuthorsUsage()
    }
}