package id.my.kylix.watchnow.data.repositories.response

internal object MovieTestFixtures {

    val genresSuccessJson = """
        {
            "page": 1,
            "total_pages": 1,
            "results": {
                "genres": [
                    { "id": 28, "name": "Action" },
                    { "id": 12, "name": "Adventure" }
                ]
            }
        }
    """.trimIndent()

    val moviesByGenreSuccessJson = """
        {
            "page": 2,
            "total_pages": 10,
            "results": [
                {
                    "id": 101,
                    "title": "Inception",
                    "tagline": "Your mind is the scene of the crime.",
                    "overview": "A thief steals corporate secrets.",
                    "poster_path": "/poster.jpg",
                    "backdrop_path": "/backdrop.jpg",
                    "release_date": "2010-07-16",
                    "runtime": 148,
                    "vote_average": 8.4,
                    "vote_count": 35000,
                    "status": "Released",
                    "genres": [
                        { "id": 28, "name": "Action" }
                    ],
                    "videos": {
                        "page": 1,
                        "total_pages": 1,
                        "results": [
                            {
                                "id": "v1",
                                "key": "YoHD9XEInc0",
                                "name": "Official Trailer",
                                "site": "YouTube",
                                "type": "Trailer",
                                "official": true
                            }
                        ]
                    }
                }
            ]
        }
    """.trimIndent()

    val movieDetailSuccessJson = """
        {
            "id": 550,
            "title": "Fight Club",
            "tagline": "Mischief. Mayhem. Soap.",
            "overview": "An insomniac office worker.",
            "poster_path": "/fc_poster.jpg",
            "backdrop_path": "/fc_backdrop.jpg",
            "release_date": "1999-10-15",
            "runtime": 139,
            "vote_average": 8.43,
            "vote_count": 29000,
            "status": "Released",
            "genres": [
                { "id": 18, "name": "Drama" }
            ],
            "videos": {
                "page": 1,
                "total_pages": 1,
                "results": [
                    {
                        "id": "vid_550",
                        "key": "SUXWAEX2jlg",
                        "name": "Fight Club Trailer",
                        "site": "YouTube",
                        "type": "Trailer",
                        "official": true
                    }
                ]
            }
        }
    """.trimIndent()

    val movieReviewsSuccessJson = """
        {
            "page": 3,
            "total_pages": 5,
            "results": [
                {
                    "id": "rev_1",
                    "author": "John Doe",
                    "author_details": {
                        "name": "John",
                        "username": "johndoe",
                        "avatar_path": "/avatar.png",
                        "rating": 9.0
                    },
                    "content": "Masterpiece!",
                    "created_at": "2024-01-15T10:00:00.000Z"
                }
            ]
        }
    """.trimIndent()

    val unauthorizedErrorJson = """
        {
            "status_code": 7,
            "status_message": "Invalid API key."
        }
    """.trimIndent()

    val notFoundErrorJson = """
        {
            "status_code": 34,
            "status_message": "The resource you requested could not be found."
        }
    """.trimIndent()

    val serverErrorJson = """
        {
            "status_message": "Internal error"
        }
    """.trimIndent()

    const val MALFORMED_JSON = "{ invalid json"
}
