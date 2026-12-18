package com.carlosnc.qrdroid.ui.common

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.text.format.DateUtils
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.carlosnc.qrdroid.R
import com.carlosnc.qrdroid.data.model.ScanType
import com.carlosnc.qrdroid.scanner.PixKeyType
import com.carlosnc.qrdroid.ui.theme.QrdroidTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Icon representing the kind of DICT key (CPF, CNPJ, phone, e-mail, random). */
fun PixKeyType.icon(): ImageVector = when (this) {
    PixKeyType.CPF -> Icons.Default.Badge
    PixKeyType.CNPJ -> Icons.Default.Business
    PixKeyType.PHONE -> Icons.Default.PhoneAndroid
    PixKeyType.EMAIL -> Icons.Default.AlternateEmail
    PixKeyType.RANDOM, PixKeyType.UNKNOWN -> Icons.Default.Key
}

/** Short localized key type name, or null when the type could not be inferred. */
@StringRes
fun PixKeyType.labelRes(): Int? = when (this) {
    PixKeyType.CPF -> R.string.result_pix_key_type_cpf
    PixKeyType.CNPJ -> R.string.result_pix_key_type_cnpj
    PixKeyType.PHONE -> R.string.result_pix_key_type_phone
    PixKeyType.EMAIL -> R.string.result_pix_key_type_email
    PixKeyType.RANDOM -> R.string.result_pix_key_type_random
    PixKeyType.UNKNOWN -> null
}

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

/** High-contrast foreground color to use on top of [categoryColor] solid badges. */
@Composable
fun ScanType.onCategoryColor(): Color =
    if (isSystemInDarkTheme()) categoryContainerColor() else Color.White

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
