package com.example.qrdroid.ui.common

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.text.format.DateUtils
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.qrdroid.R
import com.example.qrdroid.data.model.ScanType
import com.example.qrdroid.ui.theme.QrdroidTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun ScanType.categoryIcon(): ImageVector = when (this) {
    ScanType.URL -> Icons.Default.Language
    ScanType.PIX -> Icons.Default.Payments
    ScanType.BOLETO -> Icons.Default.Receipt
    ScanType.WIFI -> Icons.Default.Wifi
    ScanType.PRODUCT -> Icons.Default.ShoppingBag
    ScanType.CONTACT -> Icons.Default.Person
    ScanType.PHONE -> Icons.Default.Phone
    ScanType.EMAIL -> Icons.Default.Email
    ScanType.TEXT -> Icons.Default.QrCode
}

@Composable
fun ScanType.categoryColor(): Color {
    val extended = QrdroidTheme.extendedColors
    return when (this) {
        ScanType.URL -> extended.url
        ScanType.PIX -> extended.pix
        ScanType.BOLETO -> extended.boleto
        ScanType.WIFI -> extended.wifi
        ScanType.PRODUCT -> extended.product
        ScanType.CONTACT -> extended.contact
        ScanType.PHONE -> extended.phone
        ScanType.EMAIL -> extended.email
        ScanType.TEXT -> extended.text
    }
}

@Composable
fun ScanType.categoryContainerColor(): Color {
    val extended = QrdroidTheme.extendedColors
    return when (this) {
        ScanType.URL -> extended.urlContainer
        ScanType.PIX -> extended.pixContainer
        ScanType.BOLETO -> extended.boletoContainer
        ScanType.WIFI -> extended.wifiContainer
        ScanType.PRODUCT -> extended.productContainer
        ScanType.CONTACT -> extended.contactContainer
        ScanType.PHONE -> extended.phoneContainer
        ScanType.EMAIL -> extended.emailContainer
        ScanType.TEXT -> extended.textContainer
    }
}

fun formatScanRelativeTimestamp(context: Context, timestamp: Long): String {
    val locale = Locale.getDefault()
    val timeStr = SimpleDateFormat("HH:mm", locale).format(Date(timestamp))
    return when {
        DateUtils.isToday(timestamp) -> context.getString(R.string.result_today_time, timeStr)
        DateUtils.isToday(timestamp + DateUtils.DAY_IN_MILLIS) -> context.getString(R.string.result_yesterday_time, timeStr)
        else -> SimpleDateFormat("dd/MM/yyyy, HH:mm", locale).format(Date(timestamp))
    }
}

fun formatHistoryTimestamp(timestamp: Long): String {
    val locale = Locale.getDefault()
    return SimpleDateFormat("dd/MM HH:mm", locale).format(Date(timestamp))
}

fun copyToClipboard(context: Context, text: String, toastMessage: String? = null) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(context.getString(R.string.app_name), text)
    clipboard.setPrimaryClip(clip)
    // Android 13 (API 33) and higher displays a native visual confirmation overlay for clipboard writes.
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
        val message = toastMessage ?: context.getString(R.string.toast_copied)
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
