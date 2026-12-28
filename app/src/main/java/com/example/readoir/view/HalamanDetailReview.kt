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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import com.example.readoir.ui.theme.AmberAccent
import com.example.readoir.ui.theme.ErrorRed
import com.example.readoir.viewmodel.ReviewDetailUiState
import com.example.readoir.viewmodel.ReviewViewModel

@Composable
fun HalamanDetailReview(
    reviewId: Int,
    reviewViewModel: ReviewViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onOpenBookDetail: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(reviewId) {
        reviewViewModel.loadReviewDetail(reviewId)
    }

    LaunchedEffect(reviewViewModel.feedbackMessage) {
        reviewViewModel.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            reviewViewModel.clearMessages()
        }
    }

    LaunchedEffect(reviewViewModel.errorMessage) {
        reviewViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            reviewViewModel.clearMessages()
        }
    }

    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.dialog_hapus_review_title),
            message = stringResource(R.string.dialog_hapus_review_message),
            onConfirm = {
                showDeleteDialog = false
                reviewViewModel.deleteReview(reviewId) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = stringResource(R.string.title_detail_review),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (reviewViewModel.detailUiState is ReviewDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(reviewId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.cd_edit_review),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_hapus_review),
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
        when (val state = reviewViewModel.detailUiState) {
            is ReviewDetailUiState.Loading -> LoadingIndicator(modifier = Modifier.padding(innerPadding))
            is ReviewDetailUiState.Error -> ErrorView(
                message = state.message,
                onRetry = { reviewViewModel.loadReviewDetail(reviewId) },
                modifier = Modifier.padding(innerPadding)
            )
            is ReviewDetailUiState.Success -> {
                val rev = state.review
                val book = rev.book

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
                                    if (book.status_baca.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))
                                        StatusBadge(status = book.status_baca)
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.review_section_skor),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(R.string.format_rating_spaced, rev.rating),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberAccent
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_tiny))) {
                                (1..10).forEach { idx ->
                                    Icon(
                                        imageVector = if (idx <= rev.rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                        contentDescription = null,
                                        tint = AmberAccent,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_large))
                                    )
                                }
                            }

                            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

                            Text(
                                text = stringResource(R.string.review_section_ulasan),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = rev.ulasan?.takeIf { it.isNotBlank() }
                                    ?: stringResource(R.string.review_no_text_full),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                            Text(
                                text = stringResource(R.string.review_date_label, rev.tanggal_ulasan),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
