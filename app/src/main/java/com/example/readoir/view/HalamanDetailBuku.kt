package com.example.readoir.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.readoir.R
import com.example.readoir.ui.theme.AmberAccent
import com.example.readoir.ui.theme.ErrorRed
import com.example.readoir.viewmodel.BookDetailUiState
import com.example.readoir.viewmodel.LibraryViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HalamanDetailBuku(
    bookId: Int,
    libraryViewModel: LibraryViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onAddReviewClick: (Int) -> Unit = {},
    onOpenReviewDetail: (Int) -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(bookId) {
        libraryViewModel.loadBookDetail(bookId)
    }

    LaunchedEffect(libraryViewModel.feedbackMessage) {
        libraryViewModel.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            libraryViewModel.clearMessages()
        }
    }

    LaunchedEffect(libraryViewModel.errorMessage) {
        libraryViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            libraryViewModel.clearMessages()
        }
    }

    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.dialog_hapus_buku_title),
            message = stringResource(R.string.dialog_hapus_buku_message),
            onConfirm = {
                showDeleteDialog = false
                libraryViewModel.deleteBook(bookId) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = stringResource(R.string.title_detail_buku),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (libraryViewModel.detailUiState is BookDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(bookId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.cd_edit_buku),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_hapus_buku),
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
        when (val state = libraryViewModel.detailUiState) {
            is BookDetailUiState.Loading -> LoadingIndicator(modifier = Modifier.padding(innerPadding))
            is BookDetailUiState.Error -> ErrorView(
                message = state.message,
                onRetry = { libraryViewModel.loadBookDetail(bookId) },
                modifier = Modifier.padding(innerPadding)
            )
            is BookDetailUiState.Success -> {
                val book = state.book
                val progressFraction = if (book.jumlah_halaman > 0) {
                    (book.halaman_terakhir.toFloat() / book.jumlah_halaman.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val strip = stringResource(R.string.strip_placeholder)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.padding_large)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
                ) {
                    Card(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_medium)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                            verticalAlignment = Alignment.Top
                        ) {
                            BookCoverImage(
                                coverUrl = book.cover_url,
                                contentDescription = book.judul,
                                modifier = Modifier.size(
                                    width = dimensionResource(R.dimen.cover_large_width),
                                    height = dimensionResource(R.dimen.cover_large_height)
                                )
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_large)))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = book.judul,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                                Text(
                                    text = book.penulis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))
                                StatusBadge(status = book.status_baca)

                                if (!book.tanggal_selesai.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                                    Text(
                                        text = stringResource(R.string.book_selesai_tanggal, book.tanggal_selesai),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.book_section_progres),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(
                                        R.string.book_progres_detail,
                                        book.persentase_progres,
                                        book.halaman_terakhir,
                                        book.jumlah_halaman
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.progress_bar_height_large))
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_extra_small)))
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                        ) {
                            Text(
                                text = stringResource(R.string.book_section_informasi),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))
                            MetadataRow(stringResource(R.string.label_penerbit), book.penerbit ?: strip)
                            MetadataRow(stringResource(R.string.label_tahun_terbit), book.tahun_terbit?.toString() ?: strip)
                            MetadataRow(
                                stringResource(R.string.label_jumlah_halaman),
                                stringResource(R.string.format_pages_total, book.jumlah_halaman)
                            )
                            MetadataRow(stringResource(R.string.label_bahasa), book.bahasa ?: strip)

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                            Text(
                                text = stringResource(R.string.label_kategori),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (book.categories.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.empty_book_categories),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip))
                                ) {
                                    book.categories.forEach { cat ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_medium_small))
                                        ) {
                                            Text(
                                                text = cat.nama_kategori,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(
                                                    horizontal = dimensionResource(R.dimen.padding_small_medium),
                                                    vertical = dimensionResource(R.dimen.padding_extra_small)
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val rev = book.review
                    if (rev != null) {
                        Card(
                            onClick = { onOpenReviewDetail(rev.id_review) },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = AmberAccent
                                    )
                                    Text(
                                        text = stringResource(R.string.book_review_score, rev.rating),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (!rev.ulasan.isNullOrBlank()) {
                                    Text(
                                        text = rev.ulasan,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.book_review_date_hint, rev.tanggal_ulasan),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onAddReviewClick(book.id_book) },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberAccent
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
                            Text(stringResource(R.string.btn_beri_ulasan))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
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
            fontWeight = FontWeight.Medium
        )
    }
}
