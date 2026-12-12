package id.my.kylix.watchnow.ui.detail

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import id.my.kylix.watchnow.base.BaseViewModel
import id.my.kylix.watchnow.data.repositories.MovieRepository
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update

class DetailViewModel(
    private val movieRepository: MovieRepository
) : BaseViewModel() {

    private val _state = MutableStateFlow(DetailState())
    val state = _state.asStateFlow()

    private var loadedDetailMovieId: Int? = null
    private var loadedReviewsMovieId: Int? = null

    fun fetchMovieDetail(movieId: Int) {
        _state.update { it.copy(isDetailLoading = true, detailError = null) }
        defaultSuspendProcess {
            movieRepository.fetchMovieDetail(movieId)
                .fold(
                    ifLeft = { response ->
                        loadedDetailMovieId = movieId
                        _state.update {
                            it.copy(
                                movie = response.data,
                                isDetailLoading = false,
                                detailError = null,
                            )
                        }
                        onDataSuccess()
                    },
                    ifRight = { error ->
                        val message = error.message.orEmpty()
                        _state.update {
                            it.copy(
                                isDetailLoading = false,
                                detailError = message.ifBlank { "Failed to load movie details." },
                            )
                        }
                        onDataError(message)
                    }
            )
        }
    }

    fun fetchMovieReviews(
        movieId: Int,
        forceRefresh: Boolean = false,
    ) {
        if (!forceRefresh && loadedReviewsMovieId == movieId && _state.value.reviewsError == null) {
            return
        }
        onResetUIState()
        _state.update { it.copy(isReviewsLoading = true, reviewsError = null) }
        defaultSuspendProcess {
            try {
                val reviews = movieRepository.fetchMovieReviews(movieId)
                    .cachedIn(viewModelScope)
                loadedReviewsMovieId = movieId
                _state.update {
                    it.copy(
                        reviews = reviews,
                        isReviewsLoading = false,
                        reviewsError = null,
                    )
                }
                onDataSuccess()
            } catch (e: Exception) {
                val message = e.message.orEmpty()
                _state.update {
                    it.copy(
                        isReviewsLoading = false,
                        reviewsError = message.ifBlank { "Failed to load reviews." },
                    )
                }
                onDataError(message)
            }
        }
    }

}

data class DetailState(
    val movie: Movie? = null,
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,
    val reviews: Flow<PagingData<Review>> = emptyFlow(),
    val isReviewsLoading: Boolean = false,
    val reviewsError: String? = null,
)
