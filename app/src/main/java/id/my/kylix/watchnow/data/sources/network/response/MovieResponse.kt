package id.my.kylix.watchnow.data.sources.network.response

import androidx.compose.ui.util.fastMap
import id.my.kylix.watchnow.model.Movie
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieResponse(
    @SerialName("id") val id: Int?,
    @SerialName("title") val title: String?,
    @SerialName("tagline") val tagline: String?,
    @SerialName("overview") val overview: String?,
    @SerialName("poster_path") val posterPath: String?,
    @SerialName("backdrop_path") val backdropPath: String?,
    @SerialName("release_date") val releaseDate: String?,
    @SerialName("runtime") val runtime: Int?,
    @SerialName("vote_average") val voteAverage: Double?,
    @SerialName("vote_count") val voteCount: Int?,
    @SerialName("status") val status: String?,
    @SerialName("genres") val genres: List<GenreResponse>?,
    @SerialName("videos") val videos: BaseResponse<List<VideoResponse>>?,
) {
    fun toMovie() = Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        tagline = tagline,
        runtime = runtime,
        status = status,
        genres = genres?.fastMap { it.toGenre() },
        videos = videos?.results?.fastMap { it.toVideo() }
    )
}
