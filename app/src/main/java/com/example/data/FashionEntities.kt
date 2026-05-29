package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val brand: String = "MJ FASHION MAHAL",
    val description: String,
    val price: Double,
    val originalPrice: Double, // to show percentage discount (original vs sale price)
    val category: String, // Men, Women, Kids, Shoes, Accessories
    val imageUrl: String, // Web images or premium design gradients
    val sizes: String, // Comma-separated: "S,M,L,XL" or numbers
    val colors: String, // Comma-separated hex or names: "Pure Black,Rich Gold,Pearl White"
    val rating: Double,
    val reviewsCount: Int,
    val isFeatured: Boolean = false,
    val isRecommended: Boolean = false,
    val isReel: Boolean = false,
    val videoUrl: String? = null // for fashion reels/video section placeholder
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val selectedSize: String,
    val selectedColor: String,
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val address: String,
    val phone: String,
    val paymentMethod: String,
    val totalAmount: Double,
    val itemsSummary: String, // e.g. "Zara Suit x1 (Size: L), Italian Loafers x1"
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Placed" // Placed, Processing, Dispatched, Delivered
)
