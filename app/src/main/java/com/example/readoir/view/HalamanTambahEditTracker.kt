package com.example.readoir.view

import android.app.DatePickerDialog
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.readoir.viewmodel.SessionDetailUiState
import com.example.readoir.viewmodel.TrackerViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanTambahEditTracker(
    sessionId: Int?,
    trackerViewModel: TrackerViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = sessionId != null
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedBookId by remember { mutableStateOf<Int?>(null) }
    var tanggalMembaca by remember { mutableStateOf(trackerViewModel.todayDateString()) }
    var halamanAwal by remember { mutableStateOf("0") }
    var halamanAkhir by remember { mutableStateOf("") }
    var durasiMenit by remember { mutableStateOf("") }
    var bookDropdownExpanded by remember { mutableStateOf(false) }
    var initializedSessionId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(sessionId) {
        trackerViewModel.loadBooksForForm()
        if (sessionId != null) {
            trackerViewModel.loadSessionDetail(sessionId)
        }
    }

    val detailState = trackerViewModel.detailUiState
    LaunchedEffect(detailState, sessionId) {
        if (sessionId != null &&
            detailState is SessionDetailUiState.Success &&
            detailState.session.id_session == sessionId &&
            initializedSessionId != sessionId
        ) {
            val s = detailState.session
            selectedBookId = s.id_book
            tanggalMembaca = s.tanggal_membaca
            halamanAwal = s.halaman_awal.toString()
            halamanAkhir = s.halaman_akhir.toString()
            durasiMenit = s.durasi_menit?.toString().orEmpty()
            initializedSessionId = sessionId
        }
    }

    LaunchedEffect(trackerViewModel.errorMessage) {
        trackerViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            trackerViewModel.clearMessages()
        }
    }

    val selectedBook = trackerViewModel.availableBooks.firstOrNull { it.id_book == selectedBookId }
    val detailFallbackBook = (detailState as? SessionDetailUiState.Success)
        ?.session?.book?.takeIf { it.id_book == selectedBookId }

    val selectedBookTitle = selectedBook?.judul
        ?: detailFallbackBook?.judul
        ?: ""
    val maxPages = selectedBook?.jumlah_halaman ?: detailFallbackBook?.jumlah_halaman

    val pagesReadPreview = run {
        val s = halamanAwal.toIntOrNull()
        val e = halamanAkhir.toIntOrNull()
        if (s != null && e != null && e >= s) e - s else null
    }

    fun openDatePicker() {
        val cal = Calendar.getInstance()
        val parts = tanggalMembaca.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) {
                cal.set(y, m - 1, d)
            }
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                tanggalMembaca = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = if (isEditMode) "Edit Aktivitas Membaca" else "Tambah Aktivitas Membaca",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = bookDropdownExpanded,
                onExpandedChange = { bookDropdownExpanded = !bookDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = if (selectedBookTitle.isNotBlank()) {
                        if (maxPages != null) "$selectedBookTitle ($maxPages hlm)" else selectedBookTitle
                    } else {
                        ""
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Buku *") },
                    placeholder = { Text("Pilih buku dari koleksi...") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = bookDropdownExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = bookDropdownExpanded,
                    onDismissRequest = { bookDropdownExpanded = false }
                ) {
                    if (trackerViewModel.availableBooks.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Belum ada koleksi buku. Tambahkan buku dulu.") },
                            onClick = { bookDropdownExpanded = false }
                        )
                    } else {
                        trackerViewModel.availableBooks.forEach { book ->
                            DropdownMenuItem(
                                text = {
                                    Text("${book.judul} (${book.halaman_terakhir}/${book.jumlah_halaman} hlm)")
                                },
                                onClick = {
                                    selectedBookId = book.id_book
                                    if (!isEditMode) {
                                        halamanAwal = book.halaman_terakhir.toString()
                                    }
                                    bookDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            val dateInteractionSource = remember { MutableInteractionSource() }
            LaunchedEffect(dateInteractionSource) {
                dateInteractionSource.interactions.collect { interaction ->
                    if (interaction is PressInteraction.Release) {
                        openDatePicker()
                    }
                }
            }

            OutlinedTextField(
                value = tanggalMembaca,
                onValueChange = {},
                readOnly = true,
                interactionSource = dateInteractionSource,
                label = { Text("Tanggal Membaca (Maks. Hari Ini) *") },
                trailingIcon = {
                    IconButton(onClick = { openDatePicker() }) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Pilih Tanggal"
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = halamanAwal,
                    onValueChange = { halamanAwal = it.filter(Char::isDigit).take(6) },
                    label = { Text("Halaman Awal *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = halamanAkhir,
                    onValueChange = { halamanAkhir = it.filter(Char::isDigit).take(6) },
                    label = {
                        Text(
                            if (maxPages != null) "Halaman Akhir (≤ $maxPages) *" else "Halaman Akhir *"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (pagesReadPreview != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Jumlah halaman terbaca: $pagesReadPreview halaman",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = durasiMenit,
                onValueChange = { durasiMenit = it.filter(Char::isDigit).take(4) },
                label = { Text("Durasi Membaca dalam Menit (Opsional, 1–1440)") },
                placeholder = { Text("Contoh: 30") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    trackerViewModel.saveSession(
                        sessionId = sessionId,
                        selectedBookId = selectedBookId,
                        totalBookPages = maxPages,
                        tanggalMembaca = tanggalMembaca,
                        halamanAwalText = halamanAwal,
                        halamanAkhirText = halamanAkhir,
                        durasiMenitText = durasiMenit,
                        onSuccess = onNavigateBack
                    )
                },
                enabled = !trackerViewModel.isSubmitting,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (trackerViewModel.isSubmitting) {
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
