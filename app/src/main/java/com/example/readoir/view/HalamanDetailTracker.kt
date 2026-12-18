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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.readoir.ui.theme.ErrorRed
import com.example.readoir.viewmodel.SessionDetailUiState
import com.example.readoir.viewmodel.TrackerViewModel

@Composable
fun HalamanDetailTracker(
    sessionId: Int,
    trackerViewModel: TrackerViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onOpenBookDetail: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(sessionId) {
        trackerViewModel.loadSessionDetail(sessionId)
    }

    LaunchedEffect(trackerViewModel.feedbackMessage) {
        trackerViewModel.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            trackerViewModel.clearMessages()
        }
    }

    LaunchedEffect(trackerViewModel.errorMessage) {
        trackerViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            trackerViewModel.clearMessages()
        }
    }

    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = "Hapus Riwayat Membaca",
            message = "Apakah Anda yakin ingin menghapus riwayat membaca ini?",
            onConfirm = {
                showDeleteDialog = false
                trackerViewModel.deleteSession(sessionId) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = "Detail Aktivitas Membaca",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (trackerViewModel.detailUiState is SessionDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(sessionId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Aktivitas",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Aktivitas",
                                tint = ErrorRed
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when (val state = trackerViewModel.detailUiState) {
            is SessionDetailUiState.Loading -> LoadingIndicator(modifier = Modifier.padding(innerPadding))
            is SessionDetailUiState.Error -> ErrorView(
                message = state.message,
                onRetry = { trackerViewModel.loadSessionDetail(sessionId) },
                modifier = Modifier.padding(innerPadding)
            )
            is SessionDetailUiState.Success -> {
                val session = state.session
                val book = session.book

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (book != null) {
                        Card(
                            onClick = { onOpenBookDetail(book.id_book) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCoverImage(
                                    coverUrl = book.cover_url,
                                    contentDescription = book.judul,
                                    modifier = Modifier.size(width = 64.dp, height = 92.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = book.judul,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (book.penulis.isNotBlank()) {
                                        Text(
                                            text = book.penulis,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (book.status_baca.isNotBlank()) {
                                            StatusBadge(status = book.status_baca)
                                        }
                                        Text(
                                            text = "${book.halaman_terakhir}/${book.jumlah_halaman} hlm",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Rincian Sesi Bacaan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            HorizontalDivider()
                            TrackerDetailRow("Tanggal Membaca", session.tanggal_membaca)
                            TrackerDetailRow("Halaman Awal", "Halaman ${session.halaman_awal}")
                            TrackerDetailRow("Halaman Akhir", "Halaman ${session.halaman_akhir}")
                            TrackerDetailRow(
                                "Jumlah Halaman Terbaca",
                                "${session.jumlah_halaman_dibaca} halaman",
                                highlight = true
                            )
                            TrackerDetailRow(
                                "Durasi Membaca",
                                session.durasi_menit?.let { "$it menit" } ?: "-"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackerDetailRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
