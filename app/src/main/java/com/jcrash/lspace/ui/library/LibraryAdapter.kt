package com.jcrash.lspace.ui.library

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jcrash.lspace.R
import com.jcrash.lspace.data.model.BookEntry

class LibraryAdapter(
    private val onBookClick: (BookEntry) -> Unit,
    private val onHeaderClick: (SubjectPath) -> Unit
) : ListAdapter<LibraryItem, RecyclerView.ViewHolder>(DiffCallback()) {

    class HeaderHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val top: TextView = view.findViewById(R.id.headerTop)
        private val middle: TextView = view.findViewById(R.id.headerMiddle)
        private val bottom: TextView = view.findViewById(R.id.headerBottom)
        private val count: TextView = view.findViewById(R.id.headerCount)

        fun bind(item: LibraryItem.Header, onClick: (SubjectPath) -> Unit) {
            top.text = item.path.top
            middle.text = item.path.middle
            bottom.text = item.path.bottom
            count.text = "(${item.count})"
            itemView.setOnClickListener { onClick(item.path) }
        }
    }

    class BookHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val title: TextView = view.findViewById(R.id.libraryBookTitle)
        private val author: TextView = view.findViewById(R.id.libraryBookAuthor)

        fun bind(item: LibraryItem.Book, onClick: (BookEntry) -> Unit) {
            title.text = item.book.title
            author.text = item.book.author
            itemView.setOnClickListener { onClick(item.book) }
        }
    }

    override fun getItemViewType(position: Int) = when (getItem(position)) {
        is LibraryItem.Header -> TYPE_HEADER
        is LibraryItem.Book -> TYPE_BOOK
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderHolder(inflater.inflate(R.layout.item_library_header, parent, false))
        } else {
            BookHolder(inflater.inflate(R.layout.item_library_book, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is LibraryItem.Header -> (holder as HeaderHolder).bind(item, onHeaderClick)
            is LibraryItem.Book -> (holder as BookHolder).bind(item, onBookClick)
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<LibraryItem>() {
        override fun areItemsTheSame(old: LibraryItem, new: LibraryItem) = when {
            old is LibraryItem.Header && new is LibraryItem.Header -> old.path == new.path
            old is LibraryItem.Book && new is LibraryItem.Book -> old.book.bookId == new.book.bookId
            else -> false
        }

        override fun areContentsTheSame(old: LibraryItem, new: LibraryItem) = old == new
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_BOOK = 1
    }
}
