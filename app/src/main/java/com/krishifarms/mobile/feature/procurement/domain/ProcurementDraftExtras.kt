package com.krishifarms.mobile.feature.procurement.domain

/**
 * Draft extras stored in notes until API columns exist — mirrors web
 * `frontend/src/features/procurements/draft-extras.ts`.
 */
data class ProcurementDraftExtras(
    val buyerId: String? = null,
    val buyerName: String? = null,
    val paymentTerms: String? = null,
    val paymentTermsCustom: String? = null,
    val moisturePct: String? = null,
    val ratePerQuintal: String? = null,
)

object ProcurementDraftExtrasCodec {
    const val MARKER_START = "[kf:proc]"
    const val MARKER_END = "[/kf:proc]"

    val PAYMENT_TERM_OPTIONS = listOf(
        "one_week" to "One Week",
        "10_days" to "10 Days",
        "2_weeks" to "2 Weeks",
        "20_days" to "20 Days",
        "custom" to "Custom",
    )

    fun mergeIntoNotes(freeNotes: String, extras: ProcurementDraftExtras): String? {
        val parts = mutableListOf<String>()
        extras.buyerId?.takeIf { it.isNotBlank() }?.let { parts += "\"buyer_id\":\"${escape(it)}\"" }
        extras.buyerName?.takeIf { it.isNotBlank() }?.let { parts += "\"buyer_name\":\"${escape(it)}\"" }
        extras.paymentTerms?.takeIf { it.isNotBlank() }?.let { parts += "\"payment_terms\":\"${escape(it)}\"" }
        extras.paymentTermsCustom?.takeIf { it.isNotBlank() }?.let {
            parts += "\"payment_terms_custom\":\"${escape(it)}\""
        }
        extras.moisturePct?.trim()?.takeIf { it.isNotEmpty() }?.let {
            parts += "\"moisture_pct\":\"${escape(it)}\""
        }
        extras.ratePerQuintal?.trim()?.takeIf { it.isNotEmpty() }?.let {
            parts += "\"rate_per_quintal\":\"${escape(it)}\""
        }

        val free = freeNotes.trim()
        if (parts.isEmpty()) return free.ifBlank { null }
        val block = "$MARKER_START{${parts.joinToString(",")}}$MARKER_END"
        return if (free.isBlank()) block else "$block\n$free"
    }

    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")
}
