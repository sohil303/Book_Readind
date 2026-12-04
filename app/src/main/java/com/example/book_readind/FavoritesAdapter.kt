package com.example.book_readind

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

data class FavoriteBookItem(
    val bookId: String,
    val title: String,
    val author: String,
    val rating: Double,
    val category: String,
    val coverResId: Int = R.drawable.book_cover_ancient_code,
    val coverUrl: String = "",
    var isFavorite: Boolean = true
)

class FavoritesAdapter(
    private var favoriteList: MutableList<FavoriteBookItem>,
    private val onBookClick: (FavoriteBookItem) -> Unit,
    private val onReadNowClick: (FavoriteBookItem) -> Unit,
    private val onHeartClick: (FavoriteBookItem, Int) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder>() {

    class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgFavCover: ImageView = itemView.findViewById(R.id.imgFavCover)
        val tvFavTitle: TextView = itemView.findViewById(R.id.tvFavTitle)
        val tvFavAuthor: TextView = itemView.findViewById(R.id.tvFavAuthor)
        val tvFavRating: TextView = itemView.findViewById(R.id.tvFavRating)
        val tvFavCategory: TextView = itemView.findViewById(R.id.tvFavCategory)
        val btnFavReadNow: MaterialButton = itemView.findViewById(R.id.btnFavReadNow)
        val btnFavHeart: ImageView = itemView.findViewById(R.id.btnFavHeart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_book, parent, false)
        return FavoriteViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        val item = favoriteList[position]
        ImageUtils.loadBookCover(holder.itemView.context, item.coverUrl, holder.imgFavCover, item.coverResId)
        holder.tvFavTitle.text = item.title
        holder.tvFavAuthor.text = item.author
        holder.tvFavRating.text = String.format("%.1f", item.rating)
        holder.tvFavCategory.text = item.category

        if (item.isFavorite) {
            holder.btnFavHeart.setImageResource(R.drawable.ic_heart_filled_red)
            holder.btnFavHeart.clearColorFilter()
        } else {
            holder.btnFavHeart.setImageResource(R.drawable.ic_favorites)
            holder.btnFavHeart.setColorFilter(android.graphics.Color.parseColor("#0F172A"))
        }

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < favoriteList.size) {
                onBookClick(favoriteList[pos])
            }
        }

        holder.btnFavReadNow.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < favoriteList.size) {
                onReadNowClick(favoriteList[pos])
            }
        }

        holder.btnFavHeart.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION && pos < favoriteList.size) {
                onHeartClick(favoriteList[pos], pos)
            }
        }
    }

    override fun getItemCount(): Int = favoriteList.size

    fun updateList(newList: List<FavoriteBookItem>) {
        favoriteList = newList.toMutableList()
        notifyDataSetChanged()
    }
}
