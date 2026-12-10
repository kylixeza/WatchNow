package id.my.kylix.watchnow.model

import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    val page: Int,
    val totalPages: Int,
    val results: T?,
)
