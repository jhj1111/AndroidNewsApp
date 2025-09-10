package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.andoridnewsapp.data.local.entry.UserInteraction

@Dao
interface UserInteractionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(interaction: UserInteraction)

    @Query("SELECT * FROM user_interactions WHERE user_id = :userId")
    suspend fun getUserInteractions(userId: String): List<UserInteraction>
}
