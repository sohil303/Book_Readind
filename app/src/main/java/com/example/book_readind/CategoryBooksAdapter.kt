package com.example.book_readind

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class CategoryBooksAdapter(
    private var books: List<BookModel>,
    initialFavorites: Set<String>,
    private val onBookClick: (BookModel) -> Unit,
    private val onReadNowClick: (BookModel) -> Unit,
    private val onFavoriteToggle: (BookModel, Boolean) -> Unit
) : RecyclerView.Adapter<CategoryBooksAdapter.CategoryBookViewHolder>() {

    private val favoriteSet = mutableSetOf<String>().apply { addAll(initialFavorites) }

    fun updateData(newBooks: List<BookModel>) {
        this.books = newBooks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryBookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_book, parent, false)
        return CategoryBookViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryBookViewHolder, position: Int) {
        val book = books[position]
        holder.bind(book)
    }

    override fun getItemCount(): Int = books.size

    inner class CategoryBookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardCategoryBook: View = itemView.findViewById(R.id.cardCategoryBook)
        private val imgBookCover: ImageView = itemView.findViewById(R.id.imgBookCover)
        private val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        private val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
        private val tvBookRating: TextView = itemView.findViewById(R.id.tvBookRating)
        private val tvBookPages: TextView = itemView.findViewById(R.id.tvBookPages)
        private val btnReadNow: MaterialButton = itemView.findViewById(R.id.btnReadNow)
        private val btnFavoriteHeart: FrameLayout = itemView.findViewById(R.id.btnFavoriteHeart)
        private val imgFavoriteHeart: ImageView = itemView.findViewById(R.id.imgFavoriteHeart)

        fun bind(book: BookModel) {
            ImageUtils.loadBookCover(itemView.context, book.frontCoverUri, imgBookCover, book.coverResId)
            tvBookTitle.text = book.title
            tvBookAuthor.text = book.author
            tvBookRating.text = String.format("%.1f", book.rating)
            tvBookPages.text = "${book.pagesCount} Pages"

            val isFav = favoriteSet.contains(book.id)
            updateHeartUI(isFav)

            cardCategoryBook.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION && pos < books.size) {
                    onBookClick(books[pos])
                }
            }

            btnReadNow.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION && pos < books.size) {
                    onReadNowClick(books[pos])
                }
            }

            btnFavoriteHeart.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION && pos < books.size) {
                    val currentBook = books[pos]
                    val newFav = !favoriteSet.contains(currentBook.id)
                    if (newFav) {
                        favoriteSet.add(currentBook.id)
                    } else {
                        favoriteSet.remove(currentBook.id)
                    }
                    updateHeartUI(newFav)
                    onFavoriteToggle(currentBook, newFav)
                }
            }
        }

        private fun updateHeartUI(isFav: Boolean) {
            if (isFav) {
                imgFavoriteHeart.setImageResource(R.drawable.ic_heart_filled_red)
                imgFavoriteHeart.clearColorFilter()
            } else {
                imgFavoriteHeart.setImageResource(R.drawable.ic_favorites)
                imgFavoriteHeart.setColorFilter(Color.parseColor("#94A3B8"))
            }
        }
    }
}
