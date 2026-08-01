package com.example.myapplication.ui.home

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.data.database.BookDatabase
import com.example.myapplication.data.repository.BookRepository
import com.example.myapplication.databinding.FragmentBySubjectBinding
import com.example.myapplication.ui.main.GroupedSubjectDisplay
import com.example.myapplication.ui.viewmodel.BookViewModel
import com.example.myapplication.ui.viewmodel.BookViewModelFactory
import kotlinx.coroutines.launch
import com.example.myapplication.ui.main.GroupedSubjectsAdapter
import dao.GroupedSubject

class BySubjectFragment : Fragment() {

    private val bookViewModel by viewModels<BookViewModel> {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(requireContext()).bookDao()))
    }

    private var _binding: FragmentBySubjectBinding? = null
    private val binding get() = _binding!!

    // Declare groupedSubjectsAdapter as a class-level property
    private lateinit var groupedSubjectsAdapter: GroupedSubjectsAdapter

    private lateinit var sharedPreferences: SharedPreferences
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBySubjectBinding.inflate(inflater, container, false)
        val root: View = binding.root

        sharedPreferences = requireContext().getSharedPreferences("SubjectPreferences", Context.MODE_PRIVATE)

        // Retrieve saved spinner values
        val savedTopSubject = sharedPreferences.getString("lastTopSubject", "NONE")
        val savedMiddleSubject = sharedPreferences.getString("lastMiddleSubject", "NONE")
        val savedBottomSubject = sharedPreferences.getString("lastBottomSubject", "NONE")

        // Initialize the adapter
        groupedSubjectsAdapter = GroupedSubjectsAdapter(mutableListOf()) { subjectCategory: String ->
            // Navigate to the main screen with the selected filter
            println("About to navigate to main screen with filter: $subjectCategory")
            // Top subject is the first line of subjectCategory, middle subject is the second line, and bottom subject is the third line
            val topSubject = subjectCategory.lines().getOrNull(0)?: ""
            var middleSubject = subjectCategory.lines().getOrNull(1) ?: ""
            var bottomSubject = subjectCategory.lines().getOrNull(2) ?: ""

            if(middleSubject != "")
            {
                middleSubject = middleSubject.trim()
            }
            if(bottomSubject != "")
            {
                bottomSubject = bottomSubject.trim()
            }

            findNavController().navigate(R.id.navigation_home, Bundle().apply {
                putString("filterTop", topSubject)
                putString("filterMiddle", middleSubject)
                putString("filterBottom", bottomSubject)
            })
        }

        binding.SearchButton.setOnClickListener {
            val topSubject = binding.spinnerTopSubjectFilter.selectedItem as? String ?: ""
            val middleSubject = binding.spinnerMiddleSubjectFilter.selectedItem as? String ?: ""
            val bottomSubject = binding.BottomSubjectFilter.selectedItem as? String ?: ""

            // Save the selected values
            sharedPreferences.edit().apply {
                putString("lastTopSubject", topSubject)
                putString("lastMiddleSubject", middleSubject)
                putString("lastBottomSubject", bottomSubject)
                apply()
            }

            println("Search button clicked with subjects: $topSubject, $middleSubject, $bottomSubject")

            val bundle = Bundle().apply {
                if (topSubject != "NONE") putString("filterTop", topSubject)
                if (middleSubject != "NONE") putString("filterMiddle", middleSubject)
                if (bottomSubject != "NONE") putString("filterBottom", bottomSubject)
            }

            findNavController().navigate(R.id.navigation_home, bundle)
        }

        // Set up RecyclerView
        binding.recyclerViewBySubject.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = groupedSubjectsAdapter
        }

        // Setup the spinners with their specific subject levels.
        lifecycleScope.launch {
            bookViewModel.getAllTopSubjects("", "").observe(viewLifecycleOwner) { subjectNames: List<String> ->
                val updatedList = listOf("NONE") + subjectNames
                val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, updatedList)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerTopSubjectFilter.adapter = spinnerAdapter
                binding.spinnerTopSubjectFilter.setSelection(updatedList.indexOf(savedTopSubject))
            }

            bookViewModel.getAllMiddleSubjects("", "").observe(viewLifecycleOwner) { subjectNames: List<String> ->
                val updatedList = listOf("NONE") + subjectNames
                val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, updatedList)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerMiddleSubjectFilter.adapter = spinnerAdapter
                binding.spinnerMiddleSubjectFilter.setSelection(updatedList.indexOf(savedMiddleSubject))
            }

            bookViewModel.getAllBottomSubjects("", "").observe(viewLifecycleOwner) { subjectNames: List<String> ->
                val updatedList = listOf("NONE") + subjectNames
                val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, updatedList)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.BottomSubjectFilter.adapter = spinnerAdapter
                binding.BottomSubjectFilter.setSelection(updatedList.indexOf(savedBottomSubject))
            }
        }
        // Fetch and display grouped subjects
        fetchAndDisplayGroupedSubjects()

        return root
    }

    private fun fetchAndDisplayGroupedSubjects() {
        lifecycleScope.launch {
            bookViewModel.getGroupedSubjects().observe(viewLifecycleOwner) { groupedSubjects: List<GroupedSubject> ->
                val displayList = groupedSubjects.map { groupedSubject: GroupedSubject ->
                    GroupedSubjectDisplay(
                        combinedSubjects = groupedSubject.subjects,
                        count = groupedSubject.count
                    )
                }
                groupedSubjectsAdapter.updateGroupedSubjects(displayList)
            }
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}