package com.jawahirul.prak8_331

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.jawahirul.prak8_331.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book?
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))
        val dialog = MaterialAlertDialogBuilder(context)
            .setView(dialogBinding.root)
            .setCancelable(false)
            .create()

        // Set initial state for edit mode
        if (book != null) {
            dialogBinding.tvDialogTitle.text = "Edit Tugas"
            dialogBinding.editTextTitleBook.setText(book.title)
            dialogBinding.editTextDescription.setText(book.description)
            dialogBinding.editTextRelease.setText(book.releaseDate)
        }

        dialogBinding.editTextRelease.setOnClickListener {
            showDatePicker(dialogBinding)
        }

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.editTextTitleBook.text.toString().trim()
            val description = dialogBinding.editTextDescription.text.toString().trim()
            val releaseDate = dialogBinding.editTextRelease.text.toString().trim()

            if (title.isEmpty() || releaseDate.isEmpty()) {
                // This could be improved with TextInputLayout error
                return@setOnClickListener
            }

            saveDataToFirebase(title, description, releaseDate)
            dialog.dismiss()
        }

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    private fun showDatePicker(binding: UploadDialogBinding) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, selectedDay)
                }
                val dateFormat = SimpleDateFormat("d/MM/yyyy", Locale.getDefault())
                binding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
            },
            year, month, day
        )

        // Set the minimum date to today
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    private fun saveDataToFirebase(title: String, description: String, releaseDate: String) {
        if (book != null) {
            // Update existing book
            val updatedBook = book.copy(title = title, description = description, releaseDate = releaseDate)
            book.id?.let {
                booksRef.child(it).setValue(updatedBook)
            }
        } else {
            // Add new book
            val id = booksRef.push().key
            val newBook = Book(id, title, description, releaseDate, false)
            id?.let {
                booksRef.child(it).setValue(newBook)
            }
        }
    }
}