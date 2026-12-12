package id.my.kylix.watchnow.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.kylix.watchnow.base.BaseEmptyState
import id.my.kylix.watchnow.base.BaseErrorState
import id.my.kylix.watchnow.base.BaseScreenContent
import id.my.kylix.watchnow.base.BaseUIState
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.theme.MutedSlate
import id.my.kylix.watchnow.ui.home.components.ItemGenre
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
    onGenreClick: (Genre) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.fetchGenres()
    }

    HomeContent(
        state = state,
        uiState = uiState,
        onGenreClick = onGenreClick,
        onRetry = { viewModel.fetchGenres() },
        modifier = modifier,
    )
}

@Composable
fun HomeContent(
    state: HomeUiState,
    uiState: BaseUIState,
    onGenreClick: (Genre) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()

    BaseScreenContent(
        uiState = uiState,
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
        ) {
            Text(
                modifier = Modifier.padding(4.dp),
                text = "Genres",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                modifier = Modifier.padding(4.dp),
                text = "Browse by official category",
                style = MaterialTheme.typography.titleSmall.copy(color = MutedSlate),
            )
            Spacer(modifier = Modifier.height(20.dp))

            when {
                uiState.isError -> {
                    BaseErrorState(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                state.genres.isEmpty() && !uiState.isLoading -> {
                    BaseEmptyState(
                        message = "No genres available.",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        itemsIndexed(
                            items = state.genres,
                            key = { _, genre -> "${genre.id}" },
                        ) { _, genre ->
                            ItemGenre(
                                item = genre,
                                onClick = onGenreClick,
                            )
                        }
                    }
                }
            }
        }
    }
}
