package id.my.kylix.watchnow.ui.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import id.my.kylix.watchnow.base.BaseAppendErrorItem
import id.my.kylix.watchnow.base.BaseEmptyState
import id.my.kylix.watchnow.base.BaseErrorState
import id.my.kylix.watchnow.base.BaseScreenContent
import id.my.kylix.watchnow.base.BaseUIState
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.theme.CinemaAmber
import id.my.kylix.watchnow.theme.WarmPaper
import id.my.kylix.watchnow.ui.movies.components.ItemMovie
import org.koin.androidx.compose.koinViewModel

@Composable
fun MoviesScreen(
    genreId: Int,
    genreName: String,
    modifier: Modifier = Modifier,
    viewModel: MoviesViewModel = koinViewModel(),
    onBackClick: () -> Unit = {},
    onMovieClick: (Int) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val movies = state.movies.collectAsLazyPagingItems()

    LaunchedEffect(genreId) {
        viewModel.fetchMoviesByGenre(genreId)
    }

    MoviesContent(
        genreName = genreName,
        movies = movies,
        uiState = uiState,
        onBackClick = onBackClick,
        onMovieClick = onMovieClick,
        onRetry = {
            if (uiState.isError) {
                viewModel.fetchMoviesByGenre(genreId, forceRefresh = true)
            } else {
                movies.retry()
            }
        },
        modifier = modifier,
    )
}

@Composable
fun MoviesContent(
    genreName: String,
    movies: LazyPagingItems<Movie>,
    uiState: BaseUIState,
    onBackClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val refreshState = movies.loadState.refresh
    val appendState = movies.loadState.append

    val isInitialLoading = uiState.isLoading || (refreshState is LoadState.Loading && movies.itemCount == 0)
    val initialErrorMessage = when {
        uiState.isError && movies.itemCount == 0 ->
            uiState.errorMessage.ifBlank { "Failed to load movies." }
        refreshState is LoadState.Error && movies.itemCount == 0 ->
            refreshState.error.message.orEmpty().ifBlank { "Failed to load movies." }
        else -> null
    }
    val isEmpty = !isInitialLoading &&
        initialErrorMessage == null &&
        refreshState is LoadState.NotLoading &&
        appendState.endOfPaginationReached &&
        movies.itemCount == 0

    BaseScreenContent(
        uiState = uiState.copy(isLoading = isInitialLoading),
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            MoviesHeader(
                genreName = genreName,
                onBackClick = onBackClick,
            )

            when {
                initialErrorMessage != null -> {
                    BaseErrorState(
                        message = initialErrorMessage,
                        onRetry = onRetry,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                isEmpty -> {
                    BaseEmptyState(
                        message = if (genreName.isNotBlank()) {
                            "No movies found in $genreName."
                        } else {
                            "No movies available."
                        },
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
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 16.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        items(
                            count = movies.itemCount,
                            key = { index -> "${movies.peek(index)?.id}_$index" },
                        ) { index ->
                            val movie = movies[index]
                            if (movie != null) {
                                ItemMovie(
                                    item = movie,
                                    onClick = onMovieClick,
                                )
                            }
                        }

                        when (appendState) {
                            is LoadState.Loading -> {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(28.dp),
                                            color = CinemaAmber,
                                            strokeWidth = 3.dp,
                                        )
                                    }
                                }
                            }

                            is LoadState.Error -> {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    BaseAppendErrorItem(
                                        message = appendState.error.message.orEmpty()
                                            .ifBlank { "Failed to load more movies." },
                                        onRetry = { movies.retry() },
                                    )
                                }
                            }

                            is LoadState.NotLoading -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoviesHeader(
    genreName: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Navigate back",
                tint = WarmPaper,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            modifier = Modifier.weight(1f),
            text = genreName,
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
