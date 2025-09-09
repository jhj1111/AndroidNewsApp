package com.example.andoridnewsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.andoridnewsapp.data.local.entry.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user")
    fun getAllUsers(): Flow<List<User>>

    @Query("""
        SELECT * FROM user
        WHERE user_id == :userId
        """)
    suspend fun getUserByUserId(userId: String): User?

    @Query("SELECT * FROM user WHERE nickname LIKE '%' || :nickname || '%'")
    suspend fun findUserByNickname(nickname: String): List<User?>

    @Insert
    suspend fun insert(user: User): Long

    @Update
    suspend fun update(user: User)

    @Delete
    suspend fun delete(user: User)
}
