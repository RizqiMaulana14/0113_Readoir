package com.example.readoir.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import coil.compose.SubcomposeAsyncImage
import com.example.readoir.R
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
            title = stringResource(R.string.dialog_hapus_journal_title),
            message = stringResource(R.string.dialog_hapus_journal_message),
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
                title = stringResource(R.string.title_detail_journal),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (journalViewModel.detailUiState is JournalDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(journalId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.cd_edit_journal),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_hapus_journal),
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
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium_large)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCoverImage(
                                    coverUrl = book.cover_url,
                                    contentDescription = book.judul,
                                    modifier = Modifier.size(
                                        width = dimensionResource(R.dimen.cover_small_width),
                                        height = dimensionResource(R.dimen.cover_small_height)
                                    )
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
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
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                        ) {
                            Text(
                                text = journal.judul_jurnal,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.journal_created_on, journal.tanggal_dibuat),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                            Text(
                                text = journal.isi_catatan,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    if (!journal.kutipan.isNullOrBlank() || journal.halaman_kutipan != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FormatQuote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = journal.halaman_kutipan?.let {
                                            stringResource(R.string.journal_section_kutipan_halaman, it)
                                        } ?: stringResource(R.string.journal_section_kutipan),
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
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                            ) {
                                Text(
                                    text = stringResource(R.string.journal_section_lampiran),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

                                when {
                                    !attachmentInfo.exists -> {
                                        Text(
                                            text = stringResource(
                                                R.string.journal_attachment_missing,
                                                attachmentInfo.fileName
                                            ),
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
                                                .heightIn(max = dimensionResource(R.dimen.attachment_detail_max_height))
                                                .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_large)))
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.journal_attachment_image_meta,
                                                attachmentInfo.fileName,
                                                attachmentInfo.sizeKb
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    else -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.InsertDriveFile,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(dimensionResource(R.dimen.icon_extra_large))
                                            )
                                            Column {
                                                Text(
                                                    text = attachmentInfo.fileName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.journal_attachment_file_meta,
                                                        attachmentInfo.sizeKb
                                                    ),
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
                                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_medium_small)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = previewText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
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
