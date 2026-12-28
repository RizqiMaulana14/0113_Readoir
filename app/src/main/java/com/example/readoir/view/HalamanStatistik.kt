package com.example.readoir.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.readoir.R
import com.example.readoir.modeldata.MonthlyTrendItem
import com.example.readoir.modeldata.TopRatedBookItem
import com.example.readoir.ui.theme.AmberAccent
import com.example.readoir.viewmodel.StatisticsUiState
import com.example.readoir.viewmodel.StatisticsViewModel

@Composable
fun HalamanStatistik(
    statisticsViewModel: StatisticsViewModel,
    onNavigateBack: () -> Unit,
    onOpenBookDetail: (Int) -> Unit
) {
    LaunchedEffect(Unit) {
        statisticsViewModel.loadStatistics()
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = stringResource(R.string.title_statistik),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_large))
        ) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                StatisticsViewModel.PERIOD_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = statisticsViewModel.selectedPeriod == option.code,
                        onClick = { statisticsViewModel.onPeriodSelected(option.code) },
                        label = { Text(option.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))

            when (val state = statisticsViewModel.uiState) {
                is StatisticsUiState.Loading -> LoadingIndicator()
                is StatisticsUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { statisticsViewModel.loadStatistics() }
                )
                is StatisticsUiState.Success -> {
                    val data = state.data
                    val summary = data.summary

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = dimensionResource(R.dimen.padding_huge)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
                    ) {
                        if (!data.has_activity) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.stat_empty_activity),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                        ) {
                            MetricCard(
                                label = stringResource(R.string.stat_card_buku_selesai),
                                value = summary.completed_books.toString(),
                                subLabel = stringResource(R.string.stat_sub_completed),
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                label = stringResource(R.string.stat_card_sedang_dibaca),
                                value = summary.currently_reading_books.toString(),
                                subLabel = stringResource(R.string.stat_sub_currently_reading),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                        ) {
                            MetricCard(
                                label = stringResource(R.string.stat_card_total_halaman),
                                value = summary.total_pages_read.toString(),
                                subLabel = stringResource(R.string.stat_sub_sesi_baca, summary.total_sessions),
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                label = stringResource(R.string.stat_card_rata_halaman),
                                value = "${summary.avg_pages_per_day}",
                                subLabel = stringResource(R.string.stat_sub_halaman_per_hari),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Card(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                            ) {
                                Text(
                                    text = stringResource(R.string.stat_section_tren_bulanan),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                                if (data.monthly_trend.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.stat_empty_tren),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    MonthlyBarChart(items = data.monthly_trend)
                                }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                            ) {
                                Text(
                                    text = stringResource(R.string.stat_section_distribusi_kategori),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                                if (data.category_distribution.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.stat_empty_kategori),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    data.category_distribution.forEach { cat ->
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = cat.nama_kategori,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.stat_kategori_count,
                                                        cat.jumlah_buku,
                                                        cat.persentase
                                                    ),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { (cat.persentase / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(dimensionResource(R.dimen.progress_bar_height_medium))
                                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_extra_small)))
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                            ) {
                                Text(
                                    text = stringResource(R.string.stat_section_top_rated),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                                if (data.top_rated_books.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.stat_empty_top_rated),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    data.top_rated_books.forEach { item ->
                                        TopRatedBookRow(
                                            item = item,
                                            onClick = { onOpenBookDetail(item.id_book) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    subLabel: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_small)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium_large))) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_tiny)))
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonthlyBarChart(items: List<MonthlyTrendItem>) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxPages = (items.maxOfOrNull { it.total_pages } ?: 1).coerceAtLeast(1)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium_large)),
        verticalAlignment = Alignment.Bottom
    ) {
        items.forEach { monthItem ->
            val ratio = (monthItem.total_pages.toFloat() / maxPages.toFloat()).coerceIn(0f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(dimensionResource(R.dimen.chart_column_width))
            ) {
                Text(
                    text = "${monthItem.total_pages}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                Box(
                    modifier = Modifier
                        .width(dimensionResource(R.dimen.chart_bar_width))
                        .height(dimensionResource(R.dimen.chart_bar_height))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        val barHeight = (size.height * ratio).coerceAtLeast(if (monthItem.total_pages > 0) 10f else 0f)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(0f, size.height - barHeight),
                            size = Size(size.width, barHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))
                Text(
                    text = monthItem.label,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TopRatedBookRow(
    item: TopRatedBookItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_small_medium)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverImage(
                coverUrl = item.cover_url,
                contentDescription = item.judul,
                modifier = Modifier.size(
                    width = dimensionResource(R.dimen.cover_mini_width),
                    height = dimensionResource(R.dimen.cover_mini_height)
                )
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.judul,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.penulis.isNotBlank()) {
                    Text(
                        text = item.penulis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = AmberAccent,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_small))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_extra_small)))
                Text(
                    text = stringResource(R.string.format_rating_compact, item.rating),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AmberAccent
                )
            }
        }
    }
}
