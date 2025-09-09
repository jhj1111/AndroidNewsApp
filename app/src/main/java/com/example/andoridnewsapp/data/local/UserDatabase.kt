package com.example.andoridnewsapp.data.local

//import android.content.Context
//import androidx.room.Database
//import androidx.room.Room
//import androidx.room.RoomDatabase
//import androidx.room.TypeConverters
//import com.example.andoridnewsapp.data.local.converter.DateConverter
//import com.example.andoridnewsapp.data.local.dao.ProductDao
//import com.example.andoridnewsapp.data.local.dao.ShoppingCacheDao
//import com.example.andoridnewsapp.data.local.dao.UserDao
//import com.example.andoridnewsapp.data.local.entry.SearchHistory
//import com.example.andoridnewsapp.data.local.entry.User
//import com.example.andoridnewsapp.data.local.entry.UserPreferences
//import com.example.andoridnewsapp.data.local.entry.Wishlist

//@Database(
//    entities = [SearchHistory::class, User::class, UserPreferences::class, Wishlist::class],
//    version = 1,
//    exportSchema = false
//)
//@TypeConverters(DateConverter::class)
//abstract class UserDatabase : RoomDatabase() {
//    abstract fun userDao(): UserDao
//
//    companion object {
//        @Volatile
//        private var INSTANCE: UserDatabase? = null
//
//        fun getInstance(context: Context): UserDatabase {
//            return INSTANCE ?: synchronized(this) {
//                val instance = Room.databaseBuilder(
//                    context.applicationContext,
//                    UserDatabase::class.java,
//                    "user_database"
//                ).build()
//                INSTANCE = instance
//                instance
//            }
//        }
//    }
//}