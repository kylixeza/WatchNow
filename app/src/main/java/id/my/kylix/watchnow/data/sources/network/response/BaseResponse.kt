package id.my.kylix.watchnow.data.sources.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    @SerialName("page") val page: Int?,
    @SerialName("total_pages") val totalPages: Int?,
    @SerialName("results") val results: T?,
)
