package id.my.kylix.watchnow.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import id.my.kylix.watchnow.ui.detail.DetailScreen
import id.my.kylix.watchnow.ui.home.HomeScreen
import id.my.kylix.watchnow.ui.movies.MoviesScreen

@Composable
fun WatchNowNavDisplay(
    modifier: Modifier = Modifier,
    navigator: Navigator = rememberWatchNowNavigator(),
) {
    NavDisplay(
        modifier = modifier,
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<AppRoute.Home> {
                HomeScreen(
                    onGenreClick = { genre ->
                        navigator.navigate(
                            AppRoute.Movies(
                                genreId = genre.id ?: 0,
                                genreName = genre.name.orEmpty(),
                            ),
                        )
                    },
                )
            }
            entry<AppRoute.Movies> { route ->
                MoviesScreen(
                    genreId = route.genreId,
                    genreName = route.genreName,
                    onBackClick = { navigator.goBack() },
                    onMovieClick = { movieId ->
                        navigator.navigate(AppRoute.Detail(movieId = movieId))
                    },
                )
            }
            entry<AppRoute.Detail> { route ->
                DetailScreen(
                    movieId = route.movieId,
                    onBackClick = { navigator.goBack() },
                )
            }
        },
    )
}
