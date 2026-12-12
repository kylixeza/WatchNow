package id.my.kylix.watchnow.ui.detail

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import arrow.core.Either
import id.my.kylix.watchnow.data.repositories.MovieRepository
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.ui.MovieDummyFixtures
import id.my.kylix.watchnow.util.Success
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @MockK
    private lateinit var movieRepository: MovieRepository

    private lateinit var viewModel: DetailViewModel

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = DetailViewModel(movieRepository)
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    private suspend fun collectPagingItems(pagingData: PagingData<Review>): List<Review> {
        val presenter = object : PagingDataPresenter<Review>(mainContext = testDispatcher) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Review>) = Unit
        }
        presenter.collectFrom(pagingData)
        return presenter.snapshot().items
    }

    @Test
    fun `fetchMovieDetail success updates movie state and marks uiState as success`() =
        runTest(testDispatcher) {
            val movieId = 550
            val expectedMovie = MovieDummyFixtures.movieDetail()
            coEvery { movieRepository.fetchMovieDetail(movieId) } returns Either.Left(
                Success(expectedMovie)
            )

            viewModel.fetchMovieDetail(movieId)

            val uiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
            assertEquals(expectedMovie, viewModel.state.value.movie)
            assertFalse(viewModel.state.value.isDetailLoading)
            assertNull(viewModel.state.value.detailError)
            assertTrue(uiState.isSuccess)
            assertFalse(uiState.isLoading)
            assertFalse(uiState.isError)
            assertEquals("", uiState.errorMessage)
            coVerify(exactly = 1) { movieRepository.fetchMovieDetail(movieId) }
        }

    @Test
    fun `fetchMovieDetail error keeps movie null and emits error state`() =
        runTest(testDispatcher) {
            val movieId = 550
            val errorMessage = "No internet connection. Please check your network."
            coEvery { movieRepository.fetchMovieDetail(movieId) } returns Either.Right(
                Error(errorMessage)
            )

            viewModel.fetchMovieDetail(movieId)

            val uiState = viewModel.uiState.first { it.isError && !it.isLoading }
            assertNull(viewModel.state.value.movie)
            assertFalse(viewModel.state.value.isDetailLoading)
            assertEquals(errorMessage, viewModel.state.value.detailError)
            assertTrue(uiState.isError)
            assertEquals(errorMessage, uiState.errorMessage)
            assertFalse(uiState.isSuccess)
            assertFalse(uiState.isLoading)
            coVerify(exactly = 1) { movieRepository.fetchMovieDetail(movieId) }
        }

    @Test
    fun `fetchMovieReviews success updates reviews state and marks uiState as success`() =
        runTest(testDispatcher) {
            val movieId = 550
            val expectedReviews = listOf(
                MovieDummyFixtures.review(),
                MovieDummyFixtures.review(
                    id = "rev_2",
                    author = "Jane Doe",
                    content = "Amazing!",
                ),
            )
            coEvery { movieRepository.fetchMovieReviews(movieId) } returns flowOf(
                PagingData.from(expectedReviews)
            )

            viewModel.fetchMovieReviews(movieId)

            val uiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
            val actualReviews = collectPagingItems(viewModel.state.value.reviews.first())
            assertEquals(expectedReviews, actualReviews)
            assertFalse(viewModel.state.value.isReviewsLoading)
            assertNull(viewModel.state.value.reviewsError)
            assertTrue(uiState.isSuccess)
            assertFalse(uiState.isLoading)
            assertFalse(uiState.isError)
            assertEquals("", uiState.errorMessage)
            coVerify(exactly = 1) { movieRepository.fetchMovieReviews(movieId) }
        }

    @Test
    fun `fetchMovieReviews error emits error state and allows subsequent retry`() =
        runTest(testDispatcher) {
            val movieId = 550
            val errorMessage = "No internet connection. Please check your network."
            coEvery { movieRepository.fetchMovieReviews(movieId) } throws RuntimeException(
                errorMessage
            )

            viewModel.fetchMovieReviews(movieId)

            val errorUiState = viewModel.uiState.first { it.isError && !it.isLoading }
            assertTrue(errorUiState.isError)
            assertEquals(errorMessage, errorUiState.errorMessage)
            assertEquals(errorMessage, viewModel.state.value.reviewsError)
            assertFalse(errorUiState.isSuccess)
            assertFalse(errorUiState.isLoading)

            val recoveredReviews = MovieDummyFixtures.movieReviews()
            coEvery { movieRepository.fetchMovieReviews(movieId) } returns flowOf(
                PagingData.from(recoveredReviews)
            )

            viewModel.fetchMovieReviews(movieId)

            val successUiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
            val actualReviews = collectPagingItems(viewModel.state.value.reviews.first())
            assertEquals(recoveredReviews, actualReviews)
            assertNull(viewModel.state.value.reviewsError)
            assertTrue(successUiState.isSuccess)
            assertFalse(successUiState.isError)
            assertEquals("", successUiState.errorMessage)
            coVerify(exactly = 2) { movieRepository.fetchMovieReviews(movieId) }
        }
}
