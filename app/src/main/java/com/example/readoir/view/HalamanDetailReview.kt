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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
            title = "Hapus Ulasan",
            message = "Apakah Anda yakin ingin menghapus ulasan ini?",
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
                title = "Detail Rating & Ulasan",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (reviewViewModel.detailUiState is ReviewDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(reviewId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Ulasan",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Ulasan",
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
                                    if (book.status_baca.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        StatusBadge(status = book.status_baca)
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Skor Penilaian",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${rev.rating} / 10",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberAccent
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                (1..10).forEach { idx ->
                                    Icon(
                                        imageVector = if (idx <= rev.rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                        contentDescription = null,
                                        tint = AmberAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            HorizontalDivider()

                            Text(
                                text = "Ulasan Evaluasi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = rev.ulasan?.takeIf { it.isNotBlank() } ?: "Tidak ada teks ulasan.",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tanggal ulasan: ${rev.tanggal_ulasan}",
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
