package com.example.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.ui.graphics.vector.ImageVector

data class ShahgeeVoiceProfile(
    val id: String,
    val name: String,
    val tagline: String,
    val trait: String,
    val speechRate: Float,
    val pitch: Float,
    val sampleLine: String,
    val icon: ImageVector
)

data class SystemVoiceOption(
    val name: String,
    val localeTag: String,
    val label: String,
    val isNetworkRequired: Boolean
)

object VoiceProfileCatalog {
    const val DEFAULT_ID = "shahgee_core"

    val all: List<ShahgeeVoiceProfile> = listOf(
        ShahgeeVoiceProfile(
            id = "shahgee_core",
            name = "Shahgee Core",
            tagline = "Balanced studio mentor with warm, natural cadence.",
            trait = "Balanced",
            speechRate = 1.00f,
            pitch = 1.00f,
            sampleLine = "Hello! I am Shahgee Core, ready to collaborate across your ALiRaZa Studio workspaces.",
            icon = Icons.Rounded.RecordVoiceOver
        ),
        ShahgeeVoiceProfile(
            id = "ali_tribute",
            name = "Ali Hologram Warm",
            tagline = "Calm, grounded, and resonant commemorative delivery.",
            trait = "Calm & Deep",
            speechRate = 0.92f,
            pitch = 0.86f,
            sampleLine = "Built with care and steady focus. Let us review your knowledge notes together.",
            icon = Icons.Rounded.AutoAwesome
        ),
        ShahgeeVoiceProfile(
            id = "commander_pro",
            name = "Studio Commander",
            tagline = "Crisp, authoritative tone for architecture and code reviews.",
            trait = "Authoritative",
            speechRate = 1.08f,
            pitch = 0.94f,
            sampleLine = "All model lanes online. Gemma 3, Dolphin, and Qwen 2.5 are synchronized.",
            icon = Icons.Rounded.GraphicEq
        ),
        ShahgeeVoiceProfile(
            id = "rapid_brief",
            name = "Rapid Brief",
            tagline = "High-tempo executive briefings and fast task summaries.",
            trait = "Fast Analyst",
            speechRate = 1.30f,
            pitch = 1.05f,
            sampleLine = "Three key updates ready: build checks green, memory vault synced, voice tuning active.",
            icon = Icons.Rounded.Bolt
        ),
        ShahgeeVoiceProfile(
            id = "gentle_story",
            name = "Gentle Narrator",
            tagline = "Unhurried, bright, and clear reading for long-form answers.",
            trait = "Clear & Slow",
            speechRate = 0.84f,
            pitch = 1.12f,
            sampleLine = "Take your time exploring each insight slowly, with crystal-clear pronunciation.",
            icon = Icons.Rounded.MenuBook
        )
    )

    fun findById(id: String): ShahgeeVoiceProfile =
        all.firstOrNull { it.id == id } ?: all.first()
}

data class VoiceResponsivenessPreset(
    val id: String,
    val label: String,
    val description: String,
    val responseDelayMs: Int,
    val silenceTimeoutMs: Long
)

object VoiceResponsivenessCatalog {
    const val DEFAULT_ID = "balanced"

    val all: List<VoiceResponsivenessPreset> = listOf(
        VoiceResponsivenessPreset(
            id = "instant",
            label = "Instant",
            description = "Zero speech lag with rapid end-of-speech detection.",
            responseDelayMs = 0,
            silenceTimeoutMs = 1200L
        ),
        VoiceResponsivenessPreset(
            id = "balanced",
            label = "Balanced",
            description = "Natural conversational pacing and pause detection.",
            responseDelayMs = 180,
            silenceTimeoutMs = 2000L
        ),
        VoiceResponsivenessPreset(
            id = "thoughtful",
            label = "Thoughtful",
            description = "Relaxed pause window for longer spoken questions.",
            responseDelayMs = 420,
            silenceTimeoutMs = 3200L
        )
    )

    fun findById(id: String): VoiceResponsivenessPreset =
        all.firstOrNull { it.id == id } ?: all[1]
}
