package com.aetheraudio.player.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "excluded_folders")
data class ExcludedFolderEntity(
    @PrimaryKey val folderPath: String,
    val dateExcluded: Long = System.currentTimeMillis()
)
