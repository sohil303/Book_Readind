package com.example.book_readind

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AllBooksAdapter(
    private val bookList: List<BookModel>,
    private val onItemClick: (BookModel) -> Unit
) : RecyclerView.Adapter<AllBooksAdapter.BookGridViewHolder>() {

    class BookGridViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBookCover: ImageView = itemView.findViewById(R.id.imgBookCover)
        val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookGridViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_grid_book, parent, false)
        return BookGridViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookGridViewHolder, position: Int) {
        val book = bookList[position]
        holder.imgBookCover.setImageResource(book.coverResId)
        holder.tvBookTitle.text = book.title
        holder.tvBookAuthor.text = book.author

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onItemClick(bookList[pos])
            }
        }
    }

    override fun getItemCount(): Int = bookList.size
}
