package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {

    @Query("SELECT * FROM video_items ORDER BY lastPlayedAt DESC, addedAt DESC")
    fun observeAllVideos(): Flow<List<VideoItemEntity>>

    @Query("SELECT * FROM video_items WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 20")
    fun observeHistory(): Flow<List<VideoItemEntity>>

    @Query("SELECT * FROM video_items WHERE uri = :uri LIMIT 1")
    suspend fun getByUri(uri: String): VideoItemEntity?

    @Query("SELECT * FROM video_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VideoItemEntity?

    @Query("SELECT COUNT(*) FROM video_items")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(item: VideoItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: VideoItemEntity): Long

    @Query(
        """
        UPDATE video_items
        SET lastPositionMs = :positionMs,
            durationMs = CASE WHEN :durationMs > 0 THEN :durationMs ELSE durationMs END,
            lastPlayedAt = :playedAt,
            resolutionLabel = CASE WHEN :resolutionLabel != '' THEN :resolutionLabel ELSE resolutionLabel END,
            codecLabel = CASE WHEN :codecLabel != '' THEN :codecLabel ELSE codecLabel END
        WHERE id = :id
        """
    )
    suspend fun updatePlaybackProgress(
        id: Long,
        positionMs: Long,
        durationMs: Long,
        playedAt: Long,
        resolutionLabel: String,
        codecLabel: String
    )

    @Query("UPDATE video_items SET playCount = playCount + 1, lastPlayedAt = :playedAt WHERE id = :id")
    suspend fun recordPlayStart(id: Long, playedAt: Long)

    @Query("UPDATE video_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE video_items SET externalSubtitleUri = :subtitleUri WHERE id = :id")
    suspend fun setExternalSubtitle(id: Long, subtitleUri: String?)

    @Query("UPDATE video_items SET lastPositionMs = 0, lastPlayedAt = 0 WHERE lastPlayedAt > 0")
    suspend fun clearHistory()

    @Query("DELETE FROM video_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM video_items WHERE sourceType = 'CURATED'")
    suspend fun deleteCuratedVideos()
}
