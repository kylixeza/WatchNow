package id.my.kylix.watchnow.data.sources.network.response

import id.my.kylix.watchnow.model.Author
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthorResponse(
    @SerialName("name") val name: String?,
    @SerialName("username") val username: String?,
    @SerialName("avatar_path") val avatarPath: String?,
    @SerialName("rating") val rating: Double?,
) {
    fun toAuthor() = Author(
        name = name,
        username = username,
        avatarPath = avatarPath,
        rating = rating
    )
}
