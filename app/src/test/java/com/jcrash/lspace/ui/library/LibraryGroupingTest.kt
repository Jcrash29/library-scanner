package com.jcrash.lspace.ui.library

import com.jcrash.lspace.data.model.BookEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryGroupingTest {
    private fun book(id: Int, title: String, author: String, top: String, middle: String, bottom: String) =
        BookEntry(
            bookId = id, title = title, author = author, lccn = "", location = "", isbn = "",
            url = "", topSubject = top, middleSubject = middle, bottomSubject = bottom
        )

    @Test
    fun sameMiddleUnderDifferentTopIsSeparateGroup() {
        val items = LibraryGrouping.build(
            listOf(
                book(1, "Dune", "Herbert", "Science Fiction", "Space Opera", "Desert"),
                book(2, "SPQR", "Beard", "History", "Space Opera", "Desert")
            ),
            LibrarySort.TITLE
        )
        val headers = items.filterIsInstance<LibraryItem.Header>()
        assertEquals(listOf("History", "Science Fiction"), headers.map { it.path.top })
    }

    @Test
    fun booksSortedByTitleOrAuthorWithinGroup() {
        val books = listOf(
            book(1, "B Book", "Adams", "T", "M", "B"),
            book(2, "A Book", "Zed", "T", "M", "B")
        )
        fun titles(sort: LibrarySort) =
            LibraryGrouping.build(books, sort).filterIsInstance<LibraryItem.Book>().map { it.book.title }
        assertEquals(listOf("A Book", "B Book"), titles(LibrarySort.TITLE))
        assertEquals(listOf("B Book", "A Book"), titles(LibrarySort.AUTHOR))
    }

    @Test
    fun blankSubjectsBecomeNoneAndSortLast() {
        val items = LibraryGrouping.build(
            listOf(
                book(1, "X", "a", "Zoology", "", ""),
                book(2, "Y", "b", "", "", "")
            ),
            LibrarySort.TITLE
        )
        val headers = items.filterIsInstance<LibraryItem.Header>()
        assertEquals(listOf("Zoology", NO_SUBJECT), headers.map { it.path.top })
        assertEquals(NO_SUBJECT, headers[0].path.middle)
    }

    @Test
    fun headerCountMatchesBooks() {
        val items = LibraryGrouping.build(
            listOf(book(1, "A", "a", "T", "M", "B"), book(2, "B", "b", "T", "M", "B")),
            LibrarySort.TITLE
        )
        assertEquals(2, (items.first() as LibraryItem.Header).count)
        assertEquals(3, items.size)
    }
}
