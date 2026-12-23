package com.example.myapplication.ui.home

import android.content.Context
import android.content.SharedPreferences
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
import com.example.myapplication.databinding.FragmentBySubjectBinding
import com.example.myapplication.ui.main.GroupedSubjectDisplay
import com.example.myapplication.ui.viewmodel.BookViewModel
import com.example.myapplication.ui.viewmodel.BookViewModelFactory
import com.example.myapplication.ui.main.GroupedSubjectsAdapter
import com.example.myapplication.data.model.GroupedSubject

class BySubjectFragment : Fragment() {

    private val bookViewModel by viewModels<BookViewModel> {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(requireContext()).bookDao()))
    }

    private var _binding: FragmentBySubjectBinding? = null
    private val binding get() = _binding!!

    // Declare groupedSubjectsAdapter as a class-level property
    private lateinit var groupedSubjectsAdapter: GroupedSubjectsAdapter
    private var allGroupedSubjects: List<GroupedSubject> = emptyList()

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
            val topSubject = subjectCategory.lines().getOrNull(0)?.trim().orEmpty().ifEmpty { "NONE" }
            val middleSubject = subjectCategory.lines().getOrNull(1)?.trim().orEmpty().ifEmpty { "NONE" }
            val bottomSubject = subjectCategory.lines().getOrNull(2)?.trim().orEmpty().ifEmpty { "NONE" }

            // Persist clicked subjects so they restore in spinners on next open
            sharedPreferences.edit().apply {
                putString("lastTopSubject", topSubject)
                putString("lastMiddleSubject", middleSubject)
                putString("lastBottomSubject", bottomSubject)
                apply()
            }

            findNavController().navigate(R.id.navigation_home, Bundle().apply {
                if (topSubject != "NONE") putString("filterTop", topSubject)
                if (middleSubject != "NONE") putString("filterMiddle", middleSubject)
                if (bottomSubject != "NONE") putString("filterBottom", bottomSubject)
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

        binding.clearFiltersButton.setOnClickListener {
            clearSubjectFilters()
        }

        // Set up RecyclerView
        binding.recyclerViewBySubject.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = groupedSubjectsAdapter
        }

        // Setup the spinners with their specific subject levels.
        bookViewModel.getAllTopSubjects("", "").observe(viewLifecycleOwner) { subjectNames: List<String> ->
            val updatedList = listOf("NONE") + subjectNames.sortedBy { it.lowercase() }
            val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, updatedList)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerTopSubjectFilter.adapter = spinnerAdapter
            binding.spinnerTopSubjectFilter.setSelection(updatedList.indexOf(savedTopSubject))
        }

        bookViewModel.getAllMiddleSubjects("", "").observe(viewLifecycleOwner) { subjectNames: List<String> ->
            val updatedList = listOf("NONE") + subjectNames.sortedBy { it.lowercase() }
            val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, updatedList)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerMiddleSubjectFilter.adapter = spinnerAdapter
            binding.spinnerMiddleSubjectFilter.setSelection(updatedList.indexOf(savedMiddleSubject))
        }

        bookViewModel.getAllBottomSubjects("", "").observe(viewLifecycleOwner) { subjectNames: List<String> ->
            val updatedList = listOf("NONE") + subjectNames.sortedBy { it.lowercase() }
            val spinnerAdapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, updatedList)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.BottomSubjectFilter.adapter = spinnerAdapter
            binding.BottomSubjectFilter.setSelection(updatedList.indexOf(savedBottomSubject))
        }

        // Observe grouped subjects once, then filter locally whenever spinner values change.
        bookViewModel.getGroupedSubjects().observe(viewLifecycleOwner) { groupedSubjects ->
            allGroupedSubjects = groupedSubjects
            updateGroupedSubjectsForCurrentSelection()
        }
        binding.spinnerTopSubjectFilter.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateGroupedSubjectsForCurrentSelection()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        binding.spinnerMiddleSubjectFilter.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateGroupedSubjectsForCurrentSelection()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        binding.BottomSubjectFilter.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateGroupedSubjectsForCurrentSelection()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        // Fetch and display grouped subjects
        updateGroupedSubjectsForCurrentSelection()

        return root
    }

    private fun updateGroupedSubjectsForCurrentSelection() {
        val topSubject = binding.spinnerTopSubjectFilter.selectedItem as? String ?: "NONE"
        val middleSubject = binding.spinnerMiddleSubjectFilter.selectedItem as? String ?: "NONE"
        val bottomSubject = binding.BottomSubjectFilter.selectedItem as? String ?: "NONE"

        val filteredSubjects = allGroupedSubjects.filter { groupedSubject ->
            val subjectLevels = groupedSubject.subjects
                .lines()
                .map { it.trim() }

            val groupedTop = subjectLevels.getOrNull(0).orEmpty()
            val groupedMiddle = subjectLevels.getOrNull(1).orEmpty()
            val groupedBottom = subjectLevels.getOrNull(2).orEmpty()

            (topSubject == "NONE" || groupedTop == topSubject) &&
                    (middleSubject == "NONE" || groupedMiddle == middleSubject) &&
                    (bottomSubject == "NONE" || groupedBottom == bottomSubject)
        }

        val displayList = filteredSubjects.map { groupedSubject ->
            GroupedSubjectDisplay(
                combinedSubjects = groupedSubject.subjects,
                count = groupedSubject.count
            )
        }

        groupedSubjectsAdapter.updateGroupedSubjects(displayList)
    }

    private fun clearSubjectFilters() {
        binding.spinnerTopSubjectFilter.setSelection(0)
        binding.spinnerMiddleSubjectFilter.setSelection(0)
        binding.BottomSubjectFilter.setSelection(0)

        sharedPreferences.edit().apply {
            putString("lastTopSubject", "NONE")
            putString("lastMiddleSubject", "NONE")
            putString("lastBottomSubject", "NONE")
            apply()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}