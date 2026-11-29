package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.WorkspaceCatalog
import com.example.domain.WorkspaceKind
import com.example.domain.WorkspaceModule

@Entity(tableName = "workspace_metadata")
data class WorkspaceMetadataEntity(
    @PrimaryKey val id: String,
    val title: String,
    val shortTag: String,
    val category: String,
    val cardLabel: String,
    val summary: String,
    val safetyNote: String,
    val kind: String,
    val quickPromptsCount: Int,
    val sortOrder: Int,
    val accessCount: Int = 0,
    val lastOpenedAtMillis: Long? = null,
    val lastSummarySnippet: String = "",
    val lastSyncedAtMillis: Long = System.currentTimeMillis()
) {
    fun toWorkspaceModule(): WorkspaceModule {
        val catalogEntry = WorkspaceCatalog.findById(id)
        val parsedKind = runCatching { WorkspaceKind.valueOf(kind) }
            .getOrDefault(WorkspaceKind.AI_INTERACTIVE)
        return WorkspaceModule(
            id = id,
            title = title,
            shortTag = shortTag,
            category = category,
            cardLabel = cardLabel,
            summary = summary,
            safetyNote = safetyNote,
            icon = catalogEntry?.icon ?: WorkspaceCatalog.all.first().icon,
            kind = parsedKind,
            quickPrompts = catalogEntry?.quickPrompts ?: emptyList()
        )
    }
}
