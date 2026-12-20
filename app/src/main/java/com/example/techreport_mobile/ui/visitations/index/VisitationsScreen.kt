package com.example.techreport_mobile.ui.visitations.index

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.techreport_mobile.R
import com.example.techreport_mobile.data.model.Visitation
import com.example.techreport_mobile.ui.common.ErrorWithRetry
import com.example.techreport_mobile.ui.common.asString
import com.example.techreport_mobile.ui.common.toAppError
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import kotlinx.coroutines.flow.flowOf
import com.example.techreport_mobile.ui.common.PreviewData

@Composable
fun VisitationsScreen(
    onLoggedOut: () -> Unit,
    onAddVisitationClick: () -> Unit,
    visitationCreated: Boolean = false,
    onVisitationCreatedHandled: () -> Unit = {},
    viewModel: VisitationsViewModel = hiltViewModel()
) {
    val visitations = viewModel.visitations.collectAsLazyPagingItems()

    // Back from "Ново посещение" after saving: reload, the new one is on top.
    LaunchedEffect(visitationCreated) {
        if (visitationCreated) {
            visitations.refresh()
            onVisitationCreatedHandled()
        }
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val currentOnLoggedOut by rememberUpdatedState(onLoggedOut)
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                LogoutEvent.Success -> currentOnLoggedOut()
            }
        }
    }

    VisitationsContent(
        visitations = visitations,
        uiState = uiState,
        onAddVisitationClick = onAddVisitationClick,
        onLogoutClick = viewModel::onLogoutClick
    )
}

@Composable
fun VisitationsContent(
    visitations: LazyPagingItems<Visitation>,
    uiState: VisitationsUiState,
    onAddVisitationClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val refreshState = visitations.loadState.refresh
    val isEmpty = visitations.itemCount == 0

    Column(
        modifier = Modifier.fillMaxSize()
            .safeDrawingPadding()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.visitations),
            fontSize = 30.sp,
            fontWeight = MaterialTheme.typography.bodyLarge.fontWeight,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onAddVisitationClick,
                enabled = !uiState.isLoggingOut,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.add_visitation))
            }

            Button(
                onClick = onLogoutClick,
                enabled = !uiState.isLoggingOut,
                modifier = Modifier.weight(1f)
            ) {
                if (uiState.isLoggingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.logout))
                }
            }
        }

        when {
            refreshState is LoadState.Loading && isEmpty -> {
                CenteredBox {
                    CircularProgressIndicator()
                }
            }

            refreshState is LoadState.Error && isEmpty -> {
                CenteredBox {
                    ErrorWithRetry(
                        message = refreshState.error.toAppError().asString(),
                        onRetry = visitations::retry
                    )
                }
            }

            refreshState is LoadState.NotLoading && isEmpty -> {
                CenteredBox {
                    Text(
                        text = stringResource(R.string.visitations_empty),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            else -> VisitationsList(visitations = visitations)
        }
    }
}

@Composable
private fun VisitationsList(
    visitations: LazyPagingItems<Visitation>
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            count = visitations.itemCount,
            key = visitations.itemKey { it.id }
        ) { index ->
            val visitation = visitations[index]
            if (visitation != null) {
                VisitationCard(visitation = visitation)
            }
        }

        when (val appendState = visitations.loadState.append) {
            is LoadState.Loading -> item(key = "append_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }

            is LoadState.Error -> item(key = "append_error") {
                ErrorWithRetry(
                    message = appendState.error.toAppError().asString(),
                    onRetry = visitations::retry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }

            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun CenteredBox(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// PagingData.from() turns a normal list into paging data, only for previews and tests.

@Preview(showBackground = true)
@Composable
private fun VisitationsContentPreview() {
    VisitationsContent(
        visitations = flowOf(PagingData.from(PreviewData.visitations)).collectAsLazyPagingItems(),
        uiState = VisitationsUiState(),
        onAddVisitationClick = {},
        onLogoutClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun VisitationsContentEmptyPreview() {
    VisitationsContent(
        visitations = flowOf(PagingData.from(emptyList<Visitation>())).collectAsLazyPagingItems(),
        uiState = VisitationsUiState(),
        onAddVisitationClick = {},
        onLogoutClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun VisitationsContentLoggingOutPreview() {
    VisitationsContent(
        visitations = flowOf(PagingData.from(PreviewData.visitations)).collectAsLazyPagingItems(),
        uiState = VisitationsUiState(isLoggingOut = true),
        onAddVisitationClick = {},
        onLogoutClick = {}
    )
}
