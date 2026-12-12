package id.my.kylix.watchnow.util

import java.util.Locale
import kotlin.math.round

fun formatReleaseYear(releaseDate: String?): String? {
    val candidate = releaseDate?.trim()?.takeIf { it.length >= 4 }?.take(4) ?: return null
    return candidate.takeIf { it.all(Char::isDigit) }
}

fun formatRuntime(runtimeMinutes: Int?): String? {
    if (runtimeMinutes == null || runtimeMinutes <= 0) return null
    val hours = runtimeMinutes / 60
    val minutes = runtimeMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}

fun formatRating(voteAverage: Double?): String? {
    if (voteAverage == null || !voteAverage.isFinite() || voteAverage <= 0.0) return null
    return String.format(Locale.US, "%.1f", voteAverage)
}

fun formatReviewRating(rating: Double?): String? {
    if (rating == null || !rating.isFinite() || rating <= 0.0) return null
    val rounded = round(rating * 10.0) / 10.0
    val formatted = if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", rounded)
    }
    return "$formatted/10"
}
