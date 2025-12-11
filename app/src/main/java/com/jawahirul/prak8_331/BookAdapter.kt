package com.jawahirul.prak8_331

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.jawahirul.prak8_331.databinding.ItemBookBinding

class BookAdapter(
    private val books: MutableList<Book>,
    private val onEdit: (Book) -> Unit,
    private val onDelete: (Book) -> Unit,
    private val onComplete: (Book, Boolean) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(book: Book, onEdit: (Book) -> Unit, onDelete: (Book) -> Unit, onComplete: (Book, Boolean) -> Unit) {
            binding.tvTitle.text = book.title
            binding.tvDescription.text = book.description
            binding.tvRelease.text = book.releaseDate
            val context = itemView.context


            if (book.completed) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTitle.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                binding.tvDescription.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                binding.tvRelease.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTitle.setTextColor(ContextCompat.getColor(context, android.R.color.black))
                binding.tvDescription.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                binding.tvRelease.setTextColor(Color.parseColor("#4338ca"))
            }

            binding.checkbox.setOnCheckedChangeListener(null) // Avoid recursion
            binding.checkbox.isChecked = book.completed
            binding.checkbox.setOnCheckedChangeListener { _, isChecked ->
                onComplete(book, isChecked)
            }

            binding.ivDelete.setOnClickListener { onDelete(book) }
            itemView.setOnClickListener { onEdit(book) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]
        holder.bind(book, onEdit, onDelete, onComplete)
    }

    override fun getItemCount() = books.size
}