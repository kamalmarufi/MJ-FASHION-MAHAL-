package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Product::class, CartItem::class, WishlistItem::class, Order::class],
    version = 1,
    exportSchema = false
)
abstract class FashionDatabase : RoomDatabase() {
    abstract fun fashionDao(): FashionDao

    companion object {
        @Volatile
        private var INSTANCE: FashionDatabase? = null

        fun getDatabase(context: Context): FashionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FashionDatabase::class.java,
                    "fashion_mahal_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
