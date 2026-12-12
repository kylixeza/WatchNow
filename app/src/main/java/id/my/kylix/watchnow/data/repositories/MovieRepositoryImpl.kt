package id.my.kylix.watchnow.data.repositories

import androidx.compose.ui.util.fastMap
import androidx.paging.PagingData
import arrow.core.Either
import id.my.kylix.watchnow.base.BaseNetworkRequest
import id.my.kylix.watchnow.base.BasePaginationNetworkRequest
import id.my.kylix.watchnow.data.sources.network.response.BaseResponse
import id.my.kylix.watchnow.data.sources.network.response.GenreListResponse
import id.my.kylix.watchnow.data.sources.network.response.MovieResponse
import id.my.kylix.watchnow.data.sources.network.response.ReviewResponse
import id.my.kylix.watchnow.data.sources.network.services.MovieService
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.util.Success
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer

class MovieRepositoryImpl(
    private val movieService: MovieService
): MovieRepository {

    override suspend fun fetchGenres(): Either<Success<List<Genre>>, Error> {
        return object : BaseNetworkRequest<List<Genre>, GenreListResponse>() {
            override suspend fun createCall(): HttpResponse {
                return movieService.fetchGenres()
            }

            override fun deserialize(responseJson: String): DeserializationStrategy<GenreListResponse> {
                return GenreListResponse.serializer()
            }

            override suspend fun GenreListResponse.mapResponse(): List<Genre> {
                return this.genres?.fastMap { it.toGenre() }.orEmpty()
            }
        }.run()
    }

    override suspend fun fetchMoviesByGenre(
        genreId: Int,
        page: Int
    ): Flow<PagingData<Movie>> {
        return object : BasePaginationNetworkRequest<Movie, MovieResponse>() {
            override suspend fun createCall(page: Int): HttpResponse {
                return movieService.fetchMoviesByGenre(genreId, page)
            }

            override fun deserialize(responseJson: String): DeserializationStrategy<BaseResponse<List<MovieResponse>>> {
                return BaseResponse.serializer(ListSerializer(MovieResponse.serializer()))
            }

            override suspend fun MovieResponse.mapResponse(): Movie {
                return toMovie()
            }

        }.asPagingFlow()
    }

    override suspend fun fetchMovieDetail(movieId: Int): Either<Success<Movie>, Error> {
        return object : BaseNetworkRequest<Movie, MovieResponse>() {
            override suspend fun createCall(): HttpResponse {
                return movieService.fetchMovieDetail(movieId)
            }

            override fun deserialize(responseJson: String): DeserializationStrategy<MovieResponse> {
                return MovieResponse.serializer()
            }

            override suspend fun MovieResponse.mapResponse(): Movie {
                return this.toMovie()
            }
        }.run()
    }

    override suspend fun fetchMovieReviews(
        movieId: Int,
        page: Int
    ): Either<Success<List<Review>>, Error> {
        return object : BasePaginationNetworkRequest<Review, ReviewResponse>() {
            override suspend fun createCall(page: Int): HttpResponse {
                return movieService.fetchMovieReviews(movieId, page)
            }

            override fun deserialize(responseJson: String): DeserializationStrategy<BaseResponse<List<ReviewResponse>>> {
                return BaseResponse.serializer(ListSerializer(ReviewResponse.serializer()))
            }

            override suspend fun ReviewResponse.mapResponse(): Review {
                return toReview()
            }

        }.run(page).mapLeft { Success(it.data?.items) }
    }
}
