package com.krishifarms.mobile.core.locale

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.krishifarms.mobile.R

/**
 * Localizes API status codes shown in lists/details (procurement, field services, etc.).
 */
object DomainStatusLabels {
    fun stringRes(status: String): Int =
        when (status.trim().lowercase().replace(' ', '_')) {
            "draft" -> R.string.status_draft
            "pending_weighment" -> R.string.status_pending_weighment
            "weighed" -> R.string.status_weighed
            "priced" -> R.string.status_priced
            "confirmed" -> R.string.status_confirmed
            "cancelled", "canceled" -> R.string.status_cancelled
            "reversed" -> R.string.status_reversed
            "paid_partial", "partially_paid" -> R.string.status_paid_partial
            "paid_full", "paid" -> R.string.status_paid_full
            "open" -> R.string.status_open
            "in_progress" -> R.string.status_in_progress
            "completed", "closed" -> R.string.status_completed
            "approved" -> R.string.status_approved
            "rejected" -> R.string.status_rejected
            "pending" -> R.string.status_pending
            else -> R.string.status_unknown
        }

    fun label(context: Context, status: String): String {
        val res = stringRes(status)
        return if (res == R.string.status_unknown) {
            status.replace('_', ' ')
        } else {
            context.getString(res)
        }
    }
}

@Composable
fun domainStatusLabel(status: String): String {
    val res = DomainStatusLabels.stringRes(status)
    return if (res == R.string.status_unknown) {
        status.replace('_', ' ')
    } else {
        stringResource(res)
    }
}
