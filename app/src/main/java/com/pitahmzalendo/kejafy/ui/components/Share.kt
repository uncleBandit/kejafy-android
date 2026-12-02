package com.pitahmzalendo.kejafy.ui.components

import android.content.Context
import android.content.Intent

/** Opens the system share sheet. Locked listings share no details. */
fun shareListing(context: Context, title: String?, neighbourhood: String?) {
    val text = if (title == null) "Check out this home on KejaFy"
    else "$title${neighbourhood?.let { " in $it" }.orEmpty()} on KejaFy"
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }, null))
}
