package id.my.kylix.watchnow.data.sources.network.services

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class MovieService(
    private val client: HttpClient
) {

    suspend fun fetchGenres() = client.get("genre/movie/list")

    suspend fun fetchMoviesByGenre(
        genreId: Int,
        page: Int,
    ) = client.get("discover/movie") {
        parameter("with_genres", genreId)
        parameter("page", page)
    }

    suspend fun fetchMovieDetail(
        movieId: Int,
    ) = client.get("movie/$movieId") {
        parameter("append_to_response", "videos")
    }

    suspend fun fetchMovieReviews(
        movieId: Int,
        page: Int,
    ) = client.get("movie/$movieId/reviews") {
        parameter("page", page)
    }
}