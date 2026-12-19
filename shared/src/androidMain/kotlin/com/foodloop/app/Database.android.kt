package com.foodloop.app

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.foodloop.app.data.AppDatabase
import com.foodloop.app.data.getRoomDatabase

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
