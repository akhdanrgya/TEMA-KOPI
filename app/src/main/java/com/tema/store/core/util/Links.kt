package com.tema.store.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Kontak TEMA dari price list. */
object TemaContact {
    const val WHATSAPP_DISPLAY = "08777-9339-021"
    const val INSTAGRAM = "tema.Office_"

    fun whatsappUrl(message: String) = "https://wa.me/6287779339021?text=" + Uri.encode(message)
    const val INSTAGRAM_URL = "https://instagram.com/tema.Office_"
}

fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Tidak ada aplikasi untuk membuka tautan", Toast.LENGTH_SHORT).show()
    }
}
