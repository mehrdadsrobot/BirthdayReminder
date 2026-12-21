package com.example.birthdayreminder

import kotlinx.coroutines.flow.Flow

class BirthdayRepository(private val birthdayDao: BirthdayDao) {
    val allBirthdays: Flow<List<Birthday>> = birthdayDao.getAllBirthdays()

    suspend fun insert(birthday: Birthday) = birthdayDao.insert(birthday)
    suspend fun delete(birthday: Birthday) = birthdayDao.delete(birthday)
}
