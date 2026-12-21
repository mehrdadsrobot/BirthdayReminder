package com.example.birthdayreminder

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BirthdayDao {
    @Query("SELECT * FROM birthdays")
    fun getAllBirthdays(): Flow<List<Birthday>>

    @Query("SELECT * FROM birthdays")
    suspend fun getAllBirthdaysOnce(): List<Birthday>

    @Insert
    suspend fun insert(birthday: Birthday)

    @Delete
    suspend fun delete(birthday: Birthday)
}
