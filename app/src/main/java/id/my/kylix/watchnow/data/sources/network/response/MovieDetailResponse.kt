package id.my.kylix.watchnow.data.sources.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailResponse(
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
    @SerialName("videos") val videos: BaseResponse<VideoItemResponse>?,
)
