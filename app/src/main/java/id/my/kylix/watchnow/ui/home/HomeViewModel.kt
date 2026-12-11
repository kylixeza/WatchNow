package id.my.kylix.watchnow.ui.home

import id.my.kylix.watchnow.base.BaseViewModel
import id.my.kylix.watchnow.data.repositories.MovieRepository
import id.my.kylix.watchnow.model.Genre
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeViewModel(
    private val movieRepository: MovieRepository
): BaseViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()

    fun fetchGenres() {
        defaultSuspendProcess {
            movieRepository.fetchGenres().fold(
                ifLeft = { response ->
                    _state.update { it.copy(genres = response.data.orEmpty()) }
                    onDataSuccess()
                },
                ifRight = {
                    onDataError(it.message.orEmpty())
                }
            )
        }
    }

}

data class HomeUiState(
    val genres: List<Genre> = emptyList(),
)