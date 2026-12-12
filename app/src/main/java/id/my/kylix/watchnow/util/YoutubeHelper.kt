package id.my.kylix.watchnow.util

import id.my.kylix.watchnow.model.Video
fun selectPrimaryTrailer(videos: List<Video>?): Video? {
    val youtubeVideos = videos.orEmpty().filter { video ->
        video.site.equals("YouTube", ignoreCase = true) && !video.key.isNullOrBlank()
    }
    if (youtubeVideos.isEmpty()) return null

    return youtubeVideos.firstOrNull {
        it.type.equals("Trailer", ignoreCase = true) && it.official == true
    } ?: youtubeVideos.firstOrNull {
        it.type.equals("Trailer", ignoreCase = true)
    } ?: youtubeVideos.firstOrNull {
        it.type.equals("Teaser", ignoreCase = true) && it.official == true
    } ?: youtubeVideos.first()
}

fun youtubeThumbnailUrl(videoKey: String): String =
    "https://img.youtube.com/vi/$videoKey/hqdefault.jpg"
