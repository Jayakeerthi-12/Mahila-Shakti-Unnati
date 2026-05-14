package com.mahilashakti.unnati.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast

object ShareUtil {
    /**
     * Share a financial summary.
     * FIX: The original code crashed with ActivityNotFoundException when WhatsApp
     *      is not installed. Now it falls back to the system share sheet.
     */
    fun shareFinancialSummary(context: Context, summaryText: String) {
        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, summaryText)
            type = "text/plain"
            setPackage("com.whatsapp")
        }

        try {
            context.startActivity(whatsappIntent)
        } catch (e: ActivityNotFoundException) {
            // WhatsApp not installed — fall back to generic share sheet
            val fallbackIntent = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    putExtra(Intent.EXTRA_TEXT, summaryText)
                    type = "text/plain"
                },
                "Share Summary via"
            )
            try {
                context.startActivity(fallbackIntent)
            } catch (ex: ActivityNotFoundException) {
                Toast.makeText(context, "No app available to share.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
