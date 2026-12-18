package com.carlosnc.qrdroid.ui.history

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.carlosnc.qrdroid.R
import com.carlosnc.qrdroid.data.model.ScanItem
import com.carlosnc.qrdroid.data.model.ScanType
import com.carlosnc.qrdroid.scanner.PixParser
import com.carlosnc.qrdroid.scanner.UrlParser
import com.carlosnc.qrdroid.scanner.UrlSecurity
import com.carlosnc.qrdroid.ui.common.categoryColor
import com.carlosnc.qrdroid.ui.common.categoryIcon
import com.carlosnc.qrdroid.ui.common.onCategoryColor
import com.carlosnc.qrdroid.ui.common.copyToClipboard
import com.carlosnc.qrdroid.ui.common.formatHistoryTimestamp
import com.carlosnc.qrdroid.ui.common.icon
import com.carlosnc.qrdroid.ui.scanner.ScanResultBottomSheet
import com.carlosnc.qrdroid.ui.theme.QrdroidTheme
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    modifier: Modifier = Modifier,
    onOpenScanner: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    var isSearchVisible by rememberSaveable { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<ScanItem?>(null) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val deletedMsg = stringResource(R.string.history_snackbar_deleted)
    val undoLabel = stringResource(R.string.history_snackbar_undo)
    val clearedMsg = stringResource(R.string.history_snackbar_cleared)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.history_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            lineHeight = 24.sp
                        )
                    )
                },
                actions = {
                    if (uiState.totalScanCount > 0) {
                        IconButton(
                            onClick = {
                                isSearchVisible = !isSearchVisible
                                if (!isSearchVisible) {
                                    viewModel.onSearchQueryChanged("")
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isSearchVisible) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = stringResource(
                                    if (isSearchVisible) R.string.history_search_close else R.string.history_search_open
                                ),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (uiState.scans.isNotEmpty()) {
                        IconButton(
                            onClick = { exportHistoryCsv(context, uiState.scans) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(R.string.history_export_csv),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (uiState.totalScanCount > 0) {
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = stringResource(R.string.history_clear_all),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .imePadding()
        ) {
            // Expandable Search Bar
            AnimatedVisibility(visible = isSearchVisible) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.history_search_placeholder),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.history_search_clear)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Horizontal Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilter.entries.forEach { filter ->
                    val isSelected = uiState.activeFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onFilterSelected(filter) },
                        leadingIcon = if (filter == HistoryFilter.FAVORITES) {
                            {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            null
                        },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            iconColor = QrdroidTheme.extendedColors.favorite
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            // History List / Adaptive Grid / Empty State
            if (uiState.scans.isEmpty()) {
                EmptyHistoryView(
                    activeFilter = uiState.activeFilter,
                    hasSearchQuery = uiState.searchQuery.isNotBlank(),
                    totalScanCount = uiState.totalScanCount,
                    onOpenScanner = onOpenScanner,
                    onClearFilters = {
                        viewModel.clearFilters()
                        isSearchVisible = false
                    }
                )
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useGrid = maxWidth >= 680.dp
                    if (useGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.scans, key = { it.id }) { item ->
                                HistoryItemCard(
                                    item = item,
                                    onClick = { viewModel.selectItem(item) },
                                    onToggleFavorite = { viewModel.toggleFavorite(item) },
                                    onDelete = { itemToDelete = item },
                                    onCopy = { copyToClipboard(context, item.rawValue) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.scans, key = { it.id }) { item ->
                                HistoryItemCard(
                                    item = item,
                                    onClick = { viewModel.selectItem(item) },
                                    onToggleFavorite = { viewModel.toggleFavorite(item) },
                                    onDelete = { itemToDelete = item },
                                    onCopy = { copyToClipboard(context, item.rawValue) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail Bottom Sheet when an item is selected
    uiState.selectedItem?.let { selected ->
        ScanResultBottomSheet(
            scanItem = selected,
            isFromHistory = true,
            onDismiss = { viewModel.selectItem(null) },
            onToggleFavorite = { viewModel.toggleFavorite(it) }
        )
    }

    // Confirmation dialog for deleting a single item (with Undo via Snackbar)
    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.history_delete_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.history_delete_dialog_message, item.displayValue.take(40)),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val deleted = item
                        viewModel.deleteItem(deleted)
                        itemToDelete = null
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = deletedMsg,
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.restoreItem(deleted)
                            }
                        }
                    },
                    shape = CircleShape
                ) {
                    Text(
                        text = stringResource(R.string.history_delete),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToDelete = null },
                    shape = CircleShape
                ) {
                    Text(stringResource(R.string.action_cancel), style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    // Confirmation dialog for clearing all history
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.history_clear_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = androidx.compose.ui.res.pluralStringResource(
                        R.plurals.history_clear_dialog_message,
                        uiState.totalScanCount,
                        uiState.totalScanCount
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearDialog = false
                        isSearchVisible = false
                        scope.launch {
                            snackbarHostState.showSnackbar(clearedMsg)
                        }
                    },
                    shape = CircleShape
                ) {
                    Text(
                        text = stringResource(R.string.history_clear_confirm),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearDialog = false },
                    shape = CircleShape
                ) {
                    Text(stringResource(R.string.action_cancel), style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }
}

@Composable
fun HistoryItemCard(
    item: ScanItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = QrdroidTheme.extendedColors
    val dateStr = remember(item.timestamp) { formatHistoryTimestamp(item.timestamp) }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Category Icon Badge with high-contrast solid fill
                Surface(
                    shape = CircleShape,
                    color = item.valueType.categoryColor(),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.valueType.categoryIcon(),
                            contentDescription = item.valueType.displayName,
                            tint = item.valueType.onCategoryColor(),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    if (item.valueType == ScanType.URL) {
                        val parsedUrl = remember(item.rawValue) { UrlParser.parse(item.rawValue) }
                        val isHttps = parsedUrl.security == UrlSecurity.SECURE_HTTPS
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = parsedUrl.displayHost,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = if (isHttps) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = stringResource(
                                    if (isHttps) R.string.result_url_https_secure else R.string.result_url_http_insecure
                                ),
                                tint = if (isHttps) extendedColors.pix else extendedColors.warning,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        val pathPreview = parsedUrl.readablePath.ifBlank {
                            stringResource(R.string.result_url_root_path)
                        }
                        Text(
                            text = pathPreview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (item.valueType == ScanType.PIX) {
                        val pix = remember(item.rawValue) { PixParser.parse(item.rawValue) }
                        val recipient = remember(pix.merchantName) {
                            pix.merchantName?.let(PixParser::prettifyName)
                        } ?: stringResource(R.string.result_pix_recipient_unknown)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = recipient,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (pix.hasAmount) {
                                    extendedColors.pixContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Text(
                                    text = if (pix.hasAmount) {
                                        PixParser.formatAmount(pix.amount ?: 0.0)
                                    } else {
                                        stringResource(R.string.result_pix_open_amount)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pix.hasAmount) {
                                        extendedColors.pix
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        val locationHost = remember(pix.locationUrl) {
                            pix.locationUrl?.let { UrlParser.parse(it).displayHost.ifBlank { it } }
                        }
                        val subtitleIcon = when {
                            pix.isDynamic -> Icons.Default.Bolt
                            pix.keyType != null -> pix.keyType!!.icon()
                            else -> null
                        }
                        val subtitleText = when {
                            pix.isDynamic && !locationHost.isNullOrBlank() ->
                                "${stringResource(R.string.result_pix_dynamic)} · $locationHost"
                            !pix.formattedKey.isNullOrBlank() -> {
                                val city = pix.merchantCity?.let(PixParser::prettifyName)
                                if (!city.isNullOrBlank()) "${pix.formattedKey} · $city" else pix.formattedKey!!
                            }
                            else -> item.displayValue
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (subtitleIcon != null) {
                                Icon(
                                    imageVector = subtitleIcon,
                                    contentDescription = null,
                                    tint = if (pix.isDynamic) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = item.displayValue,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = item.formatName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                thickness = 0.8.dp
            )

            // Action Row: [Favorito] [Copiar] [Excluir] — icons have null contentDescription to avoid TalkBack duplication
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = if (item.isFavorite) extendedColors.favorite else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (item.isFavorite) R.string.history_favorite_active else R.string.history_favorite_inactive
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.isFavorite) extendedColors.favorite else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (item.isFavorite) FontWeight.Bold else FontWeight.Medium
                    )
                }

                TextButton(
                    onClick = onCopy,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.result_copy),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                TextButton(
                    onClick = onDelete,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.history_delete),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyHistoryView(
    activeFilter: HistoryFilter,
    modifier: Modifier = Modifier,
    hasSearchQuery: Boolean = false,
    totalScanCount: Int = 0,
    onOpenScanner: () -> Unit = {},
    onClearFilters: () -> Unit = {}
) {
    val extendedColors = QrdroidTheme.extendedColors
    val isCompletelyEmpty = totalScanCount == 0 && !hasSearchQuery && activeFilter == HistoryFilter.ALL

    val icon = when {
        hasSearchQuery -> Icons.Default.SearchOff
        activeFilter == HistoryFilter.FAVORITES -> Icons.Default.StarBorder
        activeFilter == HistoryFilter.ALL -> Icons.Default.History
        else -> Icons.Default.FilterList
    }

    val iconTint = when {
        hasSearchQuery -> MaterialTheme.colorScheme.outline
        activeFilter == HistoryFilter.FAVORITES -> extendedColors.favorite
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    }

    val titleRes = when {
        hasSearchQuery -> R.string.history_empty_search_title
        activeFilter == HistoryFilter.FAVORITES -> R.string.history_empty_favorites_title
        activeFilter == HistoryFilter.ALL -> R.string.history_empty_all_title
        else -> R.string.history_empty_filter_title
    }

    val subtitleRes = when {
        hasSearchQuery -> R.string.history_empty_search_subtitle
        activeFilter == HistoryFilter.FAVORITES -> R.string.history_empty_favorites_subtitle
        activeFilter == HistoryFilter.ALL -> R.string.history_empty_all_subtitle
        else -> R.string.history_empty_filter_subtitle
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(subtitleRes),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isCompletelyEmpty) {
            FilledTonalButton(
                onClick = onOpenScanner,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.history_empty_cta_scan),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else if (hasSearchQuery || activeFilter != HistoryFilter.ALL) {
            OutlinedButton(
                onClick = onClearFilters,
                shape = CircleShape
            ) {
                Text(
                    text = stringResource(R.string.history_empty_cta_clear_filter),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

private fun exportHistoryCsv(context: Context, scans: List<ScanItem>) {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    val csv = buildString {
        append("ID,Data,Hora,Formato,Tipo,Favorito,Conteúdo\n")
        scans.forEach { item ->
            val dateStr = sdf.format(Date(item.timestamp))
            val parts = dateStr.split(" ")
            val d = parts.getOrNull(0) ?: ""
            val h = parts.getOrNull(1) ?: ""
            val escaped = "\"" + item.rawValue.replace("\"", "\"\"") + "\""
            append("${item.id},$d,$h,${item.formatName},${item.valueType.displayName},${if (item.isFavorite) "Sim" else "Não"},$escaped\n")
        }
    }

    try {
        val cachePath = File(context.cacheDir, "exports")
        cachePath.mkdirs()
        val file = File(cachePath, "historico_qrdroid_${System.currentTimeMillis()}.csv")
        file.writeText(csv, Charsets.UTF_8)

        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, file)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, "Histórico de Leituras - QRDroid")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Exportar Histórico"))
    } catch (e: Exception) {
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        context.startActivity(Intent.createChooser(textIntent, "Exportar Histórico"))
    }
}

@PreviewLightDark
@Composable
private fun HistoryCardsPreview() {
    QrdroidTheme(dynamicColor = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HistoryItemCard(
                item = ScanItem(
                    id = 1,
                    rawValue = "https://developer.android.com/jetpack/compose",
                    displayValue = "https://developer.android.com/jetpack/compose",
                    formatName = "QR Code",
                    formatCode = 256,
                    valueType = ScanType.URL,
                    isFavorite = true
                ),
                onClick = {},
                onToggleFavorite = {},
                onDelete = {},
                onCopy = {}
            )
            HistoryItemCard(
                item = ScanItem(
                    id = 2,
                    rawValue = PixParser.buildPayload(
                        key = "+5511999999999",
                        merchantName = "CAFE CENTRAL",
                        merchantCity = "SAO PAULO",
                        amount = 49.90
                    ),
                    displayValue = "PIX R$ 49,90 — Café Central",
                    formatName = "QR Code",
                    formatCode = 256,
                    valueType = ScanType.PIX,
                    isFavorite = false
                ),
                onClick = {},
                onToggleFavorite = {},
                onDelete = {},
                onCopy = {}
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyHistoryPreview() {
    QrdroidTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            EmptyHistoryView(
                activeFilter = HistoryFilter.ALL,
                totalScanCount = 0
            )
        }
    }
}
