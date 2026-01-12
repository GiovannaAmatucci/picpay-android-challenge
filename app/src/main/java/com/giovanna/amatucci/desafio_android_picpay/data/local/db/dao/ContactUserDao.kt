package com.giovanna.amatucci.desafio_android_picpay.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.model.ContactUserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactUserDao {
    @Query("SELECT * FROM userEntity")
    fun getAllUsers(): Flow<List<ContactUserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUsers(users: List<ContactUserEntity>)

    @Query("DELETE FROM userEntity")
    suspend fun clearAll()

    @Transaction
    suspend fun updateContacts(users: List<ContactUserEntity>) {
        clearAll()
        saveUsers(users)
    }
}