package com.tarekakish.academy.util

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** تنسيق التاريخ بالعربية (سوريا). */
fun formatDate(time: Long): String {
    if (time <= 0L) return ""
    val locale = Locale.Builder().setLanguage("ar").setRegion("SY").build()
    return try {
        SimpleDateFormat("d MMMM yyyy", locale).format(Date(time))
    } catch (e: Exception) {
        ""
    }
}

/** توحيد النص العربي للبحث: إزالة التشكيل والتطويل وتوحيد الألف والياء والتاء المربوطة. */
fun normalizeArabic(text: String): String = buildString {
    for (ch in text.lowercase()) {
        when (ch) {
            in '\u064B'..'\u065F', '\u0670', '\u0640' -> Unit
            'أ', 'إ', 'آ' -> append('ا')
            'ى' -> append('ي')
            'ة' -> append('ه')
            '-', '·' -> append(' ')
            else -> append(ch)
        }
    }
}

fun isOnline(context: Context): Boolean {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return false
    val network = manager.activeNetwork ?: return false
    val caps = manager.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

fun openExternal(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: Exception) {
        Toast.makeText(context, "تعذّر فتح الرابط", Toast.LENGTH_SHORT).show()
    }
}

fun dial(context: Context, number: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    } catch (e: Exception) {
        Toast.makeText(context, "تعذّر فتح تطبيق الاتصال", Toast.LENGTH_SHORT).show()
    }
}

fun shareText(context: Context, text: String) {
    try {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, "مشاركة عبر"))
    } catch (e: Exception) {
        Toast.makeText(context, "تعذّرت المشاركة", Toast.LENGTH_SHORT).show()
    }
}
