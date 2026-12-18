package com.carlosnc.qrdroid.ui.scanner

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LooksOne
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
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlosnc.qrdroid.R
import com.carlosnc.qrdroid.data.model.ScanItem
import com.carlosnc.qrdroid.data.model.ScanType
import com.carlosnc.qrdroid.scanner.BoletoParser
import com.carlosnc.qrdroid.scanner.EmvField
import com.carlosnc.qrdroid.scanner.ParsedUrl
import com.carlosnc.qrdroid.scanner.PixData
import com.carlosnc.qrdroid.scanner.PixKeyType
import com.carlosnc.qrdroid.scanner.PixParser
import com.carlosnc.qrdroid.scanner.UrlParser
import com.carlosnc.qrdroid.scanner.UrlSecurity
import com.carlosnc.qrdroid.scanner.WifiParser
import com.carlosnc.qrdroid.ui.common.categoryColor
import com.carlosnc.qrdroid.ui.common.categoryIcon
import com.carlosnc.qrdroid.ui.common.onCategoryColor
import com.carlosnc.qrdroid.ui.common.copyToClipboard
import com.carlosnc.qrdroid.ui.common.formatScanRelativeTimestamp
import com.carlosnc.qrdroid.ui.common.icon
import com.carlosnc.qrdroid.ui.common.labelRes
import com.carlosnc.qrdroid.ui.theme.QrdroidTheme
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
    val parsedPix = remember(scanItem.rawValue, scanItem.valueType) {
        if (scanItem.valueType == ScanType.PIX) PixParser.parse(scanItem.rawValue) else null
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
            Surface(
                shape = CircleShape,
                color = scanItem.valueType.categoryColor(),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = scanItem.valueType.categoryIcon(),
                        contentDescription = null,
                        tint = scanItem.valueType.onCategoryColor(),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column {
                Text(
                    text = scanItem.valueType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (parsedPix != null) {
                    val typeLabel = stringResource(
                        if (parsedPix.isDynamic) R.string.result_pix_dynamic else R.string.result_pix_static
                    )
                    val hasCrc = parsedPix.crc != null
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (hasCrc) {
                            Icon(
                                imageVector = if (parsedPix.isCrcValid) Icons.Default.Verified else Icons.Default.GppMaybe,
                                contentDescription = null,
                                tint = if (parsedPix.isCrcValid) extendedColors.pix else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        val statusText = if (hasCrc) {
                            val crcLabel = stringResource(
                                if (parsedPix.isCrcValid) R.string.result_pix_crc_valid else R.string.result_pix_crc_invalid
                            )
                            "$typeLabel · $crcLabel"
                        } else {
                            typeLabel
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasCrc && !parsedPix.isCrcValid) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (hasCrc) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.result_identified),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Smart Scanned Content Card
        SmartContentCard(
            scanItem = scanItem,
            context = context,
            parsedPix = parsedPix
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
    modifier: Modifier = Modifier,
    parsedPix: PixData? = null
) {
    val extendedColors = QrdroidTheme.extendedColors

    when (scanItem.valueType) {
        ScanType.URL -> {
            val parsedUrl = remember(scanItem.rawValue) { UrlParser.parse(scanItem.rawValue) }
            UrlSmartCard(
                parsedUrl = parsedUrl,
                modifier = modifier
            )
        }
        ScanType.PIX -> {
            val pix = parsedPix ?: remember(scanItem.rawValue) { PixParser.parse(scanItem.rawValue) }
            PixSmartCard(
                pix = pix,
                rawPayload = scanItem.rawValue,
                context = context,
                modifier = modifier
            )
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
        val intent = Intent(Intent.ACTION_VIEW, targetUrl.toUri())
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
        val intent = Intent(Intent.ACTION_DIAL, "tel:${Uri.encode(digits)}".toUri())
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.toast_action_unavailable), Toast.LENGTH_SHORT).show()
    }
}

private fun sendEmail(context: Context, rawEmail: String) {
    val address = rawEmail.removePrefix("mailto:").trim()
    try {
        val intent = Intent(Intent.ACTION_SENDTO, "mailto:${Uri.encode(address)}".toUri())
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UrlSmartCard(
    parsedUrl: ParsedUrl,
    modifier: Modifier = Modifier
) {
    val extendedColors = QrdroidTheme.extendedColors
    var showFullUrl by rememberSaveable(parsedUrl.rawUrl) { mutableStateOf(false) }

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
            // Security & Trust Badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (parsedUrl.security) {
                    UrlSecurity.SECURE_HTTPS -> UrlStatusPill(
                        icon = Icons.Default.Lock,
                        label = stringResource(R.string.result_url_https_secure),
                        containerColor = extendedColors.pixContainer,
                        contentColor = extendedColors.pix
                    )
                    UrlSecurity.INSECURE_HTTP -> UrlStatusPill(
                        icon = Icons.Default.LockOpen,
                        label = stringResource(R.string.result_url_http_insecure),
                        containerColor = extendedColors.warningContainer,
                        contentColor = extendedColors.onWarningContainer
                    )
                    UrlSecurity.OTHER -> UrlStatusPill(
                        icon = Icons.Default.LockOpen,
                        label = parsedUrl.scheme.uppercase(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (parsedUrl.isShortened) {
                    UrlStatusPill(
                        icon = Icons.Default.WarningAmber,
                        label = stringResource(R.string.result_url_shortened),
                        containerColor = extendedColors.warningContainer,
                        contentColor = extendedColors.onWarningContainer
                    )
                }

                if (parsedUrl.isIpAddress) {
                    UrlStatusPill(
                        icon = Icons.Default.Dns,
                        label = stringResource(R.string.result_url_ip_address),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Domain Hero + Readable Path Breadcrumb
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SelectionContainer {
                    Text(
                        text = parsedUrl.displayHost,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 19.sp,
                            lineHeight = 25.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (parsedUrl.pathSegments.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SubdirectoryArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Text(
                            text = parsedUrl.readablePath,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.result_url_root_path),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Metadata chips for query parameters & anchor fragment
            if (parsedUrl.queryParams.isNotEmpty() || parsedUrl.fragment != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (parsedUrl.queryParams.isNotEmpty()) {
                        val paramText = androidx.compose.ui.res.pluralStringResource(
                            R.plurals.result_url_params,
                            parsedUrl.queryParams.size,
                            parsedUrl.queryParams.size
                        )
                        UrlStatusPill(
                            icon = Icons.Default.Tune,
                            label = paramText,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    parsedUrl.fragment?.let { frag ->
                        UrlStatusPill(
                            icon = Icons.Default.Tag,
                            label = frag,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // Expandable Full Syntax-Highlighted URL Drawer
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(role = Role.Button) { showFullUrl = !showFullUrl }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (showFullUrl) R.string.result_url_hide_full else R.string.result_url_show_full
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = if (showFullUrl) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = showFullUrl) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
                    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

                    val highlightedUrl = remember(parsedUrl.rawUrl, primaryColor, onSurfaceColor, mutedColor) {
                        buildSyntaxHighlightedUrl(
                            parsedUrl = parsedUrl,
                            hostColor = primaryColor,
                            pathColor = onSurfaceColor,
                            mutedColor = mutedColor
                        )
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = highlightedUrl,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 19.sp
                                ),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PixSmartCard(
    pix: PixData,
    rawPayload: String,
    context: Context,
    modifier: Modifier = Modifier
) {
    val extendedColors = QrdroidTheme.extendedColors
    val colorScheme = MaterialTheme.colorScheme
    var showFullCode by rememberSaveable(rawPayload) { mutableStateOf(false) }

    val recipientName = remember(pix.merchantName) { pix.merchantName?.let(PixParser::prettifyName) }
    val recipientCity = remember(pix.merchantCity) { pix.merchantCity?.let(PixParser::prettifyName) }
    val parsedLocation = remember(pix.locationUrl) { pix.locationUrl?.let(UrlParser::parse) }
    val hasCrc = pix.crc != null

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (hasCrc && !pix.isCrcValid) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.result_pix_crc_warning),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onErrorContainer
                        )
                    }
                }
            }

            if (pix.hasAmount) {
                // Fixed-amount PIX: Amount is the primary hero, followed by Recipient
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.result_pix_amount_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                        if (pix.isOneTime) {
                            UrlStatusPill(
                                icon = Icons.Default.LooksOne,
                                label = stringResource(R.string.result_pix_one_time),
                                containerColor = colorScheme.tertiaryContainer,
                                contentColor = colorScheme.onTertiaryContainer
                            )
                        }
                    }
                    Text(
                        text = PixParser.formatAmount(pix.amount ?: 0.0),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = extendedColors.pix
                    )
                }

                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.35f))

                PixRecipientRow(
                    recipientName = recipientName,
                    recipientCity = recipientCity,
                    isHero = false
                )
            } else {
                // Open-amount PIX: Recipient is the primary hero, with a compact open-amount pill
                PixRecipientRow(
                    recipientName = recipientName,
                    recipientCity = recipientCity,
                    isHero = true
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UrlStatusPill(
                        icon = Icons.Default.Payments,
                        label = stringResource(R.string.result_pix_open_amount_pill),
                        containerColor = colorScheme.secondaryContainer,
                        contentColor = colorScheme.onSecondaryContainer
                    )
                    if (pix.isOneTime) {
                        UrlStatusPill(
                            icon = Icons.Default.LooksOne,
                            label = stringResource(R.string.result_pix_one_time),
                            containerColor = colorScheme.tertiaryContainer,
                            contentColor = colorScheme.onTertiaryContainer
                        )
                    }
                }

                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.35f))
            }

            // Static: PIX key  |  Dynamic: charge location link
            val pixKey = pix.pixKey
            if (!pixKey.isNullOrBlank()) {
                val keyType = pix.keyType ?: PixKeyType.UNKNOWN
                val keyLabel = keyType.labelRes()?.let { typeRes ->
                    stringResource(R.string.result_pix_key_with_type, stringResource(typeRes))
                } ?: stringResource(R.string.result_pix_key_label)
                PixCopyableField(
                    icon = keyType.icon(),
                    label = keyLabel,
                    value = AnnotatedString(pix.formattedKey ?: pixKey),
                    copyContentDescription = stringResource(R.string.result_pix_copy_key),
                    onCopy = {
                        copyToClipboard(context, pixKey, context.getString(R.string.toast_pix_key_copied))
                    }
                )
            }

            val locationUrl = pix.locationUrl
            if (parsedLocation != null && !locationUrl.isNullOrBlank()) {
                val hostColor = colorScheme.onSurface
                val pathColor = colorScheme.onSurfaceVariant
                val locationText = remember(parsedLocation, hostColor, pathColor) {
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = hostColor, fontWeight = FontWeight.Bold)) {
                            append(parsedLocation.displayHost.ifBlank { locationUrl })
                        }
                        if (parsedLocation.pathSegments.isNotEmpty()) {
                            withStyle(SpanStyle(color = pathColor, fontWeight = FontWeight.Normal)) {
                                append("/")
                                append(parsedLocation.pathSegments.joinToString("/"))
                            }
                        }
                    }
                }
                PixCopyableField(
                    icon = Icons.Default.Link,
                    label = stringResource(R.string.result_pix_location_label),
                    value = locationText,
                    copyContentDescription = stringResource(R.string.result_pix_copy_location),
                    onCopy = {
                        copyToClipboard(context, locationUrl, context.getString(R.string.toast_pix_location_copied))
                    }
                )
            }

            // Optional transaction details
            val description = pix.description
            if (pix.hasTxId || !description.isNullOrBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pix.hasTxId) {
                        PixDetailRow(
                            label = stringResource(R.string.result_pix_txid_label),
                            value = pix.txId.orEmpty(),
                            monospace = true
                        )
                    }
                    if (!description.isNullOrBlank()) {
                        PixDetailRow(
                            label = stringResource(R.string.result_pix_message_label),
                            value = description
                        )
                    }
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.35f))

            // Expandable syntax-highlighted Copia e Cola payload
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(role = Role.Button) { showFullCode = !showFullCode }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (showFullCode) R.string.result_pix_hide_code else R.string.result_pix_show_code
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = if (showFullCode) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = showFullCode) {
                    val tagColor = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    val valueColor = colorScheme.onSurface
                    val accountColor = colorScheme.primary
                    val amountColor = extendedColors.pix
                    val highlighted = remember(rawPayload, tagColor, valueColor, accountColor, amountColor) {
                        buildHighlightedPixPayload(
                            payload = rawPayload.trim(),
                            fields = pix.fields,
                            tagColor = tagColor,
                            valueColor = valueColor,
                            accountColor = accountColor,
                            amountColor = amountColor
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = highlighted,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 19.sp
                                ),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PixRecipientRow(
    recipientName: String?,
    recipientCity: String?,
    isHero: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val avatarSize = if (isHero) 48.dp else 42.dp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = colorScheme.surfaceContainerHighest,
            border = BorderStroke(1.dp, colorScheme.outlineVariant),
            modifier = Modifier.size(avatarSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                val initials = remember(recipientName) { recipientName?.let(::pixInitials).orEmpty() }
                if (initials.isNotEmpty()) {
                    Text(
                        text = initials,
                        style = if (isHero) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(if (isHero) 24.dp else 20.dp)
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.result_pix_recipient_label),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = recipientName ?: stringResource(R.string.result_pix_recipient_unknown),
                style = if (isHero) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                fontWeight = if (isHero) FontWeight.Bold else FontWeight.SemiBold,
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!recipientCity.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = recipientCity,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PixCopyableField(
    icon: ImageVector,
    label: String,
    value: AnnotatedString,
    copyContentDescription: String,
    onCopy: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SelectionContainer {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = copyContentDescription,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PixDetailRow(
    label: String,
    value: String,
    monospace: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        SelectionContainer(modifier = Modifier.weight(1f)) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default
                ),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private val PIX_NAME_CONNECTORS = setOf("de", "da", "do", "das", "dos", "e")

private fun pixInitials(name: String): String =
    name.split(' ')
        .filter { it.isNotBlank() && it.lowercase() !in PIX_NAME_CONNECTORS && it.first().isLetter() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

/** Colors each EMV TLV field: tag+length dimmed, values readable, key data accented. */
private fun buildHighlightedPixPayload(
    payload: String,
    fields: List<EmvField>,
    tagColor: Color,
    valueColor: Color,
    accountColor: Color,
    amountColor: Color
) = buildAnnotatedString {
    var cursor = 0
    fields.forEach { field ->
        if (field.start > cursor) {
            withStyle(SpanStyle(color = tagColor)) { append(payload.substring(cursor, field.start)) }
        }
        withStyle(SpanStyle(color = tagColor)) { append(payload.substring(field.start, field.valueStart)) }
        val valueStyle = when {
            field.tag == "54" -> SpanStyle(color = amountColor, fontWeight = FontWeight.Bold)
            field.tag == "59" || field.tag == "60" -> SpanStyle(color = valueColor, fontWeight = FontWeight.SemiBold)
            field.tag.toIntOrNull() in 26..51 -> SpanStyle(color = accountColor)
            field.tag == "63" -> SpanStyle(color = tagColor, fontWeight = FontWeight.SemiBold)
            else -> SpanStyle(color = valueColor)
        }
        withStyle(valueStyle) { append(field.value) }
        cursor = field.end
    }
    if (cursor < payload.length) {
        withStyle(SpanStyle(color = tagColor)) { append(payload.substring(cursor)) }
    }
}

@Composable
private fun UrlStatusPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = CircleShape,
        color = containerColor
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun buildSyntaxHighlightedUrl(
    parsedUrl: ParsedUrl,
    hostColor: Color,
    pathColor: Color,
    mutedColor: Color
) = buildAnnotatedString {
    val raw = parsedUrl.rawUrl
    val hostIndex = if (parsedUrl.host.isNotBlank()) {
        raw.indexOf(parsedUrl.host, ignoreCase = true)
    } else {
        -1
    }

    if (hostIndex < 0) {
        withStyle(SpanStyle(color = pathColor)) { append(raw) }
        return@buildAnnotatedString
    }

    val hostEnd = hostIndex + parsedUrl.host.length
    val queryStart = raw.indexOf('?', startIndex = hostEnd)
    val hashStart = raw.indexOf('#', startIndex = hostEnd)
    val tailStart = listOf(queryStart, hashStart).filter { it >= 0 }.minOrNull() ?: raw.length

    // Scheme (dimmed)
    if (hostIndex > 0) {
        withStyle(SpanStyle(color = mutedColor.copy(alpha = 0.75f))) {
            append(raw.substring(0, hostIndex))
        }
    }
    // Host (bold primary highlight so domain stands out clearly)
    withStyle(SpanStyle(color = hostColor, fontWeight = FontWeight.Bold)) {
        append(raw.substring(hostIndex, hostEnd))
    }
    // Path (crisp primary body ink)
    if (tailStart > hostEnd) {
        withStyle(SpanStyle(color = pathColor)) {
            append(raw.substring(hostEnd, tailStart))
        }
    }
    // Query & fragment (muted)
    if (tailStart < raw.length) {
        withStyle(SpanStyle(color = mutedColor)) {
            append(raw.substring(tailStart))
        }
    }
}

@PreviewLightDark
@Composable
private fun ScanResultSheetPixPreview() {
    val payload = PixParser.buildPayload(
        key = "+5511999999999",
        merchantName = "Cafe Central",
        merchantCity = "Sao Paulo",
        amount = 49.90,
        txId = "PEDIDO123"
    )
    PixPreviewSheet(payload)
}

@PreviewLightDark
@Composable
private fun ScanResultSheetDynamicPixPreview() {
    fun tlv(tag: String, value: String) = tag + value.length.toString().padStart(2, '0') + value
    val body = tlv("00", "01") + tlv("01", "12") +
        tlv("26", tlv("00", "br.gov.bcb.pix") + tlv("25", "pix.santander.com.br/qr/v2/cobv/9d36b84f-c70b")) +
        tlv("52", "0000") + tlv("53", "986") + tlv("54", "1289.90") + tlv("58", "BR") +
        tlv("59", "LOJA EXEMPLO DE MOVEIS LTDA".take(25)) + tlv("60", "CURITIBA") + tlv("62", tlv("05", "***")) + "6304"
    PixPreviewSheet(body + PixParser.calculateCrc16(body))
}

@PreviewLightDark
@Composable
private fun ScanResultSheetTamperedPixPreview() {
    val payload = PixParser.buildPayload(key = "12345678000195", merchantName = "Joao da Silva")
    PixPreviewSheet(payload.dropLast(4) + "0000")
}

@Composable
private fun PixPreviewSheet(payload: String) {
    QrdroidTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ScanResultSheetContent(
                scanItem = ScanItem(
                    id = 1,
                    rawValue = payload,
                    displayValue = payload,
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

@PreviewLightDark
@Composable
private fun ScanResultSheetUrlPreview() {
    QrdroidTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ScanResultSheetContent(
                scanItem = ScanItem(
                    id = 2,
                    rawValue = "https://www.amazon.com.br/dp/B09V3KXJPB/ref=sr_1_1?keywords=usb+c&qid=171234&sr=8-1#reviews",
                    displayValue = "https://www.amazon.com.br/dp/B09V3KXJPB/ref=sr_1_1?keywords=usb+c&qid=171234&sr=8-1#reviews",
                    formatName = "QR Code",
                    formatCode = 256,
                    valueType = ScanType.URL,
                    isFavorite = false
                ),
                isFromHistory = false,
                onDismiss = {},
                onToggleFavorite = {}
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ScanResultSheetShortUrlPreview() {
    QrdroidTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ScanResultSheetContent(
                scanItem = ScanItem(
                    id = 3,
                    rawValue = "http://bit.ly/3xYzAbC",
                    displayValue = "http://bit.ly/3xYzAbC",
                    formatName = "QR Code",
                    formatCode = 256,
                    valueType = ScanType.URL,
                    isFavorite = false
                ),
                isFromHistory = false,
                onDismiss = {},
                onToggleFavorite = {}
            )
        }
    }
}
