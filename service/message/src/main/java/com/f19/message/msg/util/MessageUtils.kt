package com.f19.service.message.util

import android.content.Context
import android.net.Uri
import androidx.core.database.getStringOrNull

object MessageUtils {
    fun retrieveMmsText(ctx: Context, transactionId: String): String? {
        val contentResolver = ctx.contentResolver
        val mmsUri = Uri.parse("content://mms/")
        val partUri = Uri.parse("content://mms/part")

        val mmsCursor = contentResolver.query(
            mmsUri,
            arrayOf("_id"),
            "tr_id='$transactionId'",
            null,
            null
        )

        mmsCursor?.use {
            if (it.moveToFirst()) {
                val mmsId = it.getLong(0)
                val partCursor = contentResolver.query(
                    partUri,
                    arrayOf("ct", "text"),
                    "mid=$mmsId",
                    null,
                    null
                )

                partCursor?.use {
                    while (it.moveToNext()) {
                        val ct = it.getStringOrNull(0)
                        val text = it.getStringOrNull(1)
                        if (ct == "text/plain") return text
                    }
                }
            }
        }

        return null
    }
}
