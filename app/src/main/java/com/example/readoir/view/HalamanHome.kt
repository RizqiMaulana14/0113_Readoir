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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Halo, ${nama.ifBlank { "Pembaca" }}!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pantau koleksi buku, catat sesi baca, dan simpan kutipan favoritmu di Readoir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                )

                if (summary != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HomeStatPill("Koleksi", "${summary.total_books}")
                        HomeStatPill("Sedang Baca", "${summary.currently_reading_books}")
                        HomeStatPill("Selesai", "${summary.completed_books}")
                        HomeStatPill("Halaman", "${summary.total_pages_read}")
                    }
                }
            }
        }

        if (readingBooks.isNotEmpty()) {
            Text(
                text = "Sedang Dibaca",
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
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BookCoverImage(
                            coverUrl = book.cover_url,
                            contentDescription = book.judul,
                            modifier = Modifier.size(width = 48.dp, height = 68.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.judul,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${book.halaman_terakhir} / ${book.jumlah_halaman} halaman (${book.persentase_progres}%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Akses Cepat Modul",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickMenuCard(
                title = "Perpustakaan",
                subtitle = "Koleksi & Google Books",
                icon = Icons.AutoMirrored.Filled.LibraryBooks,
                onClick = onOpenLibrary,
                modifier = Modifier.weight(1f)
            )
            QuickMenuCard(
                title = "Kategori",
                subtitle = "Genre & klasifikasi",
                icon = Icons.Default.Category,
                onClick = onOpenCategories,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickMenuCard(
                title = "Catat Bacaan",
                subtitle = "Riwayat sesi baca",
                icon = Icons.Default.Timer,
                onClick = onOpenTracker,
                modifier = Modifier.weight(1f)
            )
            QuickMenuCard(
                title = "Jurnal",
                subtitle = "Kutipan & file lokal",
                icon = Icons.Default.Book,
                onClick = onOpenJournal,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickMenuCard(
                title = "Rating & Ulasan",
                subtitle = "Skor 1–10 & evaluasi",
                icon = Icons.Default.Star,
                onClick = onOpenReviews,
                modifier = Modifier.weight(1f)
            )
            QuickMenuCard(
                title = "Statistik",
                subtitle = "Tren & peringkat buku",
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
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
