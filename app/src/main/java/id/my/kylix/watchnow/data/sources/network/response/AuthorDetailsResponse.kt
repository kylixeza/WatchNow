package id.my.kylix.watchnow.data.sources.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthorDetailsResponse(
    @SerialName("name") val name: String?,
    @SerialName("username") val username: String?,
    @SerialName("avatar_path") val avatarPath: String?,
    @SerialName("rating") val rating: Double?,
)
