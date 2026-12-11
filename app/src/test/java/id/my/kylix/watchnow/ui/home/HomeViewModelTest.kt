package id.my.kylix.watchnow.ui.home

import arrow.core.Either
import id.my.kylix.watchnow.data.repositories.MovieRepository
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.util.Success
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @MockK
    private lateinit var movieRepository: MovieRepository

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = HomeViewModel(movieRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchGenres success updates genres state and marks uiState as success`() = runTest(testDispatcher) {
        val expectedGenres = listOf(
            Genre(id = 28, name = "Action"),
            Genre(id = 35, name = "Comedy"),
            Genre(id = 18, name = "Drama"),
        )
        coEvery { movieRepository.fetchGenres() } returns Either.Left(Success(expectedGenres))

        viewModel.fetchGenres()

        val uiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
        assertEquals(expectedGenres, viewModel.state.value.genres)
        assertTrue(uiState.isSuccess)
        assertFalse(uiState.isLoading)
        assertFalse(uiState.isError)
        assertEquals("", uiState.errorMessage)
        coVerify(exactly = 1) { movieRepository.fetchGenres() }
    }

    @Test
    fun `fetchGenres success with null data emits empty genres list and marks uiState as success`() = runTest(testDispatcher) {
        coEvery { movieRepository.fetchGenres() } returns Either.Left(Success(null))

        viewModel.fetchGenres()

        val uiState = viewModel.uiState.first { it.isSuccess && !it.isLoading }
        assertEquals(emptyList<Genre>(), viewModel.state.value.genres)
        assertTrue(uiState.isSuccess)
        assertFalse(uiState.isLoading)
        assertFalse(uiState.isError)
        coVerify(exactly = 1) { movieRepository.fetchGenres() }
    }

    @Test
    fun `fetchGenres error keeps genres empty and emits error state`() = runTest(testDispatcher) {
        val errorMessage = "No internet connection. Please check your network."
        coEvery { movieRepository.fetchGenres() } returns Either.Right(Error(errorMessage))

        viewModel.fetchGenres()

        val uiState = viewModel.uiState.first { it.isError && !it.isLoading }
        assertEquals(emptyList<Genre>(), viewModel.state.value.genres)
        assertTrue(uiState.isError)
        assertEquals(errorMessage, uiState.errorMessage)
        assertFalse(uiState.isSuccess)
        assertFalse(uiState.isLoading)
        coVerify(exactly = 1) { movieRepository.fetchGenres() }
    }

    @Test
    fun `fetchGenres error with null message sets empty errorMessage`() = runTest(testDispatcher) {
        coEvery { movieRepository.fetchGenres() } returns Either.Right(Error())

        viewModel.fetchGenres()

        val uiState = viewModel.uiState.first { it.isError && !it.isLoading }
        assertEquals(emptyList<Genre>(), viewModel.state.value.genres)
        assertTrue(uiState.isError)
        assertEquals("", uiState.errorMessage)
        assertFalse(uiState.isSuccess)
        assertFalse(uiState.isLoading)
        coVerify(exactly = 1) { movieRepository.fetchGenres() }
    }
}
