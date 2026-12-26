package com.example.myapplication.data.database

import com.example.myapplication.data.model.AuthorUsage
import com.example.myapplication.data.model.BookEntry
import com.example.myapplication.data.model.GroupedSubject
import com.example.myapplication.data.model.SubjectUsage
import androidx.lifecycle.LiveData
import androidx.room.*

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


    @Query("""
    SELECT topSubject AS subjectName, COUNT(*) as count
    FROM books
    WHERE (:filterMiddle IS NULL OR :filterMiddle = '' OR middleSubject = :filterMiddle)
      AND (:filterBottom IS NULL OR :filterBottom = '' OR bottomSubject = :filterBottom)
    GROUP BY topSubject
    ORDER BY count DESC
    """)
    fun getAllTopSubjects(filterMiddle : String, filterBottom : String): LiveData<List<SubjectUsage>>

    @Query("""
    SELECT middleSubject AS subjectName, COUNT(*) as count
    FROM books
    WHERE (:filterTop IS NULL OR :filterTop = '' OR topSubject = :filterTop)
      AND (:filterBottom IS NULL OR :filterBottom = '' OR bottomSubject = :filterBottom)
    GROUP BY middleSubject
    ORDER BY count DESC
    """)
    fun getAllMiddleSubjects(filterTop : String, filterBottom : String): LiveData<List<SubjectUsage>>

    @Query("""
    SELECT bottomSubject AS subjectName, COUNT(*) as count
    FROM books
    WHERE (:filterTop IS NULL OR :filterTop = '' OR topSubject = :filterTop)
      AND (:filterMiddle IS NULL OR :filterMiddle = '' OR middleSubject = :filterMiddle)
    GROUP BY bottomSubject
    ORDER BY count DESC
    """)
    fun getAllBottomSubjects(filterTop : String, filterMiddle : String): LiveData<List<SubjectUsage>>

    @Query("""
    SELECT
        COALESCE(NULLIF(TRIM(author), ''), 'Unknown author') AS authorName,
        COUNT(*) as count
    FROM books
    GROUP BY COALESCE(NULLIF(TRIM(author), ''), 'Unknown author')
    ORDER BY authorName COLLATE NOCASE ASC
    """)
    fun getAllAuthorsUsage(): LiveData<List<AuthorUsage>>


    @Query("""
    SELECT
        (topSubject || CHAR(10) || CHAR(9) || CHAR(9) || CHAR(9) || CHAR(9) || middleSubject || CHAR(10) || CHAR(9) || CHAR(9) || CHAR(9) || CHAR(9) || CHAR(9) || CHAR(9) || CHAR(9) || CHAR(9) || bottomSubject) AS subjects,
        COUNT(*) as count
    FROM books
    GROUP BY topSubject, middleSubject, bottomSubject
    ORDER BY count DESC
""")
    fun getGroupedSubjects(): LiveData<List<GroupedSubject>>

}