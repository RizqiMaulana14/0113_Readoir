package com.example.readoir.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.readoir.modeldata.ReviewItem
import com.example.readoir.ui.theme.AmberAccent
import com.example.readoir.viewmodel.ReviewListUiState
import com.example.readoir.viewmodel.ReviewViewModel

@Composable
fun HalamanReview(
    reviewViewModel: ReviewViewModel,
    onNavigateBack: () -> Unit,
    onReviewClick: (Int) -> Unit,
    onAddReviewClick: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        reviewViewModel.loadReviews()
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

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = "Rating & Ulasan",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddReviewClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Ulasan")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            AppSearchBar(
                query = reviewViewModel.searchQuery,
                onQueryChange = { reviewViewModel.onSearchQueryChange(it) },
                placeholder = "Cari judul buku atau isi ulasan..."
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (val state = reviewViewModel.listUiState) {
                is ReviewListUiState.Loading -> LoadingIndicator()
                is ReviewListUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { reviewViewModel.loadReviews() }
                )
                is ReviewListUiState.Success -> {
                    if (state.reviews.isEmpty()) {
                        val emptyMsg = if (reviewViewModel.searchQuery.isNotBlank()) {
                            "Ulasan tidak ditemukan"
                        } else {
                            "Belum ada rating dan ulasan"
                        }
                        EmptyStateView(message = emptyMsg)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.reviews, key = { it.id_review }) { item ->
                                ReviewCard(
                                    review = item,
                                    onClick = { onReviewClick(item.id_review) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(
    review: ReviewItem,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            BookCoverImage(
                coverUrl = review.book?.cover_url,
                contentDescription = review.book?.judul ?: "Buku",
                modifier = Modifier.size(width = 56.dp, height = 82.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = review.book?.judul ?: "Buku #${review.id_book}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${review.rating}/10",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                if (!review.book?.penulis.isNullOrBlank()) {
                    Text(
                        text = review.book?.penulis.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = review.ulasan?.takeIf { it.isNotBlank() } ?: "Tanpa teks ulasan",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = review.tanggal_ulasan,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
