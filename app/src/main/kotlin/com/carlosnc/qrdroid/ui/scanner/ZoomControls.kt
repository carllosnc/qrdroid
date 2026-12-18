package com.carlosnc.qrdroid.ui.scanner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carlosnc.qrdroid.R
import com.carlosnc.qrdroid.ui.theme.QrdroidTheme

@Composable
fun ZoomControls(
    currentZoomRatio: Float,
    onZoomSelected: (Float) -> Unit,
    modifier: Modifier = Modifier,
    maxZoomRatio: Float = 3.0f
) {
    val extended = QrdroidTheme.extendedColors
    val zoomOptions = buildList {
        add("1x" to 1.0f)
        if (maxZoomRatio >= 1.8f) add("2x" to 2.0f.coerceAtMost(maxZoomRatio))
        if (maxZoomRatio >= 2.6f) add("3x" to 3.0f.coerceAtMost(maxZoomRatio))
    }

    val closestOption = zoomOptions.minByOrNull { (_, value) ->
        kotlin.math.abs(currentZoomRatio - value)
    }?.second ?: 1.0f

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0x99000000))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        zoomOptions.forEach { (label, zoomValue) ->
            val isSelected = closestOption == zoomValue
            val description = stringResource(R.string.scanner_zoom_option, label)
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) extended.scannerAccent else Color.Transparent)
                    .semantics {
                        selected = isSelected
                        contentDescription = description
                    }
                    .clickable(role = Role.Button) { onZoomSelected(zoomValue) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) extended.scannerOnAccent else Color.White,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
