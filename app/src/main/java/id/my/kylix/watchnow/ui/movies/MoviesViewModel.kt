package id.my.kylix.watchnow.ui.movies

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import id.my.kylix.watchnow.base.BaseViewModel
import id.my.kylix.watchnow.data.repositories.MovieRepository
import id.my.kylix.watchnow.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update

class MoviesViewModel(
    private val movieRepository: MovieRepository,
) : BaseViewModel() {

    private val _state = MutableStateFlow(MoviesUiState())
    val state = _state.asStateFlow()

    fun fetchMoviesByGenre(
        genreId: Int,
        forceRefresh: Boolean = false,
    ) {
        if (!forceRefresh && uiState.value.isSuccess) return
        onResetUIState()
        defaultSuspendProcess {
            try {
                val movies = movieRepository.fetchMoviesByGenre(genreId)
                    .cachedIn(viewModelScope)
                _state.update { it.copy(movies = movies) }
                onDataSuccess()
            } catch (e: Exception) {
                onDataError(e.message.orEmpty())
            }
        }
    }
}

data class MoviesUiState(
    val movies: Flow<PagingData<Movie>> = emptyFlow(),
)
