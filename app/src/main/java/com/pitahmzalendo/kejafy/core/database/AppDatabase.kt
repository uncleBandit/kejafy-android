package com.pitahmzalendo.kejafy.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

// v2: favorites keep a snapshot (thumbnail, price label, locked flag).
@Database(entities = [FavoriteEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}
