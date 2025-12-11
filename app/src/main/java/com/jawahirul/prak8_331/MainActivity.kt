package com.jawahirul.prak8_331

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.jawahirul.prak8_331.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var booksRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding
    private lateinit var bookAdapter: BookAdapter
    private val bookList = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        bookAdapter = BookAdapter(bookList, ::onEditBook, ::onDeleteBook, ::onCompleteBook)
        binding.rvBooks.adapter = bookAdapter

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {

        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                bookList.clear()
                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    book?.let { bookList.add(it) }
                }
                if (bookList.isNotEmpty()) {
                    binding.rvBooks.visibility = View.VISIBLE
                    binding.emptyView.visibility = View.GONE
                    bookAdapter.notifyDataSetChanged()
                } else {
                    binding.rvBooks.visibility = View.GONE
                    binding.emptyView.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            val dialog = AddBookDialog(this, booksRef, null) // Pass null for adding
            dialog.show()
        }
    }

    private fun onEditBook(book: Book) {
        val dialog = AddBookDialog(this, booksRef, book)
        dialog.show()
    }

    private fun onDeleteBook(book: Book) {
        book.id?.let {
            booksRef.child(it).removeValue().addOnSuccessListener {
                Snackbar.make(binding.root, "Tugas dihapus", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun onCompleteBook(book: Book, isCompleted: Boolean) {
        val index = bookList.indexOf(book)
        if (index != -1) {
            book.completed = isCompleted
            bookAdapter.notifyItemChanged(index)
        }
        book.id?.let {
            booksRef.child(it).child("completed").setValue(isCompleted)
        }
    }
}