package id.my.kylix.watchnow.data.repositories

import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.testing.ErrorRecovery
import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import arrow.core.Either
import id.my.kylix.watchnow.data.repositories.response.MovieTestFixtures
import id.my.kylix.watchnow.data.sources.network.services.MovieService
import id.my.kylix.watchnow.model.Author
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.model.Video
import id.my.kylix.watchnow.util.Success
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MovieRepositoryImplTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

    private suspend fun withMockRepository(
        responseBody: String,
        statusCode: HttpStatusCode = HttpStatusCode.OK,
        block: suspend (MovieRepositoryImpl) -> Unit,
    ) {
        val mockEngine = MockEngine {
            respond(
                content = responseBody,
                status = statusCode,
                headers = jsonHeaders,
            )
        }
        HttpClient(mockEngine) { expectSuccess = true }.use { client ->
            block(MovieRepositoryImpl(MovieService(client)))
        }
    }

    private suspend fun <T> assertSuccess(
        expected: T,
        call: suspend () -> Either<Success<T>, Error>,
    ) {
        flow { emit(call()) }.test {
            val result = awaitItem()
            assertTrue("Expected Either.Left(Success) but was $result", result is Either.Left)
            assertEquals(expected, (result as Either.Left).value.data)
            awaitComplete()
        }
    }

    private suspend fun <T> assertError(
        expectedMessage: String,
        call: suspend () -> Either<Success<T>, Error>,
    ) {
        flow { emit(call()) }.test {
            val result = awaitItem()
            assertTrue("Expected Either.Right(Error) but was $result", result is Either.Right)
            assertEquals(expectedMessage, (result as Either.Right).value.message)
            awaitComplete()
        }
    }

    private suspend fun <T : Any> assertPagingError(
        expectedMessage: String,
        call: suspend () -> Flow<PagingData<T>>,
    ) {
        var refreshError: Throwable? = null
        call().asSnapshot(
            onError = { loadStates ->
                refreshError = (loadStates.refresh as? LoadState.Error)?.error
                ErrorRecovery.RETURN_CURRENT_SNAPSHOT
            },
        )
        assertNotNull("Expected LoadState.Error to be emitted", refreshError)
        assertEquals(expectedMessage, refreshError?.message)
    }

    @Test
    fun `fetchGenres returns mapped genres on success`() = runTest {
        val expected = listOf(
            Genre(id = 28, name = "Action"),
            Genre(id = 12, name = "Adventure"),
        )

        withMockRepository(MovieTestFixtures.genresSuccessJson) { repository ->
            assertSuccess(expected, repository::fetchGenres)
        }
    }

    @Test
    fun `fetchGenres returns API message on 401 unauthorized`() = runTest {
        withMockRepository(
            responseBody = MovieTestFixtures.unauthorizedErrorJson,
            statusCode = HttpStatusCode.Unauthorized,
        ) { repository ->
            assertError("Invalid API key.", repository::fetchGenres)
        }
    }

    @Test
    fun `fetchGenres returns network error on IOException`() = runTest {
        val movieService = mockk<MovieService>()
        coEvery { movieService.fetchGenres() } throws IOException("No internet")
        val repository = MovieRepositoryImpl(movieService)

        assertError("No internet connection. Please check your network.", repository::fetchGenres)
    }

    @Test
    fun `fetchMoviesByGenre returns mapped movies on success`() = runTest {
        val expected = listOf(
            Movie(
                id = 101,
                title = "Inception",
                overview = "A thief steals corporate secrets.",
                posterPath = "/poster.jpg",
                backdropPath = "/backdrop.jpg",
                releaseDate = "2010-07-16",
                voteAverage = 8.4,
                voteCount = 35000,
                tagline = "Your mind is the scene of the crime.",
                runtime = 148,
                status = "Released",
                genres = listOf(Genre(id = 28, name = "Action")),
                videos = listOf(
                    Video(
                        id = "v1",
                        key = "YoHD9XEInc0",
                        name = "Official Trailer",
                        site = "YouTube",
                        type = "Trailer",
                        official = true,
                    ),
                ),
            ),
        )

        withMockRepository(MovieTestFixtures.moviesByGenreSuccessJson) { repository ->
            val items = repository.fetchMoviesByGenre(genreId = 28, page = 2).asSnapshot()
            assertEquals(expected, items)
        }
    }

    @Test
    fun `fetchMoviesByGenre returns server error on 500 response`() = runTest {
        withMockRepository(
            responseBody = MovieTestFixtures.serverErrorJson,
            statusCode = HttpStatusCode.InternalServerError,
        ) { repository ->
            assertPagingError("Server is currently unavailable. Please try again.") {
                repository.fetchMoviesByGenre(genreId = 28, page = 1)
            }
        }
    }

    @Test
    fun `fetchMoviesByGenre returns parse error on malformed JSON`() = runTest {
        withMockRepository(MovieTestFixtures.MALFORMED_JSON) { repository ->
            assertPagingError("Failed to parse server response.") {
                repository.fetchMoviesByGenre(genreId = 28, page = 1)
            }
        }
    }

    @Test
    fun `fetchMovieDetail returns mapped movie on success`() = runTest {
        val expected = Movie(
            id = 550,
            title = "Fight Club",
            overview = "An insomniac office worker.",
            posterPath = "/fc_poster.jpg",
            backdropPath = "/fc_backdrop.jpg",
            releaseDate = "1999-10-15",
            voteAverage = 8.43,
            voteCount = 29000,
            tagline = "Mischief. Mayhem. Soap.",
            runtime = 139,
            status = "Released",
            genres = listOf(Genre(id = 18, name = "Drama")),
            videos = listOf(
                Video(
                    id = "vid_550",
                    key = "SUXWAEX2jlg",
                    name = "Fight Club Trailer",
                    site = "YouTube",
                    type = "Trailer",
                    official = true,
                ),
            ),
        )

        withMockRepository(MovieTestFixtures.movieDetailSuccessJson) { repository ->
            assertSuccess(expected) { repository.fetchMovieDetail(movieId = 550) }
        }
    }

    @Test
    fun `fetchMovieDetail returns API message on 404 not found`() = runTest {
        withMockRepository(
            responseBody = MovieTestFixtures.notFoundErrorJson,
            statusCode = HttpStatusCode.NotFound,
        ) { repository ->
            assertError("The resource you requested could not be found.") {
                repository.fetchMovieDetail(movieId = 999999)
            }
        }
    }

    @Test
    fun `fetchMovieDetail returns network error on IOException`() = runTest {
        val movieService = mockk<MovieService>()
        coEvery { movieService.fetchMovieDetail(550) } throws IOException("Offline")
        val repository = MovieRepositoryImpl(movieService)

        assertError("No internet connection. Please check your network.") {
            repository.fetchMovieDetail(movieId = 550)
        }
    }

    @Test
    fun `fetchMovieReviews returns mapped reviews on success`() = runTest {
        val expected = listOf(
            Review(
                id = "rev_1",
                author = "John Doe",
                authorDetails = Author(
                    name = "John",
                    username = "johndoe",
                    avatarPath = "/avatar.png",
                    rating = 9.0,
                ),
                content = "Masterpiece!",
                createdAt = "2024-01-15T10:00:00.000Z",
            ),
        )

        withMockRepository(MovieTestFixtures.movieReviewsSuccessJson) { repository ->
            assertSuccess(expected) { repository.fetchMovieReviews(movieId = 550, page = 3) }
        }
    }

    @Test
    fun `fetchMovieReviews returns server error on 500 response`() = runTest {
        withMockRepository(
            responseBody = MovieTestFixtures.serverErrorJson,
            statusCode = HttpStatusCode.InternalServerError,
        ) { repository ->
            assertError("Server is currently unavailable. Please try again.") {
                repository.fetchMovieReviews(movieId = 550, page = 1)
            }
        }
    }

    @Test
    fun `fetchMovieReviews returns parse error on malformed JSON`() = runTest {
        withMockRepository(MovieTestFixtures.MALFORMED_JSON) { repository ->
            assertError("Failed to parse server response.") {
                repository.fetchMovieReviews(movieId = 550, page = 1)
            }
        }
    }
}
