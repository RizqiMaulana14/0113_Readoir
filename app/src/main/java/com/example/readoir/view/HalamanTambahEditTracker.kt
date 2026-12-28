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
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.readoir.R
import com.example.readoir.viewmodel.SessionDetailUiState
import com.example.readoir.viewmodel.TrackerViewModel
import java.util.Calendar
import java.util.Locale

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
        } else {
            trackerViewModel.loadSessionsForBook(null)
        }
    }

    LaunchedEffect(selectedBookId) {
        trackerViewModel.loadSessionsForBook(selectedBookId)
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
                tanggalMembaca = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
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
                title = stringResource(if (isEditMode) R.string.title_edit_tracker else R.string.title_tambah_tracker),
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
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium_large))
        ) {
            ExposedDropdownMenuBox(
                expanded = bookDropdownExpanded,
                onExpandedChange = { bookDropdownExpanded = !bookDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = if (selectedBookTitle.isNotBlank()) {
                        if (maxPages != null) {
                            stringResource(R.string.format_book_dropdown_pages, selectedBookTitle, maxPages)
                        } else {
                            selectedBookTitle
                        }
                    } else {
                        ""
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_pilih_buku_req)) },
                    placeholder = { Text(stringResource(R.string.placeholder_pilih_buku)) },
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
                            text = { Text(stringResource(R.string.empty_books_for_form)) },
                            onClick = { bookDropdownExpanded = false }
                        )
                    } else {
                        trackerViewModel.availableBooks.forEach { book ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            R.string.format_book_dropdown_progress,
                                            book.judul,
                                            book.halaman_terakhir,
                                            book.jumlah_halaman
                                        )
                                    )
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
                label = { Text(stringResource(R.string.label_tanggal_membaca_req)) },
                trailingIcon = {
                    IconButton(onClick = { openDatePicker() }) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = stringResource(R.string.cd_pilih_tanggal)
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                OutlinedTextField(
                    value = halamanAwal,
                    onValueChange = { halamanAwal = it.filter(Char::isDigit).take(6) },
                    label = { Text(stringResource(R.string.label_halaman_awal_req)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = halamanAkhir,
                    onValueChange = { halamanAkhir = it.filter(Char::isDigit).take(6) },
                    label = {
                        Text(
                            if (maxPages != null) {
                                stringResource(R.string.label_halaman_akhir_max_req, maxPages)
                            } else {
                                stringResource(R.string.label_halaman_akhir_req)
                            }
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
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_medium)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.tracker_preview_halaman, pagesReadPreview),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                    )
                }
            }

            OutlinedTextField(
                value = durasiMenit,
                onValueChange = { durasiMenit = it.filter(Char::isDigit).take(4) },
                label = { Text(stringResource(R.string.label_durasi_membaca_opt)) },
                placeholder = { Text(stringResource(R.string.placeholder_durasi)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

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
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height_large))
            ) {
                if (trackerViewModel.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_large)),
                        strokeWidth = dimensionResource(R.dimen.progress_indicator_stroke_small)
                    )
                } else {
                    Text(
                        text = stringResource(if (isEditMode) R.string.btn_simpan_perubahan else R.string.btn_simpan),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
