package id.my.kylix.watchnow.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import id.my.kylix.watchnow.base.BaseAppendErrorItem
import id.my.kylix.watchnow.base.BaseEmptyState
import id.my.kylix.watchnow.base.BaseErrorState
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.theme.Charcoal
import id.my.kylix.watchnow.theme.CinemaAmber
import id.my.kylix.watchnow.theme.DimGray
import id.my.kylix.watchnow.theme.Hairline
import id.my.kylix.watchnow.theme.MutedSlate
import id.my.kylix.watchnow.theme.Obsidian
import id.my.kylix.watchnow.theme.WarmPaper
import id.my.kylix.watchnow.ui.detail.components.DetailHeroHeight
import id.my.kylix.watchnow.ui.detail.components.DetailParallaxHero
import id.my.kylix.watchnow.ui.detail.components.DetailParallaxTopBar
import id.my.kylix.watchnow.ui.detail.components.DetailTrailerSection
import id.my.kylix.watchnow.ui.detail.components.ItemReview
import id.my.kylix.watchnow.util.selectPrimaryTrailer
import id.my.kylix.watchnow.util.formatRating
import id.my.kylix.watchnow.util.formatReleaseYear
import id.my.kylix.watchnow.util.formatRuntime
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

@Composable
fun DetailScreen(
    movieId: Int,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = koinViewModel(),
    onBackClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val reviews = state.reviews.collectAsLazyPagingItems()

    LaunchedEffect(movieId) {
        viewModel.fetchMovieDetail(movieId)
        viewModel.fetchMovieReviews(movieId, false)
    }

    DetailContent(
        state = state,
        reviews = reviews,
        onBackClick = onBackClick,
        onRetryDetail = { viewModel.fetchMovieDetail(movieId) },
        onRetryReviews = {
            if (state.reviewsError != null) {
                viewModel.fetchMovieReviews(movieId, forceRefresh = true)
            } else {
                reviews.retry()
            }
        },
        modifier = modifier,
    )
}

