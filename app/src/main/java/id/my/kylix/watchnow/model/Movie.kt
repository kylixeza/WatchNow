package id.my.kylix.watchnow.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String,
    val backdropPath: String,
    val releaseDate: String,
    val voteAverage: Double,
    val voteCount: Int,
    val tagline: String = "",
    val runtime: Int = 0,
    val status: String = "",
    val genres: List<Genre> = emptyList(),
    val videos: List<Video> = emptyList(),
)
