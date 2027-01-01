package com.jcrash.lspace.ui.library

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jcrash.lspace.BookDetails
import com.jcrash.lspace.data.database.BookDatabase
import com.jcrash.lspace.data.model.BookEntry
import com.jcrash.lspace.data.repository.BookRepository
import com.jcrash.lspace.databinding.FragmentLibraryBinding
import com.jcrash.lspace.ui.viewmodel.BookViewModel
import com.jcrash.lspace.ui.viewmodel.BookViewModelFactory
import kotlinx.coroutines.launch

class LibraryFragment : Fragment() {

    private val bookViewModel by viewModels<BookViewModel> {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(requireContext()).bookDao()))
    }

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: LibraryAdapter
    private var allBooks: List<BookEntry> = emptyList()
    private var sort = LibrarySort.TITLE
    private var stickyPath: SubjectPath? = null

    private val prefs get() = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)

        sort = runCatching { LibrarySort.valueOf(prefs.getString(KEY_SORT, null) ?: "") }
            .getOrDefault(LibrarySort.TITLE)

        adapter = LibraryAdapter(
            onBookClick = { book ->
                startActivity(Intent(requireContext(), BookDetails::class.java).putExtra("bookId", book.bookId))
            },
            onHeaderClick = { showFullPath(it) }
        )

        binding.libraryRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.libraryRecyclerView.adapter = adapter
        binding.libraryRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) = updateStickyBreadcrumb()
        })
        ItemTouchHelper(swipeToDelete).attachToRecyclerView(binding.libraryRecyclerView)

        binding.stickyBreadcrumb.setOnClickListener { stickyPath?.let { showFullPath(it) } }
        binding.sortButton.setOnClickListener { showSortDialog() }
        updateSortButton()

        bookViewModel.allBooks.observe(viewLifecycleOwner) {
            allBooks = it
            refreshList()
        }

        return binding.root
    }

    private fun refreshList() {
        val items = LibraryGrouping.build(allBooks, sort)
        binding.emptyMessage.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        adapter.submitList(items) { updateStickyBreadcrumb() }
    }

    // The full 3-line header scrolls with its section; once it's off-screen a one-line breadcrumb takes its place.
    private fun updateStickyBreadcrumb() {
        val b = _binding ?: return
        val layoutManager = b.libraryRecyclerView.layoutManager as LinearLayoutManager
        val position = layoutManager.findFirstVisibleItemPosition()
        val item = adapter.currentList.getOrNull(position)
        if (item == null) {
            b.stickyBreadcrumb.visibility = View.GONE
            return
        }
        val headerFullyShown = item is LibraryItem.Header &&
            (layoutManager.findViewByPosition(position)?.top ?: 0) >= 0
        if (headerFullyShown) {
            b.stickyBreadcrumb.visibility = View.GONE
            return
        }
        val path = when (item) {
            is LibraryItem.Header -> item.path
            is LibraryItem.Book -> item.path
        }
        stickyPath = path
        b.stickyBreadcrumb.text = path.breadcrumb
        b.stickyBreadcrumb.visibility = View.VISIBLE
    }

    private fun showFullPath(path: SubjectPath) {
        AlertDialog.Builder(requireContext())
            .setTitle("Subjects")
            .setMessage("Top: ${path.top}\nMiddle: ${path.middle}\nBottom: ${path.bottom}")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showSortDialog() {
        val options = arrayOf("Title", "Author")
        AlertDialog.Builder(requireContext())
            .setTitle("Sort books by")
            .setSingleChoiceItems(options, sort.ordinal) { dialog, which ->
                sort = LibrarySort.values()[which]
                prefs.edit().putString(KEY_SORT, sort.name).apply()
                updateSortButton()
                refreshList()
                dialog.dismiss()
            }
            .show()
    }

    private fun updateSortButton() {
        binding.sortButton.text = if (sort == LibrarySort.TITLE) "Sort: Title" else "Sort: Author"
    }

    private val swipeToDelete = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
        override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

        // Only book rows can be swiped; headers are not deletable.
        override fun getSwipeDirs(rv: RecyclerView, vh: RecyclerView.ViewHolder): Int =
            if (vh is LibraryAdapter.BookHolder) super.getSwipeDirs(rv, vh) else 0

        override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            val position = viewHolder.bindingAdapterPosition
            val item = adapter.currentList.getOrNull(position) as? LibraryItem.Book
            if (item == null) {
                adapter.notifyDataSetChanged()
                return
            }
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Book")
                .setMessage("Are you sure you want to delete '${item.book.title}'?")
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch { bookViewModel.removeBook(item.book) }
                }
                .setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                    adapter.notifyItemChanged(position)
                }
                .setOnCancelListener { adapter.notifyItemChanged(position) }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val PREFS = "library_prefs"
        const val KEY_SORT = "sort"
    }
}
