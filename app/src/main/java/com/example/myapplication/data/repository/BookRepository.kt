package com.example.myapplication.data.repository

import androidx.lifecycle.LiveData
import dao.BookDao
import entities.BookEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import dao.AuthorUsage

class BookRepository(private val bookDao: BookDao) {
    val allBooks: LiveData<List<BookEntry>> = bookDao.getAllBooks()

    suspend fun addBook(book: BookEntry): Long =
        withContext(Dispatchers.IO) {
            bookDao.insert(book)
        }

    suspend fun getBookById(bookId: Int): BookEntry? =
        withContext(Dispatchers.IO) {
            bookDao.getBookById(bookId)
        }

   suspend fun isDuplicate(book: BookEntry): Boolean =
        withContext(Dispatchers.IO) {
            val existingBook = bookDao.getBookByTitle(book.title)
            existingBook != null
        }
    suspend fun removeBook(book: BookEntry) =
        withContext(Dispatchers.IO) {
            bookDao.deleteBook(book)
        }

    suspend fun update(book: BookEntry) =
        withContext(Dispatchers.IO) {
            bookDao.update(book)
        }

    fun getAllSubjectsUsage(): LiveData<List<dao.SubjectUsage>> {
        return bookDao.getAllSubjectsUsage()
    }

    fun getAllTopSubjects(filterMiddle : String, filterBottom : String): LiveData<List<dao.SubjectUsage>> {
        return bookDao.getAllTopSubjects(filterMiddle, filterBottom)
    }

    fun getAllMiddleSubjects(filterTop : String, filterBottom : String): LiveData<List<dao.SubjectUsage>> {
        return bookDao.getAllMiddleSubjects(filterTop, filterBottom)
    }

    fun getAllBottomSubjects(filterTop : String, filterBottom : String): LiveData<List<dao.SubjectUsage>> {
        return bookDao.getAllBottomSubjects(filterTop, filterBottom)
    }
    
    fun getAllAuthorsUsage(): LiveData<List<AuthorUsage>> {
        return bookDao.getAllAuthorsUsage()
    }

    fun getGroupedSubjects(): LiveData<List<dao.GroupedSubject>> {
        return bookDao.getGroupedSubjects()
    }
}
