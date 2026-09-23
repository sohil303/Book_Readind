package com.example.book_readind

import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView

class AdminBooksAdapter(
    private var bookList: List<BookModel>,
    private val onItemClick: (BookModel) -> Unit,
    private val onEditClick: (BookModel) -> Unit,
    private val onDeleteClick: (BookModel) -> Unit,
    private val onStatusToggleClick: (BookModel) -> Unit,
    private val onOptionsClick: (BookModel, View) -> Unit
) : RecyclerView.Adapter<AdminBooksAdapter.AdminBookViewHolder>() {

    class AdminBookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBookThumb: ShapeableImageView = itemView.findViewById(R.id.imgBookThumb)
        val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
        val tvBookBadge: TextView = itemView.findViewById(R.id.tvBookBadge)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val btnEditBook: ImageView = itemView.findViewById(R.id.btnEditBook)
        val btnDeleteBook: ImageView = itemView.findViewById(R.id.btnDeleteBook)
        val btnBookOptions: ImageView = itemView.findViewById(R.id.btnBookOptions)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminBookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_book, parent, false)
        return AdminBookViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminBookViewHolder, position: Int) {
        val book = bookList[position]

        // Load thumbnail: from frontCoverUri if custom, or drawable resId
        if (!book.frontCoverUri.isNullOrEmpty()) {
            try {
                holder.imgBookThumb.setImageURI(Uri.parse(book.frontCoverUri))
            } catch (e: Exception) {
                holder.imgBookThumb.setImageResource(book.coverResId)
            }
        } else {
            holder.imgBookThumb.setImageResource(book.coverResId)
        }

        holder.tvBookTitle.text = book.title
        holder.tvBookAuthor.text = book.author
        val genre = book.genres.firstOrNull() ?: "General"
        holder.tvBookBadge.text = "★ ${book.rating} • ${book.pagesCount} Pgs • $genre"

        // Status badge setup
        val isActive = book.status.equals("Active", ignoreCase = true)
        if (isActive) {
            holder.tvStatusBadge.text = "● Active"
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_active)
            holder.tvStatusBadge.setTextColor(Color.parseColor("#059669"))
        } else {
            holder.tvStatusBadge.text = "● Inactive"
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_inactive)
            holder.tvStatusBadge.setTextColor(Color.parseColor("#EF4444"))
        }

        holder.tvStatusBadge.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onStatusToggleClick(bookList[pos])
            }
        }

        holder.btnEditBook.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onEditClick(bookList[pos])
            }
        }

        holder.btnDeleteBook.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onDeleteClick(bookList[pos])
            }
        }

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onItemClick(bookList[pos])
            }
        }

        holder.btnBookOptions.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < bookList.size) {
                onOptionsClick(bookList[pos], it)
            }
        }
    }

    override fun getItemCount(): Int = bookList.size

    fun updateBooks(newList: List<BookModel>) {
        bookList = newList
        notifyDataSetChanged()
    }
}
