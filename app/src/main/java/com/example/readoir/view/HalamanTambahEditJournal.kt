package com.example.readoir.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import coil.compose.SubcomposeAsyncImage
import com.example.readoir.R
import com.example.readoir.repositori.LocalFileHelper
import com.example.readoir.viewmodel.JournalDetailUiState
import com.example.readoir.viewmodel.JournalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanTambahEditJournal(
    journalId: Int?,
    journalViewModel: JournalViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = journalId != null
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val defaultPickedFileLabel = stringResource(R.string.journal_file_terpilih_default)

    var selectedBookId by remember { mutableStateOf<Int?>(null) }
    var judulJurnal by remember { mutableStateOf("") }
    var isiCatatan by remember { mutableStateOf("") }
    var kutipan by remember { mutableStateOf("") }
    var halamanKutipan by remember { mutableStateOf("") }
    var existingFilePath by remember { mutableStateOf<String?>(null) }
    var pickedFileUri by remember { mutableStateOf<Uri?>(null) }
    var bookDropdownExpanded by remember { mutableStateOf(false) }
    var initializedJournalId by remember { mutableStateOf<Int?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedFileUri = uri
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedFileUri = uri
        }
    }

    LaunchedEffect(journalId) {
        journalViewModel.loadBooksForForm()
        if (journalId != null) {
            journalViewModel.loadJournalDetail(journalId)
        }
    }

    val detailState = journalViewModel.detailUiState
    LaunchedEffect(detailState, journalId) {
        if (journalId != null &&
            detailState is JournalDetailUiState.Success &&
            detailState.journal.id_journal == journalId &&
            initializedJournalId != journalId
        ) {
            val j = detailState.journal
            selectedBookId = j.id_book
            judulJurnal = j.judul_jurnal
            isiCatatan = j.isi_catatan
            kutipan = j.kutipan.orEmpty()
            halamanKutipan = j.halaman_kutipan?.toString().orEmpty()
            existingFilePath = j.file_path
            pickedFileUri = null
            initializedJournalId = journalId
        }
    }

    LaunchedEffect(journalViewModel.errorMessage) {
        journalViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            journalViewModel.clearMessages()
        }
    }

    val selectedBook = journalViewModel.availableBooks.firstOrNull { it.id_book == selectedBookId }
    val fallbackBook = (detailState as? JournalDetailUiState.Success)
        ?.journal?.book?.takeIf { it.id_book == selectedBookId }

    val selectedBookTitle = selectedBook?.judul ?: fallbackBook?.judul ?: ""
    val maxPages = selectedBook?.jumlah_halaman ?: fallbackBook?.jumlah_halaman

    val pickedFileName = remember(pickedFileUri, defaultPickedFileLabel) {
        pickedFileUri?.let { LocalFileHelper.queryDisplayName(context, it) ?: defaultPickedFileLabel }
    }
    val pickedMimeType = remember(pickedFileUri) {
        pickedFileUri?.let { context.contentResolver.getType(it).orEmpty() }
    }
    val existingInfo = remember(existingFilePath) {
        LocalFileHelper.getAttachmentInfo(existingFilePath)
    }

    Scaffold(
        topBar = {
            ReadoirTopAppBar(
                title = stringResource(if (isEditMode) R.string.title_edit_journal else R.string.title_tambah_journal),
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
                    label = { Text(stringResource(R.string.label_pilih_buku_terkait_req)) },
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
                    if (journalViewModel.availableBooks.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.empty_books_for_form)) },
                            onClick = { bookDropdownExpanded = false }
                        )
                    } else {
                        journalViewModel.availableBooks.forEach { book ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            R.string.format_book_dropdown_pages,
                                            book.judul,
                                            book.jumlah_halaman
                                        )
                                    )
                                },
                                onClick = {
                                    selectedBookId = book.id_book
                                    bookDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = judulJurnal,
                onValueChange = { judulJurnal = it },
                label = { Text(stringResource(R.string.label_judul_jurnal_req)) },
                placeholder = { Text(stringResource(R.string.placeholder_judul_jurnal)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = isiCatatan,
                onValueChange = { isiCatatan = it },
                label = { Text(stringResource(R.string.label_isi_catatan_req)) },
                placeholder = { Text(stringResource(R.string.placeholder_isi_catatan)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = kutipan,
                onValueChange = { kutipan = it },
                label = { Text(stringResource(R.string.label_kutipan_opt)) },
                placeholder = { Text(stringResource(R.string.placeholder_kutipan)) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = halamanKutipan,
                onValueChange = { halamanKutipan = it.filter(Char::isDigit).take(6) },
                label = {
                    Text(
                        if (maxPages != null) {
                            stringResource(R.string.label_halaman_kutipan_max_opt, maxPages)
                        } else {
                            stringResource(R.string.label_halaman_kutipan_opt)
                        }
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium_large)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                ) {
                    Text(
                        text = stringResource(R.string.journal_lampiran_card_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                    ) {
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_medium)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_small))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_chip)))
                            Text(stringResource(R.string.btn_pilih_gambar))
                        }
                        OutlinedButton(
                            onClick = { documentPickerLauncher.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_medium)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.AttachFile,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_medium_small))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_chip)))
                            Text(stringResource(R.string.btn_pilih_file))
                        }
                    }

                    when {
                        pickedFileUri != null -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.journal_file_baru_dipilih,
                                        pickedFileName.orEmpty()
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { pickedFileUri = null }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = stringResource(R.string.cd_batal_pilih)
                                    )
                                }
                            }
                            if (pickedMimeType?.startsWith("image/") == true) {
                                SubcomposeAsyncImage(
                                    model = pickedFileUri,
                                    contentDescription = stringResource(R.string.cd_pratinjau_lampiran),
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = dimensionResource(R.dimen.attachment_preview_max_height))
                                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_medium)))
                                )
                            }
                        }
                        existingInfo != null -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.journal_file_tersimpan, existingInfo.fileName),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { existingFilePath = null }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = stringResource(R.string.cd_hapus_lampiran)
                                    )
                                }
                            }
                            if (existingInfo.exists && existingInfo.isImage) {
                                SubcomposeAsyncImage(
                                    model = existingInfo.file,
                                    contentDescription = existingInfo.fileName,
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = dimensionResource(R.dimen.attachment_preview_max_height))
                                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_medium)))
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = stringResource(R.string.journal_lampiran_empty_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))

            Button(
                onClick = {
                    journalViewModel.saveJournal(
                        context = context,
                        journalId = journalId,
                        selectedBookId = selectedBookId,
                        totalBookPages = maxPages,
                        judulJurnal = judulJurnal,
                        isiCatatan = isiCatatan,
                        kutipan = kutipan,
                        halamanKutipanText = halamanKutipan,
                        existingFilePath = existingFilePath,
                        pickedFileUri = pickedFileUri,
                        onSuccess = onNavigateBack
                    )
                },
                enabled = !journalViewModel.isSubmitting,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_large)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height_large))
            ) {
                if (journalViewModel.isSubmitting) {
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
