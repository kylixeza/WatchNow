package id.my.kylix.watchnow.data.sources.network.response

import id.my.kylix.watchnow.model.Video
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VideoResponse(
    @SerialName("id") val id: String?,
    @SerialName("key") val key: String?,
    @SerialName("name") val name: String?,
    @SerialName("site") val site: String?,
    @SerialName("type") val type: String?,
    @SerialName("official") val official: Boolean?,
) {
    fun toVideo() = Video(
        id = id,
        key = key,
        name = name,
        site = site,
        type = type,
        official = official
    )
}
