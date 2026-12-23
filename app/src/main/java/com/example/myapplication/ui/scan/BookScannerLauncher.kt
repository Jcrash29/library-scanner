package com.example.myapplication.ui.scan

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.BookDetails
import com.example.myapplication.LibraryOfCongressSearch
import com.example.myapplication.OpenLibrarySearch
import com.example.myapplication.normalizeAuthor
import com.example.myapplication.ui.viewmodel.BookViewModel
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.example.myapplication.data.model.BookEntry
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class BookScannerLauncher(
    private val fragment: Fragment,
    private val bookViewModel: BookViewModel
) {
    fun startScan() {
        println("Scan Clicked!")

        checkPermission(Manifest.permission.CAMERA, 100)

        val scanner = GmsBarcodeScanning.getClient(fragment.requireContext())
        fragment.lifecycleScope.launch {
            try {
                val bookEntryResult = scan(scanner)
                bookEntryResult
                    .onSuccess {
                        val bookId = addBookProcess(it)
                        if (bookId > 0) {
                            val intent = Intent(fragment.requireContext(), BookDetails::class.java).apply {
                                putExtra("bookId", bookId)
                            }
                            fragment.startActivity(intent)
                        }
                    }
                    .onFailure { error ->
                        errorFindingBookMsg()
                        println("Failed: ${error.message}")
                    }
            } catch (error: Exception) {
                println("Exception during scan: ${error.message}")
                AlertDialog.Builder(fragment.requireContext())
                    .setTitle("Unable to access Website")
                    .setMessage("Website might be down, or you are not connected to the internet. Website: http://lx2.loc.gov:210/lcdb")
                    .show()
            }
        }
    }

    private fun checkPermission(permission: String, requestCode: Int) {
        if (ContextCompat.checkSelfPermission(fragment.requireContext(), permission) == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(fragment.requireContext() as Activity, arrayOf(permission), requestCode)
        } else {
            println("Permission already granted")
        }
    }

    private suspend fun addBookProcess(bookEntry: BookEntry): Int {
        val normalizedBookEntry = bookEntry.copy(author = normalizeAuthor(bookEntry.author))
        val isDuplicate = bookViewModel.isDuplicate(normalizedBookEntry)

        return if (isDuplicate) {
            val userConfirmed = showDuplicateDialog(normalizedBookEntry)
            if (userConfirmed) {
                withContext(Dispatchers.IO) {
                    bookViewModel.addBook(normalizedBookEntry)
                }.toInt()
            } else {
                -1
            }
        } else {
            withContext(Dispatchers.IO) {
                bookViewModel.addBook(normalizedBookEntry)
            }.toInt()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, DelicateCoroutinesApi::class)
    private suspend fun scan(scanner: GmsBarcodeScanner): Result<BookEntry> {
        return suspendCancellableCoroutine { cont ->
            scanner.startScan()
                .addOnSuccessListener { barCode ->
                    GlobalScope.launch(Dispatchers.IO) {
                        LibraryOfCongressSearch().getBook(barCode.rawValue.toString())
                            .onSuccess { bookEntry ->
                                cont.resume(Result.success(bookEntry))
                            }
                            .onFailure {
                                OpenLibrarySearch()
                                    .getBook(barCode.rawValue.toString())
                                    .onSuccess { bookEntry ->
                                        cont.resume(Result.success(bookEntry))
                                    }
                                    .onFailure { error ->
                                        cont.resume(Result.failure<BookEntry>(error))
                                    }
                            }
                    }
                }
                .addOnCanceledListener {
                    cont.resume(Result.failure<BookEntry>(Exception("Scan canceled")))
                }
                .addOnFailureListener { error ->
                    println("Task failed with an exception")
                    println(error.message)
                    cont.resume(Result.failure<BookEntry>(error))
                }
        }
    }

    private suspend fun showDuplicateDialog(newBook: BookEntry): Boolean {
        return suspendCancellableCoroutine { cont ->
            AlertDialog.Builder(fragment.requireContext())
                .setTitle("Duplicate Book")
                .setMessage("A book with the title \"${newBook.title}\" already exists. Do you want to add it anyway?")
                .setPositiveButton("Yes") { _, _ ->
                    cont.resume(true)
                }
                .setNegativeButton("No") { _, _ ->
                    cont.resume(false)
                }
                .show()
        }
    }

    private fun errorFindingBookMsg() {
        AlertDialog.Builder(fragment.requireContext())
            .setTitle("Unable to find this book")
            .setMessage("Consider retrying or manually entering")
            .setPositiveButton("Close", null)
            .show()
    }
}