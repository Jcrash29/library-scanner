package com.example.myapplication.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.data.database.BookDatabase
import com.example.myapplication.data.repository.BookRepository
import com.example.myapplication.databinding.FragmentByAuthorBinding
import com.example.myapplication.ui.main.AuthorAdapter
import com.example.myapplication.ui.viewmodel.BookViewModel
import com.example.myapplication.ui.viewmodel.BookViewModelFactory

class ByAuthorFragment : Fragment() {

    private val bookViewModel by viewModels<BookViewModel> {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(requireContext()).bookDao()))
    }

    private var _binding: FragmentByAuthorBinding? = null
    private val binding get() = _binding!!

    private lateinit var authorAdapter: AuthorAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentByAuthorBinding.inflate(inflater, container, false)
        val root: View = binding.root

        authorAdapter = AuthorAdapter(mutableListOf()) { authorName ->
            val bundle = Bundle().apply {
                putString("filterAuthor", authorName)
            }
            findNavController().navigate(R.id.navigation_home, bundle)
        }

        binding.recyclerViewByAuthor.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = authorAdapter
        }

        bookViewModel.getAllAuthorsUsage().observe(viewLifecycleOwner) { authorUsageList ->
            val sortedAuthors = authorUsageList.sortedBy { it.authorName.lowercase() }
            authorAdapter = AuthorAdapter(sortedAuthors.toMutableList()) { authorName ->
                val bundle = Bundle().apply {
                    putString("filterAuthor", authorName)
                }
                findNavController().navigate(R.id.navigation_home, bundle)
            }
            binding.recyclerViewByAuthor.adapter = authorAdapter
        }

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}