package com.example.book_readind

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SearchResultAdapter(
    private var bookList: MutableList<BookModel>,
    private val favoriteBookIds: MutableSet<String>,
    private val onItemClick: (BookModel) -> Unit,
    private val onBookmarkClick: (BookModel, Boolean) -> Unit
) : RecyclerView.Adapter<SearchResultAdapter.SearchViewHolder>() {

    class SearchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBookCover: ImageView = itemView.findViewById(R.id.imgBookCover)
        val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
        val tvCategoryTag: TextView = itemView.findViewById(R.id.tvCategoryTag)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val tvQuote: TextView = itemView.findViewById(R.id.tvQuote)
        val btnBookmark: ImageView = itemView.findViewById(R.id.btnBookmark)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_book, parent, false)
        return SearchViewHolder(view)
    }

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        val book = bookList[position]

        holder.tvBookTitle.text = book.title
        holder.tvBookAuthor.text = book.author
        holder.tvRating.text = book.rating.toString()

        val category = book.genres.firstOrNull()?.uppercase() ?: "GENERAL"
        holder.tvCategoryTag.text = category

        if (position % 2 == 0) {
            holder.tvCategoryTag.setBackgroundResource(R.drawable.bg_tag_pill_green)
            holder.tvCategoryTag.setTextColor(Color.parseColor("#15803D"))
        } else {
            holder.tvCategoryTag.setBackgroundResource(R.drawable.bg_tag_pill_blue)
            holder.tvCategoryTag.setTextColor(Color.parseColor("#1D4ED8"))
        }

        // Description preview / quote snippet
        val quoteText = if (book.description.length > 50) {
            "\"${book.description.take(50).trim()}...\""
        } else {
            "\"${book.description}\""
        }
        holder.tvQuote.text = quoteText

        // Cover Image
        if (book.coverResId != 0) {
            holder.imgBookCover.setImageResource(book.coverResId)
        } else {
            holder.imgBookCover.setImageResource(R.drawable.book_cover_detail)
        }

        // Bookmark icon state
        val isBookmarked = favoriteBookIds.contains(book.id)
        if (isBookmarked) {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_filled)
            holder.btnBookmark.setColorFilter(Color.parseColor("#2563EB"))
        } else {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_outline)
            holder.btnBookmark.setColorFilter(Color.parseColor("#94A3B8"))
        }

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onItemClick(bookList[pos])
            }
        }

        holder.btnBookmark.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                val currentBook = bookList[pos]
                val willBookmark = !favoriteBookIds.contains(currentBook.id)
                if (willBookmark) {
                    favoriteBookIds.add(currentBook.id)
                } else {
                    favoriteBookIds.remove(currentBook.id)
                }
                notifyItemChanged(pos)
                onBookmarkClick(currentBook, willBookmark)
            }
        }
    }

    override fun getItemCount(): Int = bookList.size

    fun updateData(newList: List<BookModel>) {
        bookList = newList.toMutableList()
        notifyDataSetChanged()
    }
}
