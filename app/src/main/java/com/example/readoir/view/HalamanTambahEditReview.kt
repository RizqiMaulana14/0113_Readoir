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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.readoir.viewmodel.ReviewDetailUiState
import com.example.readoir.viewmodel.ReviewViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanTambahEditReview(
    reviewId: Int?,
    preselectedBookId: Int? = null,
    reviewViewModel: ReviewViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = reviewId != null
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedBookId by remember { mutableStateOf(preselectedBookId?.takeIf { it > 0 }) }
    var rating by remember { mutableIntStateOf(8) }
    var ulasan by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var initializedReviewId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(reviewId) {
        if (reviewId == null) {
            reviewViewModel.loadUnreviewedBooks()
        } else {
            reviewViewModel.loadReviewDetail(reviewId)
        }
    }

    val detailState = reviewViewModel.detailUiState
    LaunchedEffect(detailState, reviewId) {
        if (reviewId != null &&
            detailState is ReviewDetailUiState.Success &&
            detailState.review.id_review == reviewId &&
            initializedReviewId != reviewId
        ) {
            val rev = detailState.review
            selectedBookId = rev.id_book
            rating = rev.rating
            ulasan = rev.ulasan.orEmpty()
            initializedReviewId = reviewId
        }
    }

    LaunchedEffect(reviewViewModel.errorMessage) {
        reviewViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            reviewViewModel.clearMessages()
        }
    }

    val selectedBookTitle = if (isEditMode) {
        (detailState as? ReviewDetailUiState.Success)?.review?.book?.judul ?: ""
    } else {
        reviewViewModel.unreviewedBooks.firstOrNull { it.id_book == selectedBookId }?.judul ?: ""
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = stringResource(if (isEditMode) R.string.title_edit_review else R.string.title_tambah_review),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
        ) {
            if (isEditMode) {
                Card(
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium_large))) {
                        Text(
                            text = stringResource(R.string.review_book_header),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = selectedBookTitle.ifBlank { stringResource(R.string.review_loading_book) },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedBookTitle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.label_pilih_buku_unreviewed_req)) },
                        placeholder = {
                            Text(
                                stringResource(
                                    if (reviewViewModel.isLoadingUnreviewed) R.string.placeholder_memuat_buku
                                    else R.string.placeholder_pilih_buku_short
                                )
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        if (reviewViewModel.unreviewedBooks.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.empty_unreviewed_books)) },
                                onClick = { dropdownExpanded = false }
                            )
                        } else {
                            reviewViewModel.unreviewedBooks.forEach { book ->
                                DropdownMenuItem(
                                    text = { Text("${book.judul} — ${book.penulis}") },
                                    onClick = {
                                        selectedBookId = book.id_book
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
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
                            text = stringResource(R.string.label_skor_rating_req),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_medium))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_extra_small)))
                            Text(
                                text = stringResource(R.string.format_rating_spaced, rating),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip))
                    ) {
                        (1..10).forEach { score ->
                            FilterChip(
                                selected = rating == score,
                                onClick = { rating = score },
                                label = { Text(score.toString(), fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = ulasan,
                onValueChange = { ulasan = it },
                label = { Text(stringResource(R.string.label_ulasan_opt)) },
                placeholder = { Text(stringResource(R.string.placeholder_ulasan)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            Button(
                onClick = {
                    reviewViewModel.saveReview(
                        reviewId = reviewId,
                        selectedBookId = selectedBookId,
                        rating = rating,
                        ulasanText = ulasan,
                        onSuccess = onNavigateBack
                    )
                },
                enabled = !reviewViewModel.isSubmitting,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height_large))
            ) {
                if (reviewViewModel.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_large)),
                        strokeWidth = dimensionResource(R.dimen.progress_indicator_stroke_small)
                    )
                } else {
                    Text(
                        text = stringResource(if (isEditMode) R.string.btn_simpan_perubahan else R.string.btn_simpan),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
