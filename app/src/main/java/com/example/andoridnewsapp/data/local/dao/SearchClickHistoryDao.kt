package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy

import com.example.andoridnewsapp.data.local.entry.SearchClickHistory

@Dao
interface SearchClickHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(searchClickHistory: SearchClickHistory)
}
