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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
            title = "Hapus Kategori",
            message = "Apakah Anda yakin ingin menghapus kategori \"${target.nama_kategori}\"? Data buku di dalamnya tidak akan terhapus.",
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
                title = "Manajemen Kategori",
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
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
                query = categoryViewModel.searchQuery,
                onQueryChange = { categoryViewModel.onSearchQueryChange(it) },
                placeholder = "Cari nama kategori..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = categoryViewModel.listUiState) {
                is CategoryListUiState.Loading -> LoadingIndicator()
                is CategoryListUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { categoryViewModel.loadCategories() }
                )
                is CategoryListUiState.Success -> {
                    if (state.categories.isEmpty()) {
                        val emptyMsg = if (categoryViewModel.searchQuery.isNotBlank()) {
                            "Kategori tidak ditemukan"
                        } else {
                            "Belum ada kategori"
                        }
                        EmptyStateView(message = emptyMsg)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.nama_kategori,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${category.jumlah_buku} buku",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Kategori",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus Kategori",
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
                text = if (isEdit) "Edit Kategori" else "Tambah Kategori",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = namaKategori,
                onValueChange = { namaKategori = it },
                label = { Text("Nama Kategori") },
                placeholder = { Text("Contoh: Fiksi, Sains, Sejarah") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(namaKategori) },
                enabled = !isSubmitting
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Batal")
            }
        }
    )
}
