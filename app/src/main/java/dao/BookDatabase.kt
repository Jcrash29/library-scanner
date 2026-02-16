package dao

import entities.BookEntry
import androidx.lifecycle.LiveData
import androidx.room.*

data class SubjectUsage(
    val subjectName: String,
    val count: Int
)

@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: BookEntry): Long

    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooks(): LiveData<List<BookEntry>>

    @Query("SELECT * FROM books WHERE title = :title LIMIT 1")
    fun getBookByTitle(title: String): BookEntry?

    @Query("SELECT * FROM books WHERE bookId = :bookId LIMIT 1")
    fun getBookById(bookId: Int): BookEntry?

    @Delete
    suspend fun deleteBook(book: BookEntry)

    @Update
    suspend fun update(book: BookEntry)

    @Query("""
    SELECT subject AS subjectName, COUNT(*) as count
    FROM (
        SELECT topSubject AS subject FROM books
        UNION ALL
        SELECT middleSubject AS subject FROM books
        UNION ALL
        SELECT bottomSubject AS subject FROM books
    )
    GROUP BY subject
    ORDER BY count DESC
""")
    fun getAllSubjectsUsage(): LiveData<List<SubjectUsage>>

}