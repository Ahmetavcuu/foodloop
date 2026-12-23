package com.foodloop.app

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.foodloop.app.data.AppDatabase
import com.foodloop.app.data.ProductRepository
import com.foodloop.app.data.getRoomDatabase
import com.foodloop.app.premium.AndroidPremiumStore
import com.foodloop.app.reminder.AndroidReminderScheduler

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<AppDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("foodloop.db")
    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}

object DatabaseProvider {
    @Volatile private var instance: AppDatabase? = null

    fun get(context: Context): AppDatabase =
        instance ?: synchronized(this) {
            instance ?: getRoomDatabase(getDatabaseBuilder(context)).also { instance = it }
        }
}

fun createRepository(context: Context): ProductRepository =
    ProductRepository(
        dao = DatabaseProvider.get(context).productDao(),
        scheduler = AndroidReminderScheduler(context.applicationContext),
        premiumStore = AndroidPremiumStore(context.applicationContext),
    )
