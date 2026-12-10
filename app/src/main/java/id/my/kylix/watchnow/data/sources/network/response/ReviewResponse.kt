package id.my.kylix.watchnow.data.sources.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReviewResponse(
    @SerialName("id") val id: String?,
    @SerialName("author") val author: String?,
    @SerialName("author_details") val authorDetails: AuthorResponse?,
    @SerialName("content") val content: String?,
    @SerialName("created_at") val createdAt: String?,
)
