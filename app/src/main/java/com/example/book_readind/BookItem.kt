package com.example.book_readind

data class BookItem(
    val id: Int,
    val title: String,
    val author: String,
    val category: String,
    val isGreenTag: Boolean,
    val rating: Double,
    val quote: String,
    val coverBgColor: Int,
    val coverAccentColor: Int,
    var isBookmarked: Boolean = false
)
