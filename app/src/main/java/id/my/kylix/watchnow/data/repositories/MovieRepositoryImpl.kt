package id.my.kylix.watchnow.data.repositories

import androidx.compose.ui.util.fastMap
import arrow.core.Either
import id.my.kylix.watchnow.base.BasePaginationNetworkRequest
import id.my.kylix.watchnow.data.sources.network.response.BaseResponse
import id.my.kylix.watchnow.data.sources.network.response.GenreListResponse
import id.my.kylix.watchnow.data.sources.network.services.MovieService
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.util.Success
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.DeserializationStrategy

class MovieRepositoryImpl(
    private val movieService: MovieService
): MovieRepository {

    override suspend fun fetchGenres(): Either<Success<List<Genre>>, Error> {
        return object : BasePaginationNetworkRequest<List<Genre>, GenreListResponse>() {
            override suspend fun createCall(): HttpResponse {
                return movieService.fetchGenres()
            }

            override fun deserialize(responseJson: String): DeserializationStrategy<BaseResponse<GenreListResponse>> {
                return BaseResponse.serializer(GenreListResponse.serializer())
            }

            override suspend fun GenreListResponse.mapResponse(): List<Genre> {
                return this.genres?.fastMap { it.toGenre() } ?: emptyList()
            }
        }.run()
    }

    override suspend fun fetchMoviesByGenre(
        genreId: Int,
        page: Int
    ): Either<Success<List<Movie>>, Error> {
        TODO("Not yet implemented")
    }

    override suspend fun fetchMovieDetail(movieId: Int): Either<Success<Movie>, Error> {
        TODO("Not yet implemented")
    }

    override suspend fun fetchMovieReviews(
        movieId: Int,
        page: Int
    ): Either<Success<List<Review>>, Error> {
        TODO("Not yet implemented")
    }

}