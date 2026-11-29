package com.example.data.local

import com.example.domain.WorkspaceCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class WorkspaceCacheRepository(private val dao: WorkspaceMetadataDao) {
    val cachedWorkspaces: Flow<List<WorkspaceMetadataEntity>> = dao.observeAll()

    suspend fun syncWorkspaceCatalog() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entities = WorkspaceCatalog.all.mapIndexed { index, module ->
            val existing = dao.getById(module.id)
            WorkspaceMetadataEntity(
                id = module.id,
                title = module.title,
                shortTag = module.shortTag,
                category = module.category,
                cardLabel = module.cardLabel,
                summary = module.summary,
                safetyNote = module.safetyNote,
                kind = module.kind.name,
                quickPromptsCount = module.quickPrompts.size,
                sortOrder = index,
                accessCount = existing?.accessCount ?: 0,
                lastOpenedAtMillis = existing?.lastOpenedAtMillis,
                lastSummarySnippet = existing?.lastSummarySnippet ?: "",
                lastSyncedAtMillis = now
            )
        }
        dao.upsertAll(entities)
    }

    suspend fun recordWorkspaceOpened(workspaceId: String) = withContext(Dispatchers.IO) {
        dao.recordAccess(id = workspaceId, openedAt = System.currentTimeMillis())
    }

    suspend fun cacheWorkspaceSnippet(workspaceId: String, rawContent: String) = withContext(Dispatchers.IO) {
        val snippet = rawContent
            .replace("\n", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(140)
        if (snippet.isNotBlank()) {
            dao.updateLastSnippet(
                id = workspaceId,
                snippet = snippet,
                syncedAt = System.currentTimeMillis()
            )
        }
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        dao.clearAll()
    }
}
