package com.alfikri.rizky.zenithchain.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alfikri.rizky.zenithchain.android.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.alfikri.rizky.zenithchain.android.ui.components.*
import com.alfikri.rizky.zenithchain.android.ui.theme.*
import com.alfikri.rizky.zenithchain.features.home.presentation.*
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel = koinViewModel(),
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiExchangeRateState.collectAsState()
    val scope = rememberCoroutineScope()

    var showCryptoSelector by remember { mutableStateOf(false) }
    var showFilterSort by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("1") }
    var isRefreshing by remember { mutableStateOf(false) }

    // Apply filters from UI state
    val displayedCryptos = remember(uiState.exchangeRates, uiState.filteredCryptoIds) {
        if (uiState.filteredCryptoIds.isEmpty()) {
            uiState.exchangeRates
        } else {
            uiState.exchangeRates.filter { it.currencyId in uiState.filteredCryptoIds }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when {
            uiState.isLoading && uiState.exchangeRates.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            uiState.error != null && uiState.exchangeRates.isEmpty() -> {
                ErrorContent(
                    error = uiState.error ?: "Unknown error",
                    onRetry = { viewModel.refresh() },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    // Header
                    HomeHeader(onNavigateToSettings = onNavigateToSettings)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Amount Section
                    AmountSection(
                        selectedCrypto = uiState.exchangeRates.find {
                            it.currencyId == uiState.selectedAsset.currencyId
                        },
                        amount = amountText,
                        onAmountChange = { newAmount ->
                            amountText = newAmount
                            newAmount.toIntOrNull()?.let {
                                viewModel.updateAmount(it)
                            }
                        },
                        onCryptoSelectorClick = { showCryptoSelector = true },
                        onFilterClick = { showFilterSort = true },
                        hasActiveFilter = uiState.filteredCryptoIds.isNotEmpty()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // View controls
                    ViewControls(
                        viewMode = uiState.viewMode,
                        sortType = uiState.sortType,
                        onViewModeChange = { viewModel.updateViewMode(it) },
                        onSortOrderToggle = {
                            val newSort = when (uiState.sortType) {
                                SortType.NAME_ASC -> SortType.NAME_DESC
                                SortType.NAME_DESC -> SortType.NAME_ASC
                                SortType.MARKET_CAP_RANK_ASC -> SortType.MARKET_CAP_RANK_DESC
                                SortType.MARKET_CAP_RANK_DESC -> SortType.MARKET_CAP_RANK_ASC
                            }
                            viewModel.updateSortType(newSort)
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Crypto List with pull to refresh
                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            scope.launch {
                                isRefreshing = true
                                viewModel.refresh()
                                delay(1000) // Minimum refresh time for smooth UX
                                isRefreshing = false
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (displayedCryptos.isEmpty()) {
                            EmptyStateContent(modifier = Modifier.fillMaxSize())
                        } else {
                            when (uiState.viewMode) {
                                CryptoViewMode.LIST -> {
                                    CryptoListView(
                                        cryptos = displayedCryptos,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                CryptoViewMode.GRID -> {
                                    CryptoGridView(
                                        cryptos = displayedCryptos,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Loading overlay (shown when initial loading)
        if (uiState.isLoading && uiState.exchangeRates.isNotEmpty() && !isRefreshing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }

    // Bottom sheets
    if (showCryptoSelector) {
        CryptoSelectionBottomSheet(
            cryptoList = uiState.exchangeRates,
            selectedCrypto = uiState.exchangeRates.find { it.currencyId == uiState.selectedAsset.currencyId },
            onDismiss = {
                showCryptoSelector = false
            },
            onCryptoSelected = { crypto ->
                viewModel.updateExchangeRate(crypto.currencyId, crypto.value, amountText.toIntOrNull() ?: 1)
            }
        )
    }

    if (showFilterSort) {
        FilterSortBottomSheet(
            cryptoList = uiState.exchangeRates,
            selectedCryptos = uiState.filteredCryptoIds,
            currentSortType = uiState.sortType,
            onDismiss = {
                showFilterSort = false
            },
            onApplyFilter = { selectedCryptos, sortType ->
                viewModel.updateFilteredCryptoIds(selectedCryptos)
                viewModel.updateSortType(sortType)
            }
        )
    }
}

@Composable
private fun HomeHeader(
    onNavigateToSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile avatar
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
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        // Settings button
        IconButton(
            onClick = onNavigateToSettings,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun AmountSection(
    selectedCrypto: ExchangeRateModel?,
    amount: String,
    onAmountChange: (String) -> Unit,
    onCryptoSelectorClick: () -> Unit,
    onFilterClick: () -> Unit,
    hasActiveFilter: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.home_amount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Input field with crypto icon
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = if (MaterialTheme.colorScheme.surface == Color.White) {
                            InputBackground
                        } else {
                            InputBackgroundDark
                        }
                    ),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gradient crypto icon
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(GradientBlue, GradientPurple)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedCrypto?.icon != null) {
                                AsyncImage(
                                    model = selectedCrypto.icon,
                                    contentDescription = selectedCrypto.name,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Text(
                                    text = selectedCrypto?.unit?.take(1)?.uppercase() ?: "?",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Amount input
                        BasicTextField(
                            value = amount,
                            onValueChange = onAmountChange,
                            modifier = Modifier.weight(1f),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            decorationBox = { innerTextField ->
                                Box {
                                    if (amount.isEmpty()) {
                                        Text(
                                            text = "0.00",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        // Currency selector
                        Row(
                            modifier = Modifier.clickable(onClick = onCryptoSelectorClick),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = selectedCrypto?.unit?.uppercase() ?: "BTC",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select crypto",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Filter button with badge
                Box {
                    FilledTonalIconButton(
                        onClick = onFilterClick,
                        modifier = Modifier.size(52.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (hasActiveFilter) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (hasActiveFilter) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewControls(
    viewMode: CryptoViewMode,
    sortType: SortType,
    onViewModeChange: (CryptoViewMode) -> Unit,
    onSortOrderToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // View mode toggle
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(
                onClick = { onViewModeChange(CryptoViewMode.LIST) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (viewMode == CryptoViewMode.LIST) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (viewMode == CryptoViewMode.LIST) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "List view",
                    modifier = Modifier.size(20.dp)
                )
            }

            FilledTonalIconButton(
                onClick = { onViewModeChange(CryptoViewMode.GRID) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (viewMode == CryptoViewMode.GRID) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (viewMode == CryptoViewMode.GRID) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            ) {
                Icon(
                    imageVector = Icons.Default.GridView,
                    contentDescription = "Grid view",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Sort order toggle
        FilledTonalIconButton(
            onClick = onSortOrderToggle,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Icon(
                imageVector = when (sortType) {
                    SortType.NAME_ASC, SortType.MARKET_CAP_RANK_ASC -> Icons.Default.ArrowUpward
                    else -> Icons.Default.ArrowDownward
                },
                contentDescription = "Sort order",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CryptoListView(
    cryptos: List<ExchangeRateModel>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(cryptos) { crypto ->
            CryptoListItem(crypto = crypto)
        }
    }
}

@Composable
private fun CryptoGridView(
    cryptos: List<ExchangeRateModel>,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cryptos) { crypto ->
            CryptoGridItem(crypto = crypto)
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = "Error",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Oops! Something went wrong",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = error,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun EmptyStateContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SearchOff,
            contentDescription = "No results",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No cryptocurrencies found",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Try adjusting your filters",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
