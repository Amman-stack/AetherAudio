package com.aetheraudio.player.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aetheraudio.player.model.Track
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<Track>)

    @Query("DELETE FROM tracks")
    suspend fun clearTracks()

    @Query("""
        SELECT * FROM tracks 
        WHERE folderPath NOT IN (SELECT folderPath FROM excluded_folders)
        ORDER BY dateAdded DESC
    """)
    fun getAllTracksFlow(): Flow<List<Track>>

    @Query("""
        SELECT * FROM tracks 
        WHERE folderPath NOT IN (SELECT folderPath FROM excluded_folders)
        ORDER BY dateAdded DESC
    """)
    suspend fun getAllTracks(): List<Track>

    @Query("""
        SELECT * FROM tracks 
        WHERE (title LIKE '%' || :query || '%' 
           OR artist LIKE '%' || :query || '%' 
           OR album LIKE '%' || :query || '%' 
           OR path LIKE '%' || :query || '%')
          AND folderPath NOT IN (SELECT folderPath FROM excluded_folders)
        ORDER BY title ASC
    """)
    fun searchTracks(query: String): Flow<List<Track>>

    @Query("""
        SELECT * FROM tracks 
        WHERE albumId = :albumId 
          AND folderPath NOT IN (SELECT folderPath FROM excluded_folders)
        ORDER BY id ASC
    """)
    suspend fun getTracksByAlbum(albumId: Long): List<Track>

    @Query("""
        SELECT * FROM tracks 
        WHERE folderPath = :folderPath 
          AND folderPath NOT IN (SELECT folderPath FROM excluded_folders)
        ORDER BY title ASC
    """)
    suspend fun getTracksByFolder(folderPath: String): List<Track>

    @Query("SELECT COUNT(*) FROM tracks WHERE folderPath NOT IN (SELECT folderPath FROM excluded_folders)")
    fun getTrackCountFlow(): Flow<Int>

    @Query("SELECT SUM(sizeBytes) FROM tracks WHERE folderPath NOT IN (SELECT folderPath FROM excluded_folders)")
    fun getTotalSizeBytesFlow(): Flow<Long?>

    // Excluded folders management
    @Query("SELECT * FROM excluded_folders")
    fun getExcludedFoldersFlow(): Flow<List<ExcludedFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun excludeFolder(entity: ExcludedFolderEntity)

    @Delete
    suspend fun unexcludeFolder(entity: ExcludedFolderEntity)

    @Query("DELETE FROM excluded_folders WHERE folderPath = :path")
    suspend fun unexcludeFolderPath(path: String)
}
