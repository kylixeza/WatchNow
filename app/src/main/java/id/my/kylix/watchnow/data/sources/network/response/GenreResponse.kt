package id.my.kylix.watchnow.data.sources.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GenreResponse(
    @SerialName("id") val id: Int?,
    @SerialName("name") val name: String?,
)
