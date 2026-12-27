package com.example.readoir.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.readoir.repositori.LocalFileHelper
import com.example.readoir.ui.theme.ErrorRed
import com.example.readoir.viewmodel.JournalDetailUiState
import com.example.readoir.viewmodel.JournalViewModel

@Composable
fun HalamanDetailJournal(
    journalId: Int,
    journalViewModel: JournalViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onOpenBookDetail: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(journalId) {
        journalViewModel.loadJournalDetail(journalId)
    }

    LaunchedEffect(journalViewModel.feedbackMessage) {
        journalViewModel.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            journalViewModel.clearMessages()
        }
    }

    LaunchedEffect(journalViewModel.errorMessage) {
        journalViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            journalViewModel.clearMessages()
        }
    }

    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = "Hapus Jurnal",
            message = "Apakah Anda yakin ingin menghapus jurnal ini?",
            onConfirm = {
                showDeleteDialog = false
                journalViewModel.deleteJournal(journalId) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = "Detail Jurnal Membaca",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (journalViewModel.detailUiState is JournalDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(journalId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Jurnal",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Jurnal",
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
        when (val state = journalViewModel.detailUiState) {
            is JournalDetailUiState.Loading -> LoadingIndicator(modifier = Modifier.padding(innerPadding))
            is JournalDetailUiState.Error -> ErrorView(
                message = state.message,
                onRetry = { journalViewModel.loadJournalDetail(journalId) },
                modifier = Modifier.padding(innerPadding)
            )
            is JournalDetailUiState.Success -> {
                val journal = state.journal
                val book = journal.book
                val attachmentInfo = remember(journal.file_path) {
                    LocalFileHelper.getAttachmentInfo(journal.file_path)
                }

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
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCoverImage(
                                    coverUrl = book.cover_url,
                                    contentDescription = book.judul,
                                    modifier = Modifier.size(width = 52.dp, height = 76.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = book.judul,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (book.penulis.isNotBlank()) {
                                        Text(
                                            text = book.penulis,
                                            style = MaterialTheme.typography.bodySmall,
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
                                text = journal.judul_jurnal,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Dibuat pada ${journal.tanggal_dibuat}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider()
                            Text(
                                text = journal.isi_catatan,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    if (!journal.kutipan.isNullOrBlank() || journal.halaman_kutipan != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FormatQuote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Kutipan Penting" +
                                            (journal.halaman_kutipan?.let { " • Halaman $it" } ?: ""),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                if (!journal.kutipan.isNullOrBlank()) {
                                    Text(
                                        text = "\"${journal.kutipan}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    if (attachmentInfo != null) {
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
                                    text = "Lampiran Penyimpanan Lokal",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider()

                                when {
                                    !attachmentInfo.exists -> {
                                        Text(
                                            text = "File lokal (${attachmentInfo.fileName}) tidak ditemukan di perangkat ini.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    attachmentInfo.isImage -> {
                                        SubcomposeAsyncImage(
                                            model = attachmentInfo.file,
                                            contentDescription = attachmentInfo.fileName,
                                            contentScale = ContentScale.FillWidth,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 320.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Text(
                                            text = "${attachmentInfo.fileName} (${attachmentInfo.sizeKb} KB)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    else -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.InsertDriveFile,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = attachmentInfo.fileName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "${attachmentInfo.sizeKb} KB • Tersimpan di filesDir aplikasi",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (attachmentInfo.isTextFile) {
                                            val previewText = remember(attachmentInfo.file) {
                                                LocalFileHelper.readTextPreview(attachmentInfo.file)
                                            }
                                            if (!previewText.isNullOrBlank()) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = previewText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        modifier = Modifier.padding(12.dp)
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
        }
    }
}
