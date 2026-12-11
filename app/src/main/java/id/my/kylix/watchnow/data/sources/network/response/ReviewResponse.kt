package id.my.kylix.watchnow.data.sources.network.response

import id.my.kylix.watchnow.model.Review
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReviewResponse(
    @SerialName("id") val id: String?,
    @SerialName("author") val author: String?,
    @SerialName("author_details") val authorDetails: AuthorResponse?,
    @SerialName("content") val content: String?,
    @SerialName("created_at") val createdAt: String?,
) {
    fun toReview() = Review(
        id = id,
        author = author,
        authorDetails = authorDetails?.toAuthor(),
        content = content,
        createdAt = createdAt
    )
}
