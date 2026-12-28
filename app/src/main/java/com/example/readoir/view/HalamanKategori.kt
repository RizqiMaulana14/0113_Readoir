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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.readoir.R
import com.example.readoir.modeldata.CategoryItem
import com.example.readoir.ui.theme.ErrorRed
import com.example.readoir.viewmodel.CategoryListUiState
import com.example.readoir.viewmodel.CategoryViewModel

@Composable
fun HalamanKategori(
    categoryViewModel: CategoryViewModel,
    onNavigateBack: () -> Unit,
    onCategoryClick: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryItem?>(null) }

    LaunchedEffect(Unit) {
        categoryViewModel.loadCategories()
    }

    LaunchedEffect(categoryViewModel.feedbackMessage) {
        categoryViewModel.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            categoryViewModel.clearMessages()
        }
    }

    LaunchedEffect(categoryViewModel.errorMessage) {
        categoryViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            categoryViewModel.clearMessages()
        }
    }

    if (showFormDialog) {
        CategoryFormDialog(
            initialName = editingCategory?.nama_kategori.orEmpty(),
            isEdit = editingCategory != null,
            isSubmitting = categoryViewModel.isSubmitting,
            onDismiss = {
                showFormDialog = false
                editingCategory = null
            },
            onSave = { name ->
                val target = editingCategory
                if (target == null) {
                    categoryViewModel.createCategory(name) {
                        showFormDialog = false
                    }
                } else {
                    categoryViewModel.updateCategory(target.id_category, name) {
                        showFormDialog = false
                        editingCategory = null
                    }
                }
            }
        )
    }

    deletingCategory?.let { target ->
        ConfirmActionDialog(
            title = stringResource(R.string.dialog_hapus_kategori_title),
            message = stringResource(R.string.dialog_hapus_kategori_message, target.nama_kategori),
            onConfirm = {
                categoryViewModel.deleteCategory(target.id_category)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = stringResource(R.string.title_kategori),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCategory = null
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_tambah_kategori))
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
                query = categoryViewModel.searchQuery,
                onQueryChange = { categoryViewModel.onSearchQueryChange(it) },
                placeholder = stringResource(R.string.search_kategori_placeholder)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

            when (val state = categoryViewModel.listUiState) {
                is CategoryListUiState.Loading -> LoadingIndicator()
                is CategoryListUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { categoryViewModel.loadCategories() }
                )
                is CategoryListUiState.Success -> {
                    if (state.categories.isEmpty()) {
                        val emptyMsg = stringResource(
                            if (categoryViewModel.searchQuery.isNotBlank()) R.string.empty_kategori_search
                            else R.string.empty_kategori_list
                        )
                        EmptyStateView(message = emptyMsg)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_fab_bottom)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                        ) {
                            items(state.categories, key = { it.id_category }) { item ->
                                CategoryCard(
                                    category = item,
                                    onClick = { onCategoryClick(item.id_category) },
                                    onEdit = {
                                        editingCategory = item
                                        showFormDialog = true
                                    },
                                    onDelete = { deletingCategory = item }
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
private fun CategoryCard(
    category: CategoryItem,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_large),
                    vertical = dimensionResource(R.dimen.padding_medium_large)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_large))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium_large)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.nama_kategori,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.format_jumlah_buku, category.jumlah_buku),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.cd_edit_kategori),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.cd_hapus_kategori),
                    tint = ErrorRed
                )
            }
        }
    }
}

@Composable
private fun CategoryFormDialog(
    initialName: String,
    isEdit: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var namaKategori by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(if (isEdit) R.string.title_edit_kategori else R.string.title_tambah_kategori),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = namaKategori,
                onValueChange = { namaKategori = it },
                label = { Text(stringResource(R.string.label_nama_kategori)) },
                placeholder = { Text(stringResource(R.string.placeholder_nama_kategori)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(namaKategori) },
                enabled = !isSubmitting
            ) {
                Text(stringResource(if (isEdit) R.string.btn_simpan_perubahan else R.string.btn_simpan))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text(stringResource(R.string.btn_batal))
            }
        }
    )
}
