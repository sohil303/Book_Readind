package com.example.book_readind

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AllBooksAdapter(
    private var bookList: List<BookModel>,
    private val favoriteIds: MutableSet<String> = mutableSetOf(),
    private val showFavoriteButton: Boolean = true,
    private val onFavoriteToggle: ((BookModel, Boolean) -> Unit)? = null,
    private val onItemClick: (BookModel) -> Unit
) : RecyclerView.Adapter<AllBooksAdapter.BookGridViewHolder>() {

    class BookGridViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBookCover: ImageView = itemView.findViewById(R.id.imgBookCover)
        val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
        val tvBookRating: TextView = itemView.findViewById(R.id.tvBookRating)
        val btnGridFavorite: FrameLayout = itemView.findViewById(R.id.btnGridFavorite)
        val imgGridHeart: ImageView = itemView.findViewById(R.id.imgGridHeart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookGridViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_grid_book, parent, false)
        return BookGridViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookGridViewHolder, position: Int) {
        val book = bookList[position]

        ImageUtils.loadBookCover(holder.itemView.context, book.frontCoverUri, holder.imgBookCover, book.coverResId)

        holder.tvBookTitle.text = book.title
        holder.tvBookAuthor.text = book.author
        holder.tvBookRating.text = if (book.rating <= 0.0) "New" else String.format("%.1f", book.rating)

        if (showFavoriteButton) {
            holder.btnGridFavorite.visibility = View.VISIBLE
            val isFav = favoriteIds.contains(book.id)
            updateHeart(holder.imgGridHeart, isFav)
        } else {
            holder.btnGridFavorite.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onItemClick(bookList[pos])
            }
        }

        holder.btnGridFavorite.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                val current = bookList[pos]
                val newFav = !favoriteIds.contains(current.id)
                if (newFav) {
                    favoriteIds.add(current.id)
                } else {
                    favoriteIds.remove(current.id)
                }
                updateHeart(holder.imgGridHeart, newFav)
                onFavoriteToggle?.invoke(current, newFav)
            }
        }
    }

    private fun updateHeart(img: ImageView, isFav: Boolean) {
        if (isFav) {
            img.setImageResource(R.drawable.ic_heart_filled_red)
            img.clearColorFilter()
        } else {
            img.setImageResource(R.drawable.ic_favorites)
            img.setColorFilter(android.graphics.Color.parseColor("#0F172A"))
        }
    }

    override fun getItemCount(): Int = bookList.size

    fun updateBooks(newList: List<BookModel>, newFavs: Set<String>? = null) {
        bookList = newList
        if (newFavs != null) {
            favoriteIds.clear()
            favoriteIds.addAll(newFavs)
        }
        notifyDataSetChanged()
    }
}
