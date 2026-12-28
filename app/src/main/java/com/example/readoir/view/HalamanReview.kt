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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.readoir.R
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
                title = stringResource(R.string.title_review),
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
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_tambah_review))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_large))
        ) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            AppSearchBar(
                query = reviewViewModel.searchQuery,
                onQueryChange = { reviewViewModel.onSearchQueryChange(it) },
                placeholder = stringResource(R.string.search_review_placeholder)
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

            when (val state = reviewViewModel.listUiState) {
                is ReviewListUiState.Loading -> LoadingIndicator()
                is ReviewListUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { reviewViewModel.loadReviews() }
                )
                is ReviewListUiState.Success -> {
                    if (state.reviews.isEmpty()) {
                        val emptyMsg = stringResource(
                            if (reviewViewModel.searchQuery.isNotBlank()) R.string.empty_review_search
                            else R.string.empty_review_list
                        )
                        EmptyStateView(message = emptyMsg)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_fab_bottom)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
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
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_small)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium_large)),
            verticalAlignment = Alignment.Top
        ) {
            BookCoverImage(
                coverUrl = review.book?.cover_url,
                contentDescription = review.book?.judul ?: stringResource(R.string.book_fallback_label),
                modifier = Modifier.size(
                    width = dimensionResource(R.dimen.cover_review_width),
                    height = dimensionResource(R.dimen.cover_review_height)
                )
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium_large)))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = review.book?.judul ?: stringResource(R.string.book_fallback_id, review.id_book),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_medium_small))
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.padding_small),
                                vertical = dimensionResource(R.dimen.padding_extra_small)
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_small))
                            )
                            Text(
                                text = stringResource(R.string.format_rating_compact, review.rating),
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

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))

                Text(
                    text = review.ulasan?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.review_no_text_short),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                Text(
                    text = review.tanggal_ulasan,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
