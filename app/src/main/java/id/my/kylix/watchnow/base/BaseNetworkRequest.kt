package id.my.kylix.watchnow.base

import arrow.core.Either
import id.my.kylix.watchnow.util.Success
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json

abstract class BaseNetworkRequest<ResultType, ResponseType> {

    suspend fun run(): Either<Success<ResultType>, Error> = coroutineScope {
        preRequest()
        try {
            val httpResponse = createCall()

            if (httpResponse.status.value in 200..299) {
                val responseString = httpResponse.bodyAsText()
                val json = Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                }
                val response = json.decodeFromString(deserialize(responseString), responseString)
                    ?: return@coroutineScope Either.Left(Success(null))

                val result = response.mapResponse()
                saveCallResult(result)
                Either.Left(Success(result))
            } else {
                val backupData = backupCall()
                if (backupData != null) {
                    Either.Left(Success(backupData))
                } else {
                    Either.Right(Error("Something Went Wrong"))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            Either.Right(Error(e.message ?: "Unknown error"))
        }
    }

    protected open suspend fun preRequest() {}

    protected abstract suspend fun createCall(): HttpResponse

    protected abstract fun deserialize(responseJson: String): DeserializationStrategy<ResponseType>

    protected abstract suspend fun ResponseType.mapResponse(): ResultType

    protected open suspend fun saveCallResult(data: ResultType) {}

    protected open suspend fun backupCall(): ResultType? = null
}
