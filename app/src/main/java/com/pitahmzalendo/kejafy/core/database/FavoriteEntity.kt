package com.pitahmzalendo.kejafy.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A listing the user saved, with enough of it to show in Saved without the network. */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val listingId: Long,
    /** Null for a members-only listing saved while it was locked. */
    val title: String?,
    val neighbourhood: String?,
    val priceLabel: String?,
    val thumbnailUrl: String?,
    val isLocked: Boolean,
    val savedAt: Long = System.currentTimeMillis()
)
