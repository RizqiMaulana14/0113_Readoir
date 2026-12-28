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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.readoir.R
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
            title = stringResource(R.string.dialog_hapus_tracker_title),
            message = stringResource(R.string.dialog_hapus_tracker_message),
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
                title = stringResource(R.string.title_detail_tracker),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (trackerViewModel.detailUiState is SessionDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(sessionId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.cd_edit_tracker),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_hapus_tracker),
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
                        .padding(dimensionResource(R.dimen.padding_large)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
                ) {
                    if (book != null) {
                        Card(
                            onClick = { onOpenBookDetail(book.id_book) },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_medium)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCoverImage(
                                    coverUrl = book.cover_url,
                                    contentDescription = book.judul,
                                    modifier = Modifier.size(
                                        width = dimensionResource(R.dimen.cover_medium_width),
                                        height = dimensionResource(R.dimen.cover_medium_height)
                                    )
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium_large)))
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
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                                    ) {
                                        if (book.status_baca.isNotBlank()) {
                                            StatusBadge(status = book.status_baca)
                                        }
                                        Text(
                                            text = stringResource(
                                                R.string.format_pages_compact,
                                                book.halaman_terakhir,
                                                book.jumlah_halaman
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                text = stringResource(R.string.tracker_section_rincian),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                            TrackerDetailRow(stringResource(R.string.label_tanggal_membaca), session.tanggal_membaca)
                            TrackerDetailRow(
                                stringResource(R.string.label_halaman_awal),
                                stringResource(R.string.format_halaman_nomor, session.halaman_awal)
                            )
                            TrackerDetailRow(
                                stringResource(R.string.label_halaman_akhir),
                                stringResource(R.string.format_halaman_nomor, session.halaman_akhir)
                            )
                            TrackerDetailRow(
                                stringResource(R.string.label_jumlah_halaman_terbaca),
                                stringResource(R.string.format_pages_total, session.jumlah_halaman_dibaca),
                                highlight = true
                            )
                            TrackerDetailRow(
                                stringResource(R.string.label_durasi_membaca),
                                session.durasi_menit?.let { stringResource(R.string.format_durasi_full, it) }
                                    ?: stringResource(R.string.strip_placeholder)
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
