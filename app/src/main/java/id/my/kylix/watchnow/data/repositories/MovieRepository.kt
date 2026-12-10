package id.my.kylix.watchnow.data.repositories

import arrow.core.Either
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.util.Success

interface MovieRepository {
    suspend fun fetchGenres(): Either<Success<List<Genre>>, Error>
    suspend fun fetchMoviesByGenre(genreId: Int, page: Int): Either<Success<List<Movie>>, Error>
    suspend fun fetchMovieDetail(movieId: Int): Either<Success<Movie>, Error>
    suspend fun fetchMovieReviews(movieId: Int, page: Int): Either<Success<List<Review>>, Error>
}