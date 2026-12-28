package com.example.readoir.view

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.readoir.R
import com.example.readoir.viewmodel.AuthViewModel
import com.example.readoir.viewmodel.StatisticsViewModel

@Composable
fun HalamanHome(
    authViewModel: AuthViewModel,
    statisticsViewModel: StatisticsViewModel,
    onOpenLibrary: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenTracker: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenBookDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val nama by authViewModel.userNama.collectAsState()
    val summary = statisticsViewModel.homeSummary?.summary
    val readingBooks = statisticsViewModel.currentlyReadingBooks

    LaunchedEffect(Unit) {
        statisticsViewModel.loadHomeDashboard()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_extra_large))) {
                Text(
                    text = stringResource(
                        R.string.home_greeting,
                        nama.ifBlank { stringResource(R.string.home_default_reader) }
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                )

                if (summary != null) {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_large)))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HomeStatPill(stringResource(R.string.home_stat_koleksi), "${summary.total_books}")
                        HomeStatPill(stringResource(R.string.home_stat_sedang_baca), "${summary.currently_reading_books}")
                        HomeStatPill(stringResource(R.string.home_stat_selesai), "${summary.completed_books}")
                        HomeStatPill(stringResource(R.string.home_stat_halaman), "${summary.total_pages_read}")
                    }
                }
            }
        }

        if (readingBooks.isNotEmpty()) {
            Text(
                text = stringResource(R.string.home_section_sedang_dibaca),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            readingBooks.take(3).forEach { book ->
                val progress = if (book.jumlah_halaman > 0) {
                    (book.halaman_terakhir.toFloat() / book.jumlah_halaman.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                Card(
                    onClick = { onOpenBookDetail(book.id_book) },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_small)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BookCoverImage(
                            coverUrl = book.cover_url,
                            contentDescription = book.judul,
                            modifier = Modifier.size(
                                width = dimensionResource(R.dimen.cover_home_width),
                                height = dimensionResource(R.dimen.cover_home_height)
                            )
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.judul,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(
                                    R.string.home_book_progress,
                                    book.halaman_terakhir,
                                    book.jumlah_halaman,
                                    book.persentase_progres
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.progress_bar_height_small))
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_extra_small)))
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.home_section_akses_cepat),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            QuickMenuCard(
                title = stringResource(R.string.home_menu_perpustakaan_title),
                subtitle = stringResource(R.string.home_menu_perpustakaan_subtitle),
                icon = Icons.AutoMirrored.Filled.LibraryBooks,
                onClick = onOpenLibrary,
                modifier = Modifier.weight(1f)
            )
            QuickMenuCard(
                title = stringResource(R.string.home_menu_kategori_title),
                subtitle = stringResource(R.string.home_menu_kategori_subtitle),
                icon = Icons.Default.Category,
                onClick = onOpenCategories,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            QuickMenuCard(
                title = stringResource(R.string.home_menu_tracker_title),
                subtitle = stringResource(R.string.home_menu_tracker_subtitle),
                icon = Icons.Default.Timer,
                onClick = onOpenTracker,
                modifier = Modifier.weight(1f)
            )
            QuickMenuCard(
                title = stringResource(R.string.home_menu_jurnal_title),
                subtitle = stringResource(R.string.home_menu_jurnal_subtitle),
                icon = Icons.Default.Book,
                onClick = onOpenJournal,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            QuickMenuCard(
                title = stringResource(R.string.home_menu_review_title),
                subtitle = stringResource(R.string.home_menu_review_subtitle),
                icon = Icons.Default.Star,
                onClick = onOpenReviews,
                modifier = Modifier.weight(1f)
            )
            QuickMenuCard(
                title = stringResource(R.string.home_menu_statistik_title),
                subtitle = stringResource(R.string.home_menu_statistik_subtitle),
                icon = Icons.Default.BarChart,
                onClick = onOpenStatistics,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HomeStatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun QuickMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_tiny)))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
