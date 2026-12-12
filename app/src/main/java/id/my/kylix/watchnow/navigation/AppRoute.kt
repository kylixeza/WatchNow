package id.my.kylix.watchnow.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute : NavKey {
    @Serializable
    data object Home : AppRoute

    @Serializable
    data class Movies(
        val genreId: Int,
        val genreName: String,
    ) : AppRoute

    @Serializable
    data class Detail(
        val movieId: Int,
    ) : AppRoute
}
