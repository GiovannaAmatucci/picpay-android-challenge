package com.giovanna.amatucci.desafio_android_picpay.data.local.db.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.AppDatabase
import com.giovanna.amatucci.desafio_android_picpay.data.local.db.model.ContactUserEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContactUserDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ContactUserDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries()
            .build()
        dao = db.contactUserDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun saveUsers_shouldInsertData() = runBlocking {
        val user = ContactUserEntity(1, "Teste", "img", "user")
        dao.saveUsers(listOf(user))

        val result = dao.getAllUsers().first()
        assertEquals(1, result.size)
        assertEquals("Teste", result[0].name)
    }

    @Test
    fun updateContactsSmart_shouldReplaceData_andRemoveOldOnes() = runBlocking {
        // GIVEN
        val oldUsers = listOf(
            ContactUserEntity(1, "User 1", "img", "u1"),
            ContactUserEntity(2, "User 2", "img", "u2")
        )
        dao.saveUsers(oldUsers)

        // WHEN
        val newUsers = listOf(
            ContactUserEntity(2, "User 2 Updated", "img", "u2"),
            ContactUserEntity(3, "User 3 New", "img", "u3")
        )
        dao.updateContacts(newUsers)

        // THEN
        val storedUsers = dao.getAllUsers().first()
        assertEquals(2, storedUsers.size)

        assertTrue(storedUsers.none { it.id == 1 })

        val user2 = storedUsers.find { it.id == 2 }
        assertEquals("User 2 Updated", user2?.name)

        val user3 = storedUsers.find { it.id == 3 }
        assertEquals("User 3 New", user3?.name)
    }
}