package id.my.kylix.watchnow.ui

import id.my.kylix.watchnow.model.Author
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.model.Video

internal object MovieDummyFixtures {

    fun genre(
        id: Int? = 28,
        name: String? = "Action",
    ) = Genre(
        id = id,
        name = name,
    )

    fun genres() = listOf(
        genre(id = 28, name = "Action"),
        genre(id = 12, name = "Adventure"),
    )

    fun video(
        id: String? = "v1",
        key: String? = "YoHD9XEInc0",
        name: String? = "Official Trailer",
        site: String? = "YouTube",
        type: String? = "Trailer",
        official: Boolean? = true,
    ) = Video(
        id = id,
        key = key,
        name = name,
        site = site,
        type = type,
        official = official,
    )

    fun movie(
        id: Int? = 101,
        title: String? = "Inception",
        overview: String? = "A thief steals corporate secrets.",
        posterPath: String? = "/poster.jpg",
        backdropPath: String? = "/backdrop.jpg",
        releaseDate: String? = "2010-07-16",
        voteAverage: Double? = 8.4,
        voteCount: Int? = 35000,
        tagline: String? = "Your mind is the scene of the crime.",
        runtime: Int? = 148,
        status: String? = "Released",
        genres: List<Genre>? = listOf(genre(id = 28, name = "Action")),
        videos: List<Video>? = listOf(video()),
    ) = Movie(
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
        genres = genres,
        videos = videos,
    )

    fun moviesByGenre() = listOf(movie())

    fun movieDetail(
        id: Int? = 550,
        title: String? = "Fight Club",
        overview: String? = "An insomniac office worker.",
        posterPath: String? = "/fc_poster.jpg",
        backdropPath: String? = "/fc_backdrop.jpg",
        releaseDate: String? = "1999-10-15",
        voteAverage: Double? = 8.43,
        voteCount: Int? = 29000,
        tagline: String? = "Mischief. Mayhem. Soap.",
        runtime: Int? = 139,
        status: String? = "Released",
        genres: List<Genre>? = listOf(genre(id = 18, name = "Drama")),
        videos: List<Video>? = listOf(
            video(
                id = "vid_550",
                key = "SUXWAEX2jlg",
                name = "Fight Club Trailer",
            ),
        ),
    ) = Movie(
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
        genres = genres,
        videos = videos,
    )

    fun author(
        name: String? = "John",
        username: String? = "johndoe",
        avatarPath: String? = "/avatar.png",
        rating: Double? = 9.0,
    ) = Author(
        name = name,
        username = username,
        avatarPath = avatarPath,
        rating = rating,
    )

    fun review(
        id: String? = "rev_1",
        author: String? = "John Doe",
        authorDetails: Author? = author(),
        content: String? = "Masterpiece!",
        createdAt: String? = "2024-01-15T10:00:00.000Z",
    ) = Review(
        id = id,
        author = author,
        authorDetails = authorDetails,
        content = content,
        createdAt = createdAt,
    )

    fun movieReviews() = listOf(review())
}
