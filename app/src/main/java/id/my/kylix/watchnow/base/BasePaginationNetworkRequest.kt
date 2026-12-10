package id.my.kylix.watchnow.base

import androidx.compose.ui.util.fastMap
import arrow.core.Either
import id.my.kylix.watchnow.model.BaseResponse
import id.my.kylix.watchnow.util.Success
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json

abstract class BasePaginationNetworkRequest<ResultType, ResponseType> {

    suspend fun run(page: Int): Either<Success<ResultType>, Error> = coroutineScope {
        preRequest()
        try {
            val httpResponse = createCall()

            val baseStringOf = httpResponse.bodyAsText()
            val baseResponseOf = Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            }.decodeFromString(deserialize(baseStringOf), baseStringOf)
            if (httpResponse.status.value in 200..299) {

                if (baseResponseOf.results == null) return@coroutineScope Either.Left(Success(null))

                val pageResponse = createPaginationCall(page)
                val pageString = pageResponse.bodyAsText()
                val pageBaseResponse = Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                }.decodeFromString(deserialize(pageString), pageString)

                val results = if (pageResponse.status.value in 200..299 && pageBaseResponse.results != null) {
                    pageBaseResponse.results.mapResponse()
                } else {
                    throw Exception("Something Went Wrong")
                }

                saveCallResult(results)
                Either.Left(Success(results))
            } else {
                val backupData = backupCall()
                if (backupData != null) Either.Left(Success(backupData)) else Either.Right(Error("Something Went Wrong"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Either.Right(Error(e.message ?: "Unknown error"))
        }
    }

    protected open suspend fun preRequest() {}

    protected abstract suspend fun createCall(): HttpResponse

    protected abstract suspend fun createPaginationCall(page: Int): HttpResponse

    protected abstract fun deserialize(responseJson: String): DeserializationStrategy<BaseResponse<ResponseType>>

    protected abstract suspend fun ResponseType.mapResponse(): ResultType

    protected abstract fun List<ResultType>.flattenDeferredResult(): ResultType

    protected open suspend fun saveCallResult(data: ResultType) { }

    protected open suspend fun backupCall(): ResultType? { return null }

}