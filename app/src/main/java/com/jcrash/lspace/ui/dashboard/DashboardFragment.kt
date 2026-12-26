package com.jcrash.lspace.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.jcrash.lspace.data.database.BookDatabase
import com.jcrash.lspace.data.repository.BookRepository
import com.jcrash.lspace.databinding.FragmentDashboardBinding
import com.jcrash.lspace.ui.main.BookAdapter
import com.jcrash.lspace.ui.scan.BookScannerLauncher
import com.jcrash.lspace.ui.viewmodel.BookViewModel
import com.jcrash.lspace.ui.viewmodel.BookViewModelFactory

class DashboardFragment : Fragment() {

    private lateinit var bookAdapter: BookAdapter
    private lateinit var bookScannerLauncher: BookScannerLauncher

    private val bookViewModel: BookViewModel by viewModels {
        BookViewModelFactory(BookRepository(BookDatabase.getDatabase(requireContext()).bookDao()))
    }

    private var _binding: FragmentDashboardBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val dashboardViewModel =
            ViewModelProvider(this).get(DashboardViewModel::class.java)

        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        val root: View = binding.root
        bookScannerLauncher = BookScannerLauncher(this, bookViewModel)

        binding.scanButton.setOnClickListener {
            bookScannerLauncher.startScan()
        }

//        val textView: TextView = binding.textDashboard
//        dashboardViewModel.text.observe(viewLifecycleOwner) {
//            textView.text = it
//        }
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}