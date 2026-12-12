package id.my.kylix.watchnow.ui.movies

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import id.my.kylix.watchnow.data.repositories.MovieRepository
import id.my.kylix.watchnow.model.Movie
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoviesViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @MockK
    private lateinit var movieRepository: MovieRepository

    private lateinit var viewModel: MoviesViewModel

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = MoviesViewModel(movieRepository)
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    private fun dummyMovieObj(id: Int, title: String) = Movie(
        id = id,
        title = title,
        overview = null,
        posterPath = null,
        backdropPath = null,
        releaseDate = null,
        voteAverage = null,
        voteCount = null,
        tagline = null,
        runtime = null,
        status = null,
        genres = null,
        videos = null,
    )

    private suspend fun collectPagingItems(pagingData: PagingData<Movie>): List<Movie> {
        val presenter = object : PagingDataPresenter<Movie>(mainContext = testDispatcher) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Movie>) = Unit
        }
        presenter.collectFrom(pagingData)
        return presenter.snapshot().items
    }

    @Test
    fun `fetchMoviesByGenre success updates movies state and marks uiState as success`() =
        runTest(testDispatcher) {
            val genreId = 28
            val expectedMovies = listOf(
                dummyMovieObj(id = 1, title = "Inception"),
                dummyMovieObj(id = 2, title = "The Dark Knight"),
            )
            coEvery { movieRepository.fetchMoviesByGenre(genreId) } returns flowOf(
                PagingData.from(
                    expectedMovies
                )
            )

            viewModel.fetchMoviesByGenre(genreId)

            val uiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
            val actualMovies = collectPagingItems(viewModel.state.value.movies.first())
            assertEquals(expectedMovies, actualMovies)
            assertTrue(uiState.isSuccess)
            assertFalse(uiState.isLoading)
            assertFalse(uiState.isError)
            assertEquals("", uiState.errorMessage)
            coVerify(exactly = 1) { movieRepository.fetchMoviesByGenre(genreId) }
        }

    @Test
    fun `fetchMoviesByGenre success with empty paging data emits empty movies list and marks uiState as success`() =
        runTest(testDispatcher) {
            val genreId = 35
            coEvery { movieRepository.fetchMoviesByGenre(genreId) } returns flowOf(PagingData.empty())

            viewModel.fetchMoviesByGenre(genreId)

            val uiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
            val actualMovies = collectPagingItems(viewModel.state.value.movies.first())
            assertEquals(emptyList<Movie>(), actualMovies)
            assertTrue(uiState.isSuccess)
            assertFalse(uiState.isLoading)
            assertFalse(uiState.isError)
            coVerify(exactly = 1) { movieRepository.fetchMoviesByGenre(genreId) }
        }

    @Test
    fun `fetchMoviesByGenre error emits error state and allows subsequent retry`() =
        runTest(testDispatcher) {
            val genreId = 18
            val errorMessage = "No internet connection. Please check your network."
            coEvery { movieRepository.fetchMoviesByGenre(genreId) } throws RuntimeException(
                errorMessage
            )

            viewModel.fetchMoviesByGenre(genreId)

            val errorUiState = viewModel.uiState.first { it.isError && !it.isLoading }
            assertTrue(errorUiState.isError)
            assertEquals(errorMessage, errorUiState.errorMessage)
            assertFalse(errorUiState.isSuccess)
            assertFalse(errorUiState.isLoading)

            val recoveredMovies = listOf(dummyMovieObj(id = 42, title = "Arrival"))
            coEvery { movieRepository.fetchMoviesByGenre(genreId) } returns flowOf(
                PagingData.from(
                    recoveredMovies
                )
            )

            viewModel.fetchMoviesByGenre(genreId)
            val successUiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
            assertTrue(successUiState.isSuccess)
            assertFalse(successUiState.isError)
            assertEquals("", successUiState.errorMessage)
            coVerify(exactly = 2) { movieRepository.fetchMoviesByGenre(genreId) }
        }
}
