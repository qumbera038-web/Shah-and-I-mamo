package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceMetadataDao {
    @Query("SELECT * FROM workspace_metadata ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<WorkspaceMetadataEntity>>

    @Query("SELECT * FROM workspace_metadata WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WorkspaceMetadataEntity?

    @Query("SELECT COUNT(*) FROM workspace_metadata")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WorkspaceMetadataEntity>)

    @Query("UPDATE workspace_metadata SET accessCount = accessCount + 1, lastOpenedAtMillis = :openedAt WHERE id = :id")
    suspend fun recordAccess(id: String, openedAt: Long)

    @Query("UPDATE workspace_metadata SET lastSummarySnippet = :snippet, lastSyncedAtMillis = :syncedAt WHERE id = :id")
    suspend fun updateLastSnippet(id: String, snippet: String, syncedAt: Long)

    @Query("DELETE FROM workspace_metadata")
    suspend fun clearAll()
}
