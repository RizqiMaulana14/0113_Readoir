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
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
                title = if (isEditMode) "Edit Rating & Ulasan" else "Tambah Rating & Ulasan",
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isEditMode) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Buku yang Diulas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = selectedBookTitle.ifBlank { "Memuat buku..." },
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
                        label = { Text("Pilih Buku (Belum Diulas) *") },
                        placeholder = {
                            Text(
                                if (reviewViewModel.isLoadingUnreviewed) {
                                    "Memuat daftar buku..."
                                } else {
                                    "Pilih buku..."
                                }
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
                                text = { Text("Semua buku di koleksi sudah memiliki ulasan (atau koleksi masih kosong)") },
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
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Skor Rating (1–10) *",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$rating / 10",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AmberAccent
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                label = { Text("Ulasan Evaluasi Bacaan (Opsional)") },
                placeholder = { Text("Tuliskan kesan, kelebihan, atau evaluasi pribadimu...") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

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
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (reviewViewModel.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Simpan Perubahan" else "Simpan",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
