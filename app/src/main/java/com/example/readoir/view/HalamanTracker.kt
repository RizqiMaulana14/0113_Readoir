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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Timer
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
import com.example.readoir.modeldata.ReadingSessionItem
import com.example.readoir.viewmodel.SessionListUiState
import com.example.readoir.viewmodel.TrackerViewModel

@Composable
fun HalamanTracker(
    trackerViewModel: TrackerViewModel,
    onSessionClick: (Int) -> Unit,
    onAddSessionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        trackerViewModel.loadSessions()
    }

    LaunchedEffect(trackerViewModel.feedbackMessage) {
        trackerViewModel.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            trackerViewModel.clearMessages()
        }
    }

    LaunchedEffect(trackerViewModel.errorMessage) {
        trackerViewModel.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            trackerViewModel.clearMessages()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSessionClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_tambah_tracker))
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

            AppSearchBar(
                query = trackerViewModel.searchQuery,
                onQueryChange = { trackerViewModel.onSearchQueryChange(it) },
                placeholder = stringResource(R.string.search_tracker_placeholder)
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

            when (val state = trackerViewModel.listUiState) {
                is SessionListUiState.Loading -> LoadingIndicator()
                is SessionListUiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { trackerViewModel.loadSessions() }
                )
                is SessionListUiState.Success -> {
                    if (state.sessions.isEmpty()) {
                        val emptyMsg = stringResource(
                            if (trackerViewModel.searchQuery.isNotBlank()) R.string.empty_tracker_search
                            else R.string.empty_tracker_list
                        )
                        EmptyStateView(message = emptyMsg)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_fab_bottom)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
                        ) {
                            items(state.sessions, key = { it.id_session }) { item ->
                                ReadingSessionCard(
                                    session = item,
                                    onClick = { onSessionClick(item.id_session) }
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
private fun ReadingSessionCard(
    session: ReadingSessionItem,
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverImage(
                coverUrl = session.book?.cover_url,
                contentDescription = session.book?.judul ?: stringResource(R.string.book_fallback_label),
                modifier = Modifier.size(
                    width = dimensionResource(R.dimen.cover_small_width),
                    height = dimensionResource(R.dimen.cover_small_height)
                )
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium_large)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.book?.judul ?: stringResource(R.string.book_fallback_id, session.id_book),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_chip))
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_extra_small))
                    )
                    Text(
                        text = session.tanggal_membaca,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    session.durasi_menit?.let { durasi ->
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_extra_small)))
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_extra_small))
                        )
                        Text(
                            text = stringResource(R.string.format_durasi_short, durasi),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_chip)))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = stringResource(
                            R.string.format_rentang_halaman,
                            session.halaman_awal,
                            session.halaman_akhir
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_small))
                    ) {
                        Text(
                            text = stringResource(R.string.format_plus_halaman, session.jumlah_halaman_dibaca),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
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
