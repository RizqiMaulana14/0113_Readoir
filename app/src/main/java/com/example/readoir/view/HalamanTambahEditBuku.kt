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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.example.readoir.R
import com.example.readoir.modeldata.GoogleBookItem
import com.example.readoir.viewmodel.BookDetailUiState
import com.example.readoir.viewmodel.LibraryViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HalamanTambahEditBuku(
    bookId: Int?,
    libraryViewModel: LibraryViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = bookId != null
    val snackbarHostState = remember { SnackbarHostState() }

    var judul by remember { mutableStateOf("") }
    var penulis by remember { mutableStateOf("") }
    var penerbit by remember { mutableStateOf("") }
    var tahunTerbit by remember { mutableStateOf("") }
    var jumlahHalaman by remember { mutableStateOf("") }
    var bahasa by remember { mutableStateOf("") }
    var statusBaca by remember { mutableStateOf("Want to Read") }
    var coverUrl by remember { mutableStateOf("") }
    var halamanTerakhir by remember { mutableStateOf("0") }
    var selectedCategoryIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var initializedForBookId by remember { mutableStateOf<Int?>(null) }

    var showGoogleDialog by remember { mutableStateOf(false) }

    fun syncStatusFromProgress(lastPageStr: String, totalPagesStr: String) {
        if (statusBaca == "DNF") return
        val total = totalPagesStr.toIntOrNull() ?: return
        if (total <= 0) return
        val last = lastPageStr.toIntOrNull() ?: 0
        statusBaca = when {
            last >= total -> "Completed"
            last > 0 && (statusBaca == "Want to Read" || statusBaca == "Completed") -> "Currently Reading"
            last == 0 && statusBaca == "Completed" -> "Want to Read"
            else -> statusBaca
        }
    }

    LaunchedEffect(bookId) {
        libraryViewModel.loadCategoriesForForm()
        if (bookId != null) {
            libraryViewModel.loadBookDetail(bookId)
        }
    }

    val detailState = libraryViewModel.detailUiState
    LaunchedEffect(detailState, bookId) {
        if (bookId != null &&
            detailState is BookDetailUiState.Success &&
            detailState.book.id_book == bookId &&
            initializedForBookId != bookId
        ) {
            val b = detailState.book
            judul = b.judul
            penulis = b.penulis
            penerbit = b.penerbit.orEmpty()
            tahunTerbit = b.tahun_terbit?.toString().orEmpty()
            jumlahHalaman = b.jumlah_halaman.toString()
            bahasa = b.bahasa.orEmpty()
            statusBaca = b.status_baca
            coverUrl = b.cover_url.orEmpty()
            halamanTerakhir = b.halaman_terakhir.toString()
            selectedCategoryIds = b.categories.map { it.id_category }
            initializedForBookId = bookId
        }
    }

    LaunchedEffect(libraryViewModel.errorMessage) {
        libraryViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            libraryViewModel.clearMessages()
        }
    }

    if (showGoogleDialog) {
        GoogleBooksSearchDialog(
            libraryViewModel = libraryViewModel,
            onDismiss = {
                showGoogleDialog = false
                libraryViewModel.resetGoogleSearch()
            },
            onBookSelected = { selected ->
                judul = selected.judul
                penulis = selected.penulis
                penerbit = selected.penerbit.orEmpty()
                tahunTerbit = selected.tahun_terbit?.toString().orEmpty()
                jumlahHalaman = selected.jumlah_halaman?.toString().orEmpty()
                bahasa = selected.bahasa.orEmpty()
                coverUrl = selected.cover_url.orEmpty()
                showGoogleDialog = false
                libraryViewModel.resetGoogleSearch()
            }
        )
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = stringResource(if (isEditMode) R.string.title_edit_buku else R.string.title_tambah_buku),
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
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            if (!isEditMode) {
                OutlinedButton(
                    onClick = { showGoogleDialog = true },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
                    Text(stringResource(R.string.btn_cari_google_books))
                }
            }

            OutlinedTextField(
                value = judul,
                onValueChange = { judul = it },
                label = { Text(stringResource(R.string.label_judul_buku_req)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = penulis,
                onValueChange = { penulis = it },
                label = { Text(stringResource(R.string.label_penulis_req)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                OutlinedTextField(
                    value = jumlahHalaman,
                    onValueChange = {
                        val cleaned = it.filter(Char::isDigit).take(6)
                        jumlahHalaman = cleaned
                        syncStatusFromProgress(halamanTerakhir, cleaned)
                    },
                    label = { Text(stringResource(R.string.label_jumlah_halaman_req)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tahunTerbit,
                    onValueChange = { tahunTerbit = it.filter(Char::isDigit).take(4) },
                    label = { Text(stringResource(R.string.label_tahun_terbit)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                OutlinedTextField(
                    value = penerbit,
                    onValueChange = { penerbit = it },
                    label = { Text(stringResource(R.string.label_penerbit)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = bahasa,
                    onValueChange = { bahasa = it },
                    label = { Text(stringResource(R.string.label_bahasa)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = halamanTerakhir,
                onValueChange = {
                    val cleaned = it.filter(Char::isDigit).take(6)
                    halamanTerakhir = cleaned
                    syncStatusFromProgress(cleaned, jumlahHalaman)
                },
                label = { Text(stringResource(R.string.label_halaman_terakhir)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = coverUrl,
                onValueChange = { coverUrl = it },
                label = { Text(stringResource(R.string.label_cover_url)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.section_status_membaca),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip))
            ) {
                LibraryViewModel.BOOK_STATUS_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = statusBaca == option,
                        onClick = {
                            statusBaca = option
                            if (option == "Completed") {
                                val total = jumlahHalaman.toIntOrNull()
                                if (total != null && total > 0) {
                                    halamanTerakhir = total.toString()
                                }
                            }
                        },
                        label = { Text(option) }
                    )
                }
            }

            Text(
                text = stringResource(R.string.section_kategori_buku),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (libraryViewModel.availableCategories.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_kategori_form),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip))
                ) {
                    libraryViewModel.availableCategories.forEach { cat ->
                        val isSelected = cat.id_category in selectedCategoryIds
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategoryIds = if (isSelected) {
                                    selectedCategoryIds - cat.id_category
                                } else {
                                    selectedCategoryIds + cat.id_category
                                }
                            },
                            label = { Text(cat.nama_kategori) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            Button(
                onClick = {
                    libraryViewModel.saveBook(
                        bookId = bookId,
                        judul = judul,
                        penulis = penulis,
                        penerbit = penerbit,
                        tahunTerbitText = tahunTerbit,
                        jumlahHalamanText = jumlahHalaman,
                        bahasa = bahasa,
                        statusBaca = statusBaca,
                        coverUrl = coverUrl,
                        halamanTerakhirText = halamanTerakhir,
                        selectedCategoryIds = selectedCategoryIds,
                        onSuccess = onNavigateBack
                    )
                },
                enabled = !libraryViewModel.isSubmitting,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height_large))
            ) {
                if (libraryViewModel.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_large)),
                        strokeWidth = dimensionResource(R.dimen.progress_indicator_stroke_small)
                    )
                } else {
                    Text(
                        text = stringResource(
                            if (isEditMode) R.string.btn_simpan_perubahan else R.string.btn_simpan_buku
                        ),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun GoogleBooksSearchDialog(
    libraryViewModel: LibraryViewModel,
    onDismiss: () -> Unit,
    onBookSelected: (GoogleBookItem) -> Unit
) {
    var query by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_google_books_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = dimensionResource(R.dimen.dialog_list_min_height),
                        max = dimensionResource(R.dimen.dialog_list_max_height)
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(stringResource(R.string.placeholder_google_books)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { libraryViewModel.searchGoogleBooks(query) },
                        enabled = !libraryViewModel.isSearchingGoogle
                    ) {
                        Text(stringResource(R.string.btn_cari))
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

                when {
                    libraryViewModel.isSearchingGoogle -> {
                        LoadingIndicator(
                            modifier = Modifier.height(dimensionResource(R.dimen.dialog_list_min_height))
                        )
                    }
                    libraryViewModel.googleSearchError != null -> {
                        Text(
                            text = libraryViewModel.googleSearchError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    libraryViewModel.hasSearchedGoogle && libraryViewModel.googleSearchResults.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.empty_google_books),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                        ) {
                            items(libraryViewModel.googleSearchResults) { item ->
                                Card(
                                    onClick = { onBookSelected(item) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_medium)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_small_medium)),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BookCoverImage(
                                            coverUrl = item.cover_url,
                                            contentDescription = item.judul,
                                            modifier = Modifier.size(
                                                width = dimensionResource(R.dimen.cover_mini_width),
                                                height = dimensionResource(R.dimen.cover_mini_height)
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small_medium)))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.judul,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.penulis,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val pagesLabel = item.jumlah_halaman?.let {
                                                stringResource(R.string.format_pages_hlm, it)
                                            }
                                            val meta = listOfNotNull(
                                                item.tahun_terbit?.toString(),
                                                pagesLabel
                                            ).joinToString(" • ")
                                            if (meta.isNotEmpty()) {
                                                Text(
                                                    text = meta,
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
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_tutup))
            }
        }
    )
}
