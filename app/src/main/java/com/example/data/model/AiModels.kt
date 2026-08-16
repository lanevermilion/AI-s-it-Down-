package com.example.data.model

data class AiServiceInfo(
    val id: String,
    val displayName: String,
    val provider: String,
    val defaultEndpoint: String,
    val statusPageUrl: String,
    val statusApiUrl: String? = null,
    val colorHex: Long,
    val accentColorHex: Long,
    val iconName: String = "gemini",
    val isCustom: Boolean = false,
    val isEnabled: Boolean = true
)

enum class AiServiceType(
    val id: String,
    val displayName: String,
    val provider: String,
    val defaultEndpoint: String,
    val statusPageUrl: String,
    val statusApiUrl: String? = null,
    val colorHex: Long,
    val accentColorHex: Long,
    val iconName: String
) {
    GEMINI(
        id = "gemini",
        displayName = "Google Gemini",
        provider = "Google AI / DeepMind",
        defaultEndpoint = "https://generativelanguage.googleapis.com",
        statusPageUrl = "https://status.cloud.google.com",
        statusApiUrl = "https://status.cloud.google.com/incidents.json",
        colorHex = 0xFF38BDF8,
        accentColorHex = 0xFF818CF8,
        iconName = "gemini"
    ),
    CLAUDE(
        id = "claude",
        displayName = "Anthropic Claude",
        provider = "Anthropic",
        defaultEndpoint = "https://api.anthropic.com",
        statusPageUrl = "https://status.anthropic.com",
        statusApiUrl = "https://status.anthropic.com/api/v2/summary.json",
        colorHex = 0xFFD97706,
        accentColorHex = 0xFFFBBF24,
        iconName = "claude"
    ),
    CHATGPT(
        id = "chatgpt",
        displayName = "OpenAI ChatGPT",
        provider = "OpenAI",
        defaultEndpoint = "https://api.openai.com",
        statusPageUrl = "https://status.openai.com",
        statusApiUrl = "https://status.openai.com/api/v2/summary.json",
        colorHex = 0xFF10B981,
        accentColorHex = 0xFF34D399,
        iconName = "chatgpt"
    ),
    DEEPSEEK(
        id = "deepseek",
        displayName = "DeepSeek AI",
        provider = "DeepSeek",
        defaultEndpoint = "https://api.deepseek.com",
        statusPageUrl = "https://status.deepseek.com",
        statusApiUrl = null,
        colorHex = 0xFF0284C7,
        accentColorHex = 0xFF38BDF8,
        iconName = "deepseek"
    ),
    GROK(
        id = "grok",
        displayName = "xAI Grok",
        provider = "xAI",
        defaultEndpoint = "https://api.x.ai",
        statusPageUrl = "https://status.x.ai",
        statusApiUrl = null,
        colorHex = 0xFFE2E8F0,
        accentColorHex = 0xFF94A3B8,
        iconName = "grok"
    ),
    MISTRAL(
        id = "mistral",
        displayName = "Mistral AI",
        provider = "Mistral",
        defaultEndpoint = "https://api.mistral.ai",
        statusPageUrl = "https://status.mistral.ai",
        statusApiUrl = null,
        colorHex = 0xFFFF7000,
        accentColorHex = 0xFFFFA24C,
        iconName = "mistral"
    ),
    PERPLEXITY(
        id = "perplexity",
        displayName = "Perplexity AI",
        provider = "Perplexity",
        defaultEndpoint = "https://api.perplexity.ai",
        statusPageUrl = "https://status.perplexity.ai",
        statusApiUrl = null,
        colorHex = 0xFF22B8CF,
        accentColorHex = 0xFF66D9E8,
        iconName = "perplexity"
    );

    fun toServiceInfo(): AiServiceInfo = AiServiceInfo(
        id = id,
        displayName = displayName,
        provider = provider,
        defaultEndpoint = defaultEndpoint,
        statusPageUrl = statusPageUrl,
        statusApiUrl = statusApiUrl,
        colorHex = colorHex,
        accentColorHex = accentColorHex,
        iconName = iconName,
        isCustom = false,
        isEnabled = true
    )

    companion object {
        fun fromId(id: String): AiServiceType? = values().firstOrNull { it.id.equals(id, ignoreCase = true) }
    }
}

enum class ServerStatus(val label: String, val levelColor: Long) {
    OPERATIONAL("Operational", 0xFF10B981),
    DEGRADED("Degraded Performance", 0xFFF59E0B),
    HIGH_LOAD("High Capacity Strain", 0xFFF97316),
    OUTAGE("Major Outage", 0xFFEF4444),
    MAINTENANCE("Maintenance", 0xFF6366F1)
}

data class SubServiceMetric(
    val name: String,
    val status: ServerStatus,
    val latencyMs: Long,
    val errorRatePercent: Double
)

data class CapacityHistoryPoint(
    val timestamp: Long,
    val capacityPercent: Int,
    val latencyMs: Long
)

data class AiDiagnosticSummary(
    val summary: String,
    val likelyCause: String,
    val confidenceScore: Float,
    val evidencePoints: List<String>,
    val reasoning: String,
    val sources: List<String>,
    val recommendedAction: String,
    val analyzedAt: Long = System.currentTimeMillis()
)

data class IncidentReport(
    val id: String,
    val title: String,
    val statusText: String,
    val impactLevel: String,
    val startedAt: Long,
    val updatedAt: Long,
    val affectedComponents: List<String>,
    val officialRootCause: String? = null,
    val aiDiagnostic: AiDiagnosticSummary? = null
)

data class ServiceCapacityReport(
    val serviceInfo: AiServiceInfo,
    val capacityPercentage: Int, // 0-100%
    val status: ServerStatus,
    val latencyMs: Long,
    val uptimePercent: Double,
    val lastUpdated: Long,
    val subServices: List<SubServiceMetric> = emptyList(),
    val activeIncident: IncidentReport? = null,
    val history: List<CapacityHistoryPoint> = emptyList(),
    val officialStatusIndicator: String? = null,
    val httpStatusCode: Int = 200
) {
    // Backwards-compatibility helper for any legacy code
    val service: AiServiceType
        get() = AiServiceType.fromId(serviceInfo.id) ?: AiServiceType.GEMINI
}

data class WidgetConfig(
    val selectedServiceIds: List<String> = listOf("gemini", "claude", "chatgpt"),
    val showLatency: Boolean = true,
    val showStatusLabel: Boolean = true,
    val showCapacityGauge: Boolean = true,
    val showIncidentBanner: Boolean = true,
    val layoutStyle: WidgetLayoutStyle = WidgetLayoutStyle.DYNAMIC_GRID
)

enum class WidgetLayoutStyle(val title: String, val description: String) {
    DYNAMIC_GRID("Auto Dynamic (1, 2, 3 or 4)", "Adapts column layout automatically based on chosen models"),
    SINGLE_FOCUS("Single Focus (1 Model)", "Shows one model in large full-detail gauge"),
    DUO_COMPARE("Duo Compare (2 Models)", "Side-by-side comparison of 2 selected AI models"),
    TRIPLE_ROW("Triple Matrix (3 Models)", "Classic 3-column view of Gemini, Claude & ChatGPT"),
    QUAD_MATRIX("Quad Matrix (4 Models)", "4-column multi-system matrix")
}
