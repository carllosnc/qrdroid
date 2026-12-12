package com.example.qrdroid.ui.scanner

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.NetworkWifi
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.qrdroid.R
import com.example.qrdroid.data.model.ScanItem
import com.example.qrdroid.data.model.ScanType
import com.example.qrdroid.scanner.BoletoParser
import com.example.qrdroid.scanner.PixParser
import com.example.qrdroid.scanner.WifiParser
import com.example.qrdroid.ui.common.categoryColor
import com.example.qrdroid.ui.common.categoryContainerColor
import com.example.qrdroid.ui.common.categoryIcon
import com.example.qrdroid.ui.common.copyToClipboard
import com.example.qrdroid.ui.common.formatScanRelativeTimestamp
import com.example.qrdroid.ui.theme.QrdroidTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultBottomSheet(
    scanItem: ScanItem,
    onDismiss: () -> Unit,
    onToggleFavorite: (ScanItem) -> Unit,
    modifier: Modifier = Modifier,
    isFromHistory: Boolean = false
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier
    ) {
        ScanResultSheetContent(
            scanItem = scanItem,
            isFromHistory = isFromHistory,
            onDismiss = onDismiss,
            onToggleFavorite = onToggleFavorite
        )
    }
}

@Composable
internal fun ScanResultSheetContent(
    scanItem: ScanItem,
    isFromHistory: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: (ScanItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val extendedColors = QrdroidTheme.extendedColors
    val formattedDate = remember(scanItem.timestamp) {
        formatScanRelativeTimestamp(context, scanItem.timestamp)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 36.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Format Badge + Relative Date + Favorite toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = scanItem.formatName.uppercase(),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = { onToggleFavorite(scanItem) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (scanItem.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = stringResource(
                            if (scanItem.isFavorite) R.string.result_remove_favorite else R.string.result_add_favorite
                        ),
                        tint = if (scanItem.isFavorite) extendedColors.favorite else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Category Header with accessible icon & container
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(scanItem.valueType.categoryContainerColor()),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = scanItem.valueType.categoryIcon(),
                    contentDescription = null,
                    tint = scanItem.valueType.categoryColor(),
                    modifier = Modifier.size(28.dp)
                )
            }

            Column {
                Text(
                    text = scanItem.valueType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.result_identified),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Smart Scanned Content Card
        SmartContentCard(
            scanItem = scanItem,
            context = context
        )

        // Primary Contextual Action Button
        PrimaryActionButton(
            scanItem = scanItem,
            context = context
        )

        // Secondary Actions (avoid duplicating Copy when primary CTA is already Copy)
        val isPrimaryActionCopy = when (scanItem.valueType) {
            ScanType.PIX, ScanType.BOLETO, ScanType.TEXT -> true
            ScanType.URL, ScanType.PRODUCT, ScanType.WIFI,
            ScanType.PHONE, ScanType.EMAIL, ScanType.CONTACT -> false
        }

        if (isPrimaryActionCopy) {
            FilledTonalButton(
                onClick = { shareContent(context, scanItem.rawValue) },
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.result_share), style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { copyToClipboard(context, scanItem.rawValue) },
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.result_copy), style = MaterialTheme.typography.labelLarge)
                }

                FilledTonalButton(
                    onClick = { shareContent(context, scanItem.rawValue) },
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.result_share), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        OutlinedButton(
            onClick = onDismiss,
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = stringResource(
                    if (isFromHistory) R.string.result_close else R.string.result_close_rescan
                ),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun PrimaryActionButton(
    scanItem: ScanItem,
    context: Context
) {
    val (icon, labelRes, action) = when (scanItem.valueType) {
        ScanType.PIX -> Triple(
            Icons.Default.Payments,
            R.string.result_action_copy_pix,
            {
                copyToClipboard(
                    context,
                    scanItem.rawValue,
                    context.getString(R.string.toast_pix_copied)
                )
            }
        )
        ScanType.BOLETO -> Triple(
            Icons.Default.Receipt,
            R.string.result_action_copy_boleto,
            {
                copyToClipboard(
                    context,
                    scanItem.rawValue.filter { it.isDigit() },
                    context.getString(R.string.toast_boleto_copied)
                )
            }
        )
        ScanType.URL -> Triple(
            Icons.Default.OpenInBrowser,
            R.string.result_action_open_url,
            { openUrl(context, scanItem.rawValue) }
        )
        ScanType.PRODUCT -> Triple(
            Icons.Default.Search,
            R.string.result_action_search_product,
            {
                val searchUrl = "https://www.google.com/search?q=${Uri.encode(scanItem.rawValue)}"
                openUrl(context, searchUrl)
            }
        )
        ScanType.WIFI -> Triple(
            Icons.Default.Settings,
            R.string.result_action_open_wifi,
            { openWifiSettings(context) }
        )
        ScanType.PHONE -> Triple(
            Icons.Default.Phone,
            R.string.result_action_dial_phone,
            { dialPhoneNumber(context, scanItem.displayValue) }
        )
        ScanType.EMAIL -> Triple(
            Icons.Default.Email,
            R.string.result_action_send_email,
            { sendEmail(context, scanItem.displayValue) }
        )
        ScanType.CONTACT -> Triple(
            Icons.Default.PersonAdd,
            R.string.result_action_add_contact,
            { insertContact(context, scanItem.displayValue) }
        )
        ScanType.TEXT -> Triple(
            Icons.Default.ContentCopy,
            R.string.result_action_copy_content,
            { copyToClipboard(context, scanItem.rawValue) }
        )
    }

    Button(
        onClick = action,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun SmartContentCard(
    scanItem: ScanItem,
    context: Context,
    modifier: Modifier = Modifier
) {
    val extendedColors = QrdroidTheme.extendedColors

    when (scanItem.valueType) {
        ScanType.PIX -> {
            val pix = remember(scanItem.rawValue) { PixParser.parse(scanItem.rawValue) }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (pix.amount != null && pix.amount > 0) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = extendedColors.pixContainer
                        ) {
                            Text(
                                text = String.format(Locale.getDefault(), "R$ %.2f", pix.amount),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = extendedColors.pix,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (!pix.merchantName.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.result_pix_merchant, pix.merchantName),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (!pix.merchantCity.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.result_pix_city, pix.merchantCity),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!pix.pixKey.isNullOrBlank()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.result_pix_key_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SelectionContainer {
                                    Text(
                                        text = pix.pixKey,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    copyToClipboard(
                                        context,
                                        pix.pixKey,
                                        context.getString(R.string.toast_pix_key_copied)
                                    )
                                }
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = stringResource(R.string.result_pix_copy_key),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
        ScanType.BOLETO -> {
            val boleto = remember(scanItem.rawValue) { BoletoParser.parse(scanItem.rawValue) }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!boleto.bankName.isNullOrBlank()) {
                        Text(
                            text = boleto.bankName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (boleto.amount != null) {
                            Column {
                                Text(
                                    text = stringResource(R.string.result_boleto_amount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "R$ %.2f", boleto.amount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (!boleto.dueDate.isNullOrBlank()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = stringResource(R.string.result_boleto_due),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = boleto.dueDate,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    SelectionContainer {
                        Text(
                            text = boleto.formattedLine,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        ScanType.WIFI -> {
            val wifi = remember(scanItem.rawValue) { WifiParser.parse(scanItem.rawValue) }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.NetworkWifi,
                            contentDescription = null,
                            tint = extendedColors.wifi,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = wifi.ssid.ifBlank { stringResource(R.string.result_wifi_default_ssid) },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.result_wifi_security, wifi.type),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (wifi.password.isNotBlank()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.result_wifi_password_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SelectionContainer {
                                    Text(
                                        text = wifi.password,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            FilledTonalButton(
                                onClick = {
                                    copyToClipboard(
                                        context,
                                        wifi.password,
                                        context.getString(R.string.toast_wifi_password_copied)
                                    )
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.result_wifi_copy_password),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
        else -> {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    SelectionContainer {
                        Text(
                            text = scanItem.displayValue,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = if (scanItem.valueType == ScanType.PRODUCT) FontFamily.Monospace else FontFamily.Default
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

private fun shareContent(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_chooser_title)))
}

private fun openUrl(context: Context, url: String) {
    try {
        val targetUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
            "https://$url"
        } else {
            url
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(
            context,
            context.getString(R.string.toast_open_url_error, e.message ?: ""),
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun openWifiSettings(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.toast_open_wifi_fallback), Toast.LENGTH_SHORT).show()
    }
}

private fun dialPhoneNumber(context: Context, rawPhone: String) {
    val digits = rawPhone.removePrefix("tel:").trim()
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(digits)}"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.toast_action_unavailable), Toast.LENGTH_SHORT).show()
    }
}

private fun sendEmail(context: Context, rawEmail: String) {
    val address = rawEmail.removePrefix("mailto:").trim()
    try {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(address)}"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.toast_action_unavailable), Toast.LENGTH_SHORT).show()
    }
}

private fun insertContact(context: Context, displayName: String) {
    try {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            type = ContactsContract.Contacts.CONTENT_TYPE
            putExtra(ContactsContract.Intents.Insert.NAME, displayName)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.toast_action_unavailable), Toast.LENGTH_SHORT).show()
    }
}

@PreviewLightDark
@Composable
private fun ScanResultSheetPixPreview() {
    QrdroidTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ScanResultSheetContent(
                scanItem = ScanItem(
                    id = 1,
                    rawValue = "00020126360014BR.GOV.BCB.PIX0114+5511999999999520400005303986540549.905802BR5912CAFE CENTRAL6009SAO PAULO62070503***6304ABCD",
                    displayValue = "PIX R$ 49,90",
                    formatName = "QR Code",
                    formatCode = 256,
                    valueType = ScanType.PIX,
                    isFavorite = true
                ),
                isFromHistory = true,
                onDismiss = {},
                onToggleFavorite = {}
            )
        }
    }
}
