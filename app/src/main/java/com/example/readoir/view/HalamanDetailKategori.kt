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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
        else -> "Detail Kategori"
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
                .padding(horizontal = 16.dp)
        ) {
            when (val state = categoryViewModel.detailUiState) {
                is CategoryDetailUiState.Loading -> LoadingIndicator()
                is CategoryDetailUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { categoryViewModel.loadCategoryDetail(categoryId) }
                )
                is CategoryDetailUiState.Success -> {
                    val books = state.detail.books
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Daftar Buku (${books.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (books.isEmpty()) {
                        EmptyStateView(message = "Belum ada buku di kategori ini")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(books, key = { it.id_book }) { book ->
                                Card(
                                    onClick = { onBookClick(book.id_book) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BookCoverImage(
                                            coverUrl = book.cover_url,
                                            contentDescription = book.judul,
                                            modifier = Modifier.size(width = 54.dp, height = 78.dp)
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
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
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                StatusBadge(status = book.status_baca)
                                                Text(
                                                    text = "${book.halaman_terakhir}/${book.jumlah_halaman} hlm",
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
