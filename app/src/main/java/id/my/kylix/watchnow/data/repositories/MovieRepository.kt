package id.my.kylix.watchnow.data.repositories

import androidx.paging.PagingData
import arrow.core.Either
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.util.Success
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun fetchGenres(): Either<Success<List<Genre>>, Error>
    suspend fun fetchMoviesByGenre(genreId: Int, page: Int): Flow<PagingData<Movie>>
    suspend fun fetchMovieDetail(movieId: Int): Either<Success<Movie>, Error>
    suspend fun fetchMovieReviews(movieId: Int, page: Int): Either<Success<List<Review>>, Error>
}