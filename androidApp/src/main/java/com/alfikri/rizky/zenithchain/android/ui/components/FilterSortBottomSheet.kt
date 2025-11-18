package com.alfikri.rizky.zenithchain.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alfikri.rizky.zenithchain.android.R
import com.alfikri.rizky.zenithchain.android.ui.theme.*
import com.alfikri.rizky.zenithchain.features.home.presentation.ExchangeRateModel
import com.alfikri.rizky.zenithchain.features.home.presentation.SortType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSortBottomSheet(
    cryptoList: List<ExchangeRateModel>,
    selectedCryptos: List<String>,
    currentSortType: SortType,
    onDismiss: () -> Unit,
    onApplyFilter: (selectedCryptos: List<String>, sortType: SortType) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var localSelectedCryptos by remember { mutableStateOf(selectedCryptos.toSet()) }
    var selectedSortType by remember { mutableStateOf(currentSortType) }

    val filteredList = remember(searchQuery, cryptoList) {
        if (searchQuery.isEmpty()) {
            cryptoList
        } else {
            cryptoList.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.currencyId.contains(searchQuery, ignoreCase = true) ||
                        it.unit.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = MaterialTheme.shapes.extraLarge,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.filter_cryptocurrencies),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Sort section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = stringResource(R.string.sort_by),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.sort_by),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sort buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSortType == SortType.NAME_ASC || selectedSortType == SortType.NAME_DESC,
                    onClick = {
                        selectedSortType = if (selectedSortType == SortType.NAME_ASC) {
                            SortType.NAME_DESC
                        } else {
                            SortType.NAME_ASC
                        }
                    },
                    label = { Text(stringResource(R.string.name)) },
                    colors = FilterChipDefaults.filterChipColors().copy(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = selectedSortType == SortType.MARKET_CAP_RANK_ASC || selectedSortType == SortType.MARKET_CAP_RANK_DESC,
                    onClick = {
                        selectedSortType = if (selectedSortType == SortType.MARKET_CAP_RANK_ASC) {
                            SortType.MARKET_CAP_RANK_ASC
                        } else {
                            SortType.MARKET_CAP_RANK_DESC
                        }
                    },
                    label = { Text(stringResource(R.string.exchange_rate)) },
                    colors = FilterChipDefaults.filterChipColors().copy(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Selected cryptos as pills
            if (localSelectedCryptos.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    localSelectedCryptos.forEach { cryptoId ->
                        val crypto = cryptoList.find { it.currencyId == cryptoId }
                        crypto?.let {
                            AssistChip(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .border(
                                        width = 0.dp,
                                        color = Color.Transparent,
                                        shape = CircleShape
                                    ),
                                onClick = {
                                    localSelectedCryptos = localSelectedCryptos - cryptoId
                                },
                                label = { Text(it.unit.uppercase()) },
                                leadingIcon = {
                                    AsyncImage(
                                        model = it.icon,
                                        contentDescription = it.name,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.remove),
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_to_filter),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedContainerColor = if (MaterialTheme.colorScheme.surface == Color.White) {
                        InputBackground
                    } else {
                        InputBackgroundDark
                    },
                    unfocusedContainerColor = if (MaterialTheme.colorScheme.surface == Color.White) {
                        InputBackground
                    } else {
                        InputBackgroundDark
                    }
                )
            )

            // Crypto list for selection
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 250.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filteredList) { crypto ->
                    FilterCryptoItem(
                        crypto = crypto,
                        isSelected = crypto.currencyId in localSelectedCryptos,
                        onToggle = {
                            localSelectedCryptos = if (crypto.currencyId in localSelectedCryptos) {
                                localSelectedCryptos - crypto.currencyId
                            } else {
                                localSelectedCryptos + crypto.currencyId
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Apply button
            Button(
                onClick = {
                    onApplyFilter(localSelectedCryptos.toList(), selectedSortType)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text(
                    text = stringResource(R.string.apply_filter, localSelectedCryptos.size),
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun FilterCryptoItem(
    crypto: ExchangeRateModel,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        } else {
            Color.Transparent
        },
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Crypto icon with gradient
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(GradientBlue, GradientPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (crypto.icon != null) {
                    AsyncImage(
                        model = crypto.icon,
                        contentDescription = crypto.name,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Text(
                        text = crypto.unit.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = crypto.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = crypto.unit.uppercase(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Checkbox
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}
