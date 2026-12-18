package com.carlosnc.qrdroid.ui.create

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt
import com.carlosnc.qrdroid.R
import com.carlosnc.qrdroid.ui.common.copyToClipboard
import com.carlosnc.qrdroid.ui.theme.QrdroidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateQrScreen(
    viewModel: CreateQrViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDarkPicker by rememberSaveable { mutableStateOf(false) }
    var showLightPicker by rememberSaveable { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (showDarkPicker) {
        HsvColorPickerDialog(
            title = stringResource(R.string.create_color_pick_code),
            initialColor = uiState.darkColor,
            onColorSelected = { viewModel.onDarkColorChange(it) },
            onDismiss = { showDarkPicker = false }
        )
    }

    if (showLightPicker) {
        HsvColorPickerDialog(
            title = stringResource(R.string.create_color_pick_background),
            initialColor = uiState.lightColor,
            onColorSelected = { viewModel.onLightColorChange(it) },
            onDismiss = { showLightPicker = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.create_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            lineHeight = 24.sp
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            // Single-choice M3 Segmented Button type selector (proper Radio/Tab semantics)
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                QrCreateType.entries.forEachIndexed { index, type ->
                    val isSelected = uiState.selectedType == type
                    val shortLabel = when (type) {
                        QrCreateType.TEXT -> "Texto"
                        QrCreateType.URL -> "Link"
                        QrCreateType.WIFI -> "Wi-Fi"
                        QrCreateType.PIX -> "PIX"
                    }
                    val icon = when (type) {
                        QrCreateType.TEXT -> Icons.Default.TextFields
                        QrCreateType.URL -> Icons.Default.Language
                        QrCreateType.WIFI -> Icons.Default.Wifi
                        QrCreateType.PIX -> Icons.Default.Payments
                    }
                    SegmentedButton(
                        selected = isSelected,
                        onClick = { viewModel.selectType(type) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = QrCreateType.entries.size
                        ),
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) {
                val isTwoPane = maxWidth >= 720.dp

                val formContent: @Composable () -> Unit = {
                    CreateQrFormFields(
                        uiState = uiState,
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        onTextChange = viewModel::onTextChange,
                        onUrlChange = viewModel::onUrlChange,
                        onWifiSsidChange = viewModel::onWifiSsidChange,
                        onWifiPasswordChange = viewModel::onWifiPasswordChange,
                        onWifiSecurityChange = viewModel::onWifiSecurityChange,
                        onWifiHiddenChange = viewModel::onWifiHiddenChange,
                        onPixKeyChange = viewModel::onPixKeyChange,
                        onPixMerchantNameChange = viewModel::onPixMerchantNameChange,
                        onPixMerchantCityChange = viewModel::onPixMerchantCityChange,
                        onPixAmountChange = viewModel::onPixAmountChange,
                        onPixTxIdChange = viewModel::onPixTxIdChange
                    )

                    SlimColorBar(
                        darkColor = uiState.darkColor,
                        lightColor = uiState.lightColor,
                        onDarkClick = { showDarkPicker = true },
                        onLightClick = { showLightPicker = true },
                        onSwapColors = { viewModel.swapColors() },
                        onResetColors = { viewModel.resetColors() }
                    )

                    QrContrastWarningBanner(
                        darkColor = uiState.darkColor,
                        lightColor = uiState.lightColor
                    )
                }

                val previewContent: @Composable () -> Unit = {
                    QrPreviewCard(
                        uiState = uiState,
                        onShare = { viewModel.shareQrCode(context) },
                        onSave = { viewModel.saveQrToGallery(context) },
                        onCopy = {
                            copyToClipboard(context, uiState.generatedPayload)
                        }
                    )
                }

                if (isTwoPane) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .widthIn(max = 488.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            formContent()
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                        Column(
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            previewContent()
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        formContent()
                        previewContent()
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateQrFormFields(
    uiState: CreateQrUiState,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    onTextChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onWifiSsidChange: (String) -> Unit,
    onWifiPasswordChange: (String) -> Unit,
    onWifiSecurityChange: (String) -> Unit,
    onWifiHiddenChange: (Boolean) -> Unit,
    onPixKeyChange: (String) -> Unit,
    onPixMerchantNameChange: (String) -> Unit,
    onPixMerchantCityChange: (String) -> Unit,
    onPixAmountChange: (String) -> Unit,
    onPixTxIdChange: (String) -> Unit
) {
    when (uiState.selectedType) {
        QrCreateType.TEXT -> {
            OutlinedTextField(
                value = uiState.textContent,
                onValueChange = onTextChange,
                label = { Text(stringResource(R.string.create_text_label)) },
                placeholder = { Text(stringResource(R.string.create_text_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
                shape = MaterialTheme.shapes.small
            )
        }
        QrCreateType.URL -> {
            OutlinedTextField(
                value = uiState.urlContent,
                onValueChange = onUrlChange,
                label = { Text(stringResource(R.string.create_url_label)) },
                placeholder = { Text(stringResource(R.string.create_url_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = MaterialTheme.shapes.small
            )
        }
        QrCreateType.WIFI -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = uiState.wifiSsid,
                    onValueChange = onWifiSsidChange,
                    label = { Text(stringResource(R.string.create_wifi_ssid_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                // Security type selector (WPA/WPA2, WEP, Open)
                val securityOptions = listOf(
                    "WPA" to stringResource(R.string.create_wifi_security_wpa),
                    "WEP" to stringResource(R.string.create_wifi_security_wep),
                    "nopass" to stringResource(R.string.create_wifi_security_open)
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.create_wifi_security_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        securityOptions.forEachIndexed { index, (value, label) ->
                            SegmentedButton(
                                selected = uiState.wifiSecurity.equals(value, ignoreCase = true),
                                onClick = { onWifiSecurityChange(value) },
                                shape = SegmentedButtonDefaults.itemShape(index, securityOptions.size),
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }

                if (!uiState.wifiSecurity.equals("nopass", ignoreCase = true)) {
                    OutlinedTextField(
                        value = uiState.wifiPassword,
                        onValueChange = onWifiPasswordChange,
                        label = { Text(stringResource(R.string.create_wifi_password_label)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = onTogglePasswordVisible) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = stringResource(
                                        if (passwordVisible) R.string.create_wifi_hide_password else R.string.create_wifi_show_password
                                    )
                                )
                            }
                        },
                        shape = MaterialTheme.shapes.small
                    )
                }

                // Hidden network toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable(role = Role.Switch) { onWifiHiddenChange(!uiState.wifiHidden) }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.create_wifi_hidden_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = uiState.wifiHidden,
                        onCheckedChange = onWifiHiddenChange
                    )
                }
            }
        }
        QrCreateType.PIX -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = uiState.pixKey,
                    onValueChange = onPixKeyChange,
                    label = { Text(stringResource(R.string.create_pix_key_label)) },
                    placeholder = { Text(stringResource(R.string.create_pix_key_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
                OutlinedTextField(
                    value = uiState.pixMerchantName,
                    onValueChange = onPixMerchantNameChange,
                    label = { Text(stringResource(R.string.create_pix_merchant_label)) },
                    placeholder = { Text(stringResource(R.string.create_pix_merchant_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    OutlinedTextField(
                        value = uiState.pixMerchantCity,
                        onValueChange = onPixMerchantCityChange,
                        label = {
                            Text(
                                text = stringResource(R.string.create_pix_city_label),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        placeholder = { Text(stringResource(R.string.create_pix_city_placeholder)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = MaterialTheme.shapes.small
                    )
                    OutlinedTextField(
                        value = uiState.pixAmount,
                        onValueChange = onPixAmountChange,
                        label = {
                            Text(
                                text = stringResource(R.string.create_pix_amount_label),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        placeholder = { Text(stringResource(R.string.create_pix_amount_placeholder)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = MaterialTheme.shapes.small
                    )
                }
                OutlinedTextField(
                    value = uiState.pixTxId,
                    onValueChange = onPixTxIdChange,
                    label = { Text(stringResource(R.string.create_pix_txid_label)) },
                    placeholder = { Text("***") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
            }
        }
    }
}

@Composable
private fun QrPreviewCard(
    uiState: CreateQrUiState,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onCopy: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val bitmap = uiState.qrBitmap
            if (bitmap != null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = Color(uiState.lightColor),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.padding(4.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.create_qr_content_desc),
                            modifier = Modifier
                                .size(220.dp)
                                .padding(14.dp)
                        )
                        if (uiState.isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QrActionButton(
                        icon = Icons.Default.Share,
                        label = stringResource(R.string.create_action_share),
                        onClick = onShare
                    )
                    QrActionButton(
                        icon = Icons.Default.Download,
                        label = stringResource(R.string.create_action_save),
                        onClick = onSave
                    )
                    QrActionButton(
                        icon = Icons.Default.ContentCopy,
                        label = stringResource(R.string.create_action_copy),
                        onClick = onCopy
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 16.dp)
                ) {
                    if (uiState.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.create_generating),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = stringResource(R.string.create_empty_prompt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrContrastWarningBanner(
    darkColor: Int,
    lightColor: Int
) {
    val contrast = remember(darkColor, lightColor) {
        ColorUtils.calculateContrast(darkColor, lightColor)
    }
    val isInverted = remember(darkColor, lightColor) {
        ColorUtils.calculateLuminance(darkColor) > ColorUtils.calculateLuminance(lightColor)
    }

    val message = when {
        contrast < 4.5 -> stringResource(R.string.create_contrast_warning_low, contrast)
        isInverted -> stringResource(R.string.create_contrast_warning_inverted)
        else -> null
    } ?: return

    val extended = QrdroidTheme.extendedColors
    Surface(
        shape = MaterialTheme.shapes.small,
        color = extended.warningContainer,
        border = BorderStroke(1.dp, extended.warning.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = null,
                tint = extended.onWarningContainer,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = extended.onWarningContainer
            )
        }
    }
}

/**
 * Balanced 50/50 color bar with Swap & Reset actions and generous touch targets.
 */
@Composable
private fun SlimColorBar(
    darkColor: Int,
    lightColor: Int,
    onDarkClick: () -> Unit,
    onLightClick: () -> Unit,
    onSwapColors: () -> Unit,
    onResetColors: () -> Unit
) {
    val isDefaultColors = darkColor == 0xFF000000.toInt() && lightColor == 0xFFFFFFFF.toInt()

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left half: Foreground / Code Color
            ColorSwatchButton(
                label = stringResource(R.string.create_color_code),
                colorInt = darkColor,
                onClick = onDarkClick,
                modifier = Modifier.weight(1f)
            )

            // Center: Swap colors button (48dp touch target)
            IconButton(
                onClick = onSwapColors,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = stringResource(R.string.create_color_swap),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Right half: Background Color
            ColorSwatchButton(
                label = stringResource(R.string.create_color_background),
                colorInt = lightColor,
                onClick = onLightClick,
                modifier = Modifier.weight(1f)
            )

            if (!isDefaultColors) {
                IconButton(
                    onClick = onResetColors,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = stringResource(R.string.create_color_reset),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchButton(
    label: String,
    colorInt: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hex = remember(colorInt) { String.format("#%06X", 0xFFFFFF and colorInt) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color(colorInt))
                .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = hex,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

/**
 * Accessible HSV Color Picker Dialog with 2D SV panel, Hue slider, Hex text input,
 * scrollable layout, and 48dp touch targets.
 */
@Composable
private fun HsvColorPickerDialog(
    title: String,
    initialColor: Int,
    onColorSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val hsv = remember(initialColor) {
        val array = FloatArray(3)
        android.graphics.Color.colorToHSV(initialColor, array)
        array
    }

    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var saturation by remember { mutableFloatStateOf(hsv[1]) }
    var value by remember { mutableFloatStateOf(hsv[2]) }

    val currentColorInt = remember(hue, saturation, value) {
        android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
    }
    val formattedHex = remember(currentColorInt) {
        String.format("#%06X", 0xFFFFFF and currentColorInt)
    }

    var hexInput by remember(formattedHex) { mutableStateOf(formattedHex) }

    val blackLabel = stringResource(R.string.create_color_black_shortcut)
    val whiteLabel = stringResource(R.string.create_color_white_shortcut)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SaturationValueBox(
                    hue = hue,
                    saturation = saturation,
                    value = value,
                    onPositionChanged = { newSat, newVal ->
                        saturation = newSat
                        value = newVal
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.25f)
                )

                HueSlider(
                    hue = hue,
                    onHueChanged = { hue = it },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val sanitized = raw.uppercase().filter { it in "#0123456789ABCDEF" }.take(7)
                        hexInput = sanitized
                        val normalized = if (sanitized.startsWith("#")) sanitized else "#$sanitized"
                        if (normalized.length == 7) {
                            runCatching { normalized.toColorInt() }
                                .onSuccess { parsed ->
                                    val parsedHsv = FloatArray(3)
                                    android.graphics.Color.colorToHSV(parsed, parsedHsv)
                                    hue = parsedHsv[0]
                                    saturation = parsedHsv[1]
                                    value = parsedHsv[2]
                                }
                        }
                    },
                    label = { Text(stringResource(R.string.create_color_hex_label)) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(currentColorInt))
                                .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.create_color_presets_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorPresetChip(
                            label = stringResource(R.string.create_color_black_label),
                            color = Color.Black,
                            selected = currentColorInt == android.graphics.Color.BLACK,
                            accessibilityDescription = blackLabel,
                            onClick = {
                                saturation = 0f
                                value = 0f
                            }
                        )
                        ColorPresetChip(
                            label = stringResource(R.string.create_color_white_label),
                            color = Color.White,
                            selected = currentColorInt == android.graphics.Color.WHITE,
                            accessibilityDescription = whiteLabel,
                            onClick = {
                                saturation = 0f
                                value = 1f
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onColorSelected(currentColorInt)
                    onDismiss()
                },
                shape = CircleShape
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = CircleShape
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun ColorPresetChip(
    label: String,
    color: Color,
    selected: Boolean,
    accessibilityDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            )
        },
        shape = CircleShape,
        modifier = modifier.semantics { contentDescription = accessibilityDescription }
    )
}

@Composable
private fun SaturationValueBox(
    hue: Float,
    saturation: Float,
    value: Float,
    onPositionChanged: (saturation: Float, value: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val pureHueColor = remember(hue) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }
    val selectedColor = remember(hue, saturation, value) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value)))
    }
    val svDesc = stringResource(R.string.create_color_sv_box)

    val density = LocalDensity.current
    val thumbRadiusDp = 13.dp
    val insetPx = with(density) { thumbRadiusDp.toPx() }

    Box(
        modifier = modifier
            .semantics {
                contentDescription = svDesc
                stateDescription = "S ${(saturation * 100).toInt()}%, B ${(value * 100).toInt()}%"
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val trackWidth = (size.width - 2 * insetPx).coerceAtLeast(1f)
                    val trackHeight = (size.height - 2 * insetPx).coerceAtLeast(1f)

                    val s = ((down.position.x - insetPx) / trackWidth).coerceIn(0f, 1f)
                    val v = (1f - ((down.position.y - insetPx) / trackHeight)).coerceIn(0f, 1f)
                    onPositionChanged(s, v)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val currentS = ((change.position.x - insetPx) / trackWidth).coerceIn(0f, 1f)
                        val currentV = (1f - ((change.position.y - insetPx) / trackHeight)).coerceIn(0f, 1f)
                        onPositionChanged(currentS, currentV)
                        change.consume()
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(thumbRadiusDp)
                .clip(MaterialTheme.shapes.small)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.small)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = pureHueColor)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.White, Color.Transparent)
                    )
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black)
                    )
                )
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackWidth = (size.width - 2 * insetPx).coerceAtLeast(1f)
            val trackHeight = (size.height - 2 * insetPx).coerceAtLeast(1f)
            val thumbX = insetPx + (saturation * trackWidth)
            val thumbY = insetPx + ((1f - value) * trackHeight)

            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = 13.5.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = Color.White,
                radius = 12.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = selectedColor,
                radius = 8.5.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
        }
    }
}

@Composable
private fun HueSlider(
    hue: Float,
    onHueChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val rainbowColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }
    val hueColor = remember(hue) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }
    val sliderDesc = stringResource(R.string.create_color_hue_slider)

    val density = LocalDensity.current
    val thumbRadiusDp = 13.dp
    val insetPx = with(density) { thumbRadiusDp.toPx() }

    Box(
        modifier = modifier
            .height(48.dp)
            .semantics {
                contentDescription = sliderDesc
                progressBarRangeInfo = ProgressBarRangeInfo(hue, 0f..360f)
                setProgress { target ->
                    onHueChanged(target.coerceIn(0f, 360f))
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val trackWidth = (size.width - 2 * insetPx).coerceAtLeast(1f)
                    val newHue = (((down.position.x - insetPx) / trackWidth).coerceIn(0f, 1f) * 360f)
                    onHueChanged(newHue)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val currentHue = (((change.position.x - insetPx) / trackWidth).coerceIn(0f, 1f) * 360f)
                        onHueChanged(currentHue)
                        change.consume()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = thumbRadiusDp)
                .height(26.dp)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(brush = Brush.horizontalGradient(rainbowColors))
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackWidth = (size.width - 2 * insetPx).coerceAtLeast(1f)
            val thumbX = insetPx + (hue / 360f) * trackWidth
            val thumbY = size.height / 2f

            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = 13.5.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = Color.White,
                radius = 12.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = hueColor,
                radius = 8.5.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
        }
    }
}

@Composable
private fun QrActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedIconButton(
            onClick = onClick,
            modifier = Modifier.size(52.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = IconButtonDefaults.outlinedIconButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@PreviewLightDark
@Composable
private fun CreateQrPixPreview() {
    QrdroidTheme(dynamicColor = false) {
        val vm = remember {
            CreateQrViewModel().apply {
                selectType(QrCreateType.PIX)
                onPixKeyChange("contato@qrdroid.app")
            }
        }
        CreateQrScreen(viewModel = vm)
    }
}

@PreviewLightDark
@Composable
private fun CreateQrWifiPreview() {
    QrdroidTheme(dynamicColor = false) {
        val vm = remember {
            CreateQrViewModel().apply {
                selectType(QrCreateType.WIFI)
                onWifiSsidChange("Escritorio_5G")
            }
        }
        CreateQrScreen(viewModel = vm)
    }
}
