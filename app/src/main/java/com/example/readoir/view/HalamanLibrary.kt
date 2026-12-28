package com.example.readoir.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.readoir.R
import com.example.readoir.modeldata.BookItem
import com.example.readoir.viewmodel.BookListUiState
import com.example.readoir.viewmodel.LibraryViewModel

@Composable
fun HalamanLibrary(
    libraryViewModel: LibraryViewModel,
    onBookClick: (Int) -> Unit,
    onAddBookClick: () -> Unit,
    onOpenCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        libraryViewModel.loadBooks()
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

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddBookClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_tambah_buku))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_large))
        ) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                AppSearchBar(
                    query = libraryViewModel.searchQuery,
                    onQueryChange = { libraryViewModel.onSearchQueryChange(it) },
                    placeholder = stringResource(R.string.search_buku_placeholder),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onOpenCategories,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                    contentPadding = PaddingValues(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.padding_medium_large)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = stringResource(R.string.btn_kategori),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_small))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_chip)))
                    Text(stringResource(R.string.btn_kategori))
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                LibraryViewModel.BOOK_STATUS_FILTERS.forEach { status ->
                    FilterChip(
                        selected = libraryViewModel.selectedStatus == status,
                        onClick = { libraryViewModel.onStatusFilterChange(status) },
                        label = { Text(status) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))

            when (val state = libraryViewModel.listUiState) {
                is BookListUiState.Loading -> LoadingIndicator()
                is BookListUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { libraryViewModel.loadBooks() }
                )
                is BookListUiState.Success -> {
                    if (state.books.isEmpty()) {
                        val emptyMsg = stringResource(
                            if (libraryViewModel.searchQuery.isNotBlank()) R.string.empty_buku_search
                            else R.string.empty_buku_list
                        )
                        EmptyStateView(message = emptyMsg)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_fab_bottom)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                        ) {
                            items(state.books, key = { it.id_book }) { book ->
                                BookItemCard(
                                    book = book,
                                    onClick = { onBookClick(book.id_book) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookItemCard(
    book: BookItem,
    onClick: () -> Unit
) {
    val progressFraction = if (book.jumlah_halaman > 0) {
        (book.halaman_terakhir.toFloat() / book.jumlah_halaman.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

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
                coverUrl = book.cover_url,
                contentDescription = book.judul,
                modifier = Modifier.size(
                    width = dimensionResource(R.dimen.cover_medium_width),
                    height = dimensionResource(R.dimen.cover_library_height)
                )
            )

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium_large)))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_tiny)))
                Text(
                    text = book.penulis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    StatusBadge(status = book.status_baca)
                    Text(
                        text = stringResource(
                            R.string.format_pages_short,
                            book.halaman_terakhir,
                            book.jumlah_halaman
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.progress_bar_height_small))
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_extra_small)))
                )

                if (book.categories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
                    ) {
                        book.categories.forEach { cat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_small))
                            ) {
                                Text(
                                    text = cat.nama_kategori,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        horizontal = dimensionResource(R.dimen.padding_small),
                                        vertical = dimensionResource(R.dimen.padding_extra_small)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
