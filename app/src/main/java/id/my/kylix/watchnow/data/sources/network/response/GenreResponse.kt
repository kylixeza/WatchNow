package id.my.kylix.watchnow.data.sources.network.response

import id.my.kylix.watchnow.model.Genre
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GenreResponse(
    @SerialName("id") val id: Int?,
    @SerialName("name") val name: String?,
) {
    fun toGenre() = Genre(
        id = id,
        name = name,
    )

}
