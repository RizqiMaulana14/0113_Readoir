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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.readoir.R
import com.example.readoir.viewmodel.CategoryDetailUiState
import com.example.readoir.viewmodel.CategoryViewModel

@Composable
fun HalamanDetailKategori(
    categoryId: Int,
    categoryViewModel: CategoryViewModel,
    onNavigateBack: () -> Unit,
    onBookClick: (Int) -> Unit
) {
    LaunchedEffect(categoryId) {
        categoryViewModel.loadCategoryDetail(categoryId)
    }

    val title = when (val state = categoryViewModel.detailUiState) {
        is CategoryDetailUiState.Success -> state.detail.nama_kategori
        else -> stringResource(R.string.title_detail_kategori)
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = title,
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_large))
        ) {
            when (val state = categoryViewModel.detailUiState) {
                is CategoryDetailUiState.Loading -> LoadingIndicator()
                is CategoryDetailUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { categoryViewModel.loadCategoryDetail(categoryId) }
                )
                is CategoryDetailUiState.Success -> {
                    val books = state.detail.books
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                    Text(
                        text = stringResource(R.string.category_daftar_buku, books.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))

                    if (books.isEmpty()) {
                        EmptyStateView(message = stringResource(R.string.empty_kategori_books))
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_huge)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                        ) {
                            items(books, key = { it.id_book }) { book ->
                                Card(
                                    onClick = { onBookClick(book.id_book) },
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_small)),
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
                                                width = dimensionResource(R.dimen.cover_cat_width),
                                                height = dimensionResource(R.dimen.cover_cat_height)
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium_large)))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = book.judul,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = book.penulis,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                                            ) {
                                                StatusBadge(status = book.status_baca)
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
                        }
                    }
                }
            }
        }
    }
}