@Composable
fun DetailContent(
    state: DetailState,
    reviews: LazyPagingItems<Review>,
    onBackClick: () -> Unit,
    onRetryDetail: () -> Unit,
    onRetryReviews: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val movie = state.movie
    val listState = rememberLazyListState()
    val heroHeightPx = with(LocalDensity.current) { DetailHeroHeight.toPx() }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val collapseProgress by remember(listState, heroHeightPx, movie) {
        derivedStateOf {
            if (movie == null) {
                0f
            } else if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                val startFade = heroHeightPx * 0.50f
                val endFade = heroHeightPx * 0.88f
                val offset = listState.firstVisibleItemScrollOffset.toFloat()
                ((offset - startFade) / (endFade - startFade)).coerceIn(0f, 1f)
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Obsidian,
        contentColor = WarmPaper,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Obsidian),
        ) {
            when {
                movie == null && state.detailError != null -> {
                    BaseErrorState(
                        message = state.detailError.ifBlank { "Failed to load movie details." },
                        onRetry = onRetryDetail,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                movie == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = CinemaAmber)
                    }
                }

                else -> {
                    val primaryTrailer = selectPrimaryTrailer(movie.videos)

                    var isTrailerPlaying by rememberSaveable(movie.id, primaryTrailer?.key) {
                        mutableStateOf(false)
                    }

                    val refreshState = reviews.loadState.refresh
                    val appendState = reviews.loadState.append
                    val isReviewsInitialLoading =
                        state.isReviewsLoading || (refreshState is LoadState.Loading && reviews.itemCount == 0)
                    val reviewsInitialError = when {
                        state.reviewsError != null && reviews.itemCount == 0 ->
                            state.reviewsError.ifBlank { "Failed to load reviews." }
                        refreshState is LoadState.Error && reviews.itemCount == 0 ->
                            refreshState.error.message.orEmpty().ifBlank { "Failed to load reviews." }
                        else -> null
                    }
                    val isReviewsEmpty =
                        !isReviewsInitialLoading &&
                            reviewsInitialError == null &&
                            refreshState is LoadState.NotLoading &&
                            appendState.endOfPaginationReached &&
                            reviews.itemCount == 0

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = bottomInset + 24.dp),
                    ) {
                        item {
                            DetailParallaxHero(
                                backdropPath = movie.backdropPath,
                                posterPath = movie.posterPath,
                                title = movie.title,
                                listState = listState,
                            )
                        }

                        item {
                            DetailMovieInfo(
                                movie = movie,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                        }

                        if (primaryTrailer != null) {
                            item {
                                Spacer(modifier = Modifier.height(28.dp))
                                DetailTrailerSection(
                                    trailer = primaryTrailer,
                                    fallbackBackdropPath = movie.backdropPath,
                                    isPlaying = isTrailerPlaying,
                                    onPlayClick = { isTrailerPlaying = true },
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(28.dp))
                            Text(
                                text = "REVIEWS",
                                style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate),
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        when {
                            isReviewsInitialLoading -> {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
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

                            reviewsInitialError != null -> {
                                item {
                                    BaseErrorState(
                                        message = reviewsInitialError,
                                        onRetry = onRetryReviews,
                                        modifier = Modifier.padding(horizontal = 20.dp),
                                    )
                                }
                            }

                            isReviewsEmpty -> {
                                item {
                                    BaseEmptyState(
                                        message = "No reviews yet.",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
                                    )
                                }
                            }

                            else -> {
                                items(
                                    count = reviews.itemCount,
                                    key = { index -> "${reviews.peek(index)?.id}_$index" },
                                ) { index ->
                                    val review = reviews[index]
                                    if (review != null) {
                                        ItemReview(
                                            review = review,
                                            modifier = Modifier.padding(
                                                horizontal = 20.dp,
                                                vertical = 6.dp,
                                            ),
                                        )
                                    }
                                }

                                when (appendState) {
                                    is LoadState.Loading -> {
                                        item {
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
                                        item {
                                            BaseAppendErrorItem(
                                                message = appendState.error.message.orEmpty()
                                                    .ifBlank { "Failed to load more reviews." },
                                                onRetry = { reviews.retry() },
                                                modifier = Modifier.padding(horizontal = 20.dp),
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

            DetailParallaxTopBar(
                title = movie?.title.orEmpty(),
                collapseProgress = collapseProgress,
                onBackClick = onBackClick,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun DetailMovieInfo(
    movie: Movie,
    modifier: Modifier = Modifier,
) {
    val year = formatReleaseYear(movie.releaseDate)
    val runtime = formatRuntime(movie.runtime)
    val rating = formatRating(movie.voteAverage)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = movie.title.orEmpty().uppercase(Locale.US),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            ),
            color = WarmPaper,
        )

        if (year != null || runtime != null || rating != null) {
            Spacer(modifier = Modifier.height(8.dp))
            DetailMetadataRow(
                year = year,
                runtime = runtime,
                rating = rating,
            )
        }

        if (movie.genres?.isNotEmpty() == true) {
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                movie.genres
                    .fastMap { genre -> genre.name.takeIf { value -> !value.isNullOrEmpty() } }
                    .fastForEach { genre -> DetailGenreChip(name = genre.orEmpty()) }
            }
        }

        if (movie.overview?.isNotEmpty() == true) {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = movie.overview,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = WarmPaper.copy(alpha = 0.92f),
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                ),
            )
        }
    }
}

@Composable
private fun DetailMetadataRow(
    year: String?,
    runtime: String?,
    rating: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {

        if (year != null) {
            Text(
                text = year,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
            )
            MetadataDot()
        }

        if (runtime != null) {
            Text(
                text = runtime,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
            )
            MetadataDot()
        }

        if (rating != null) {
            Text(
                text = rating,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = WarmPaper,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Rating",
                tint = CinemaAmber,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun MetadataDot() {
    Text(
        text = "·",
        style = MaterialTheme.typography.bodyMedium.copy(
            color = DimGray,
            fontWeight = FontWeight.Bold,
        ),
        modifier = Modifier.padding(horizontal = 8.dp),
    )
}

@Composable
private fun DetailGenreChip(
    name: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Charcoal.copy(alpha = 0.7f),
        border = BorderStroke(width = 1.dp, color = Hairline),
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MutedSlate,
                fontWeight = FontWeight.Medium,
            ),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}
