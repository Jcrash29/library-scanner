package com.jcrash.lspace.ui.library

import com.jcrash.lspace.data.model.BookEntry

const val NO_SUBJECT = "(none)"

enum class LibrarySort { TITLE, AUTHOR }

// Identifies one Top/Middle/Bottom combination; the same subject name under a different path is a different group.
data class SubjectPath(val top: String, val middle: String, val bottom: String) {
    val breadcrumb: String get() = "$top › $middle › $bottom"
    val fullText: String get() = "$top\n$middle\n$bottom"
}

sealed class LibraryItem {
    data class Header(val path: SubjectPath, val count: Int) : LibraryItem()
    data class Book(val book: BookEntry, val path: SubjectPath) : LibraryItem()
}

object LibraryGrouping {
    private fun label(value: String) = value.trim().ifEmpty { NO_SUBJECT }

    private fun pathOf(book: BookEntry) =
        SubjectPath(label(book.topSubject), label(book.middleSubject), label(book.bottomSubject))

    // Blank subjects sort after real ones so "(none)" groups don't interleave with named groups.
    private val subjectComparator = Comparator<String> { a, b ->
        when {
            a == b -> 0
            a == NO_SUBJECT -> 1
            b == NO_SUBJECT -> -1
            else -> a.compareTo(b, ignoreCase = true)
        }
    }

    private val pathComparator = Comparator<SubjectPath> { a, b ->
        subjectComparator.compare(a.top, b.top).takeIf { it != 0 }
            ?: subjectComparator.compare(a.middle, b.middle).takeIf { it != 0 }
            ?: subjectComparator.compare(a.bottom, b.bottom)
    }

    fun build(books: List<BookEntry>, sort: LibrarySort): List<LibraryItem> {
        val bookComparator = Comparator<BookEntry> { a, b ->
            val (first, second) = when (sort) {
                LibrarySort.TITLE -> (a.title to b.title) to (a.author to b.author)
                LibrarySort.AUTHOR -> (a.author to b.author) to (a.title to b.title)
            }
            first.first.compareTo(first.second, ignoreCase = true).takeIf { it != 0 }
                ?: second.first.compareTo(second.second, ignoreCase = true)
        }

        val grouped = books.groupBy { pathOf(it) }
        return grouped.keys.sortedWith(pathComparator).flatMap { path ->
            val members = grouped.getValue(path).sortedWith(bookComparator)
            listOf<LibraryItem>(LibraryItem.Header(path, members.size)) +
                members.map { LibraryItem.Book(it, path) }
        }
    }
}
