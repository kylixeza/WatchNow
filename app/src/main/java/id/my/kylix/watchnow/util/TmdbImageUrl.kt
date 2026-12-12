package id.my.kylix.watchnow.util

import id.my.kylix.watchnow.BuildConfig

object TmdbImageUrl {
    fun poster(path: String?): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}w500$it" }

    fun backdrop(path: String?): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}w780$it" }

    fun avatar(path: String?): String? =
        path?.takeIf { it.isNotBlank() }?.let {
            if (it.startsWith("/http")) it.removePrefix("/") else "${BuildConfig.TMDB_IMAGE_BASE_URL}w185$it"
        }
}