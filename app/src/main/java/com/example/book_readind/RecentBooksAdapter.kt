package com.example.book_readind

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecentBooksAdapter(
    private var bookList: List<BookModel>,
    private val onItemClick: (BookModel) -> Unit
) : RecyclerView.Adapter<RecentBooksAdapter.RecentBookViewHolder>() {

    class RecentBookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBookCover: ImageView = itemView.findViewById(R.id.imgBookCover)
        val tvBadgeNew: TextView = itemView.findViewById(R.id.tvBadgeNew)
        val tvBadgeCategory: TextView = itemView.findViewById(R.id.tvBadgeCategory)
        val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentBookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_book, parent, false)
        return RecentBookViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecentBookViewHolder, position: Int) {
        val book = bookList[position]

        ImageUtils.loadBookCover(holder.itemView.context, book.frontCoverUri, holder.imgBookCover, book.coverResId)

        holder.tvBookTitle.text = book.title
        holder.tvBookAuthor.text = book.author
        holder.tvRating.text = if (book.rating <= 0.0) "New" else String.format("%.1f", book.rating)
        holder.tvBadgeCategory.text = book.genres.firstOrNull()?.uppercase() ?: "GENERAL"

        val isCustomOrRecent = book.id.startsWith("book_") || position < 3
        holder.tvBadgeNew.visibility = if (isCustomOrRecent) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onItemClick(bookList[pos])
            }
        }
    }

    override fun getItemCount(): Int = bookList.size

    fun updateBooks(newBooks: List<BookModel>) {
        bookList = newBooks
        notifyDataSetChanged()
    }
}
