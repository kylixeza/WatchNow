package id.my.kylix.watchnow.base

import arrow.core.Either
import id.my.kylix.watchnow.data.sources.network.response.BaseResponse
import id.my.kylix.watchnow.util.Success
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException

abstract class BasePaginationNetworkRequest<ResultType, ResponseType> {

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun run(): Either<Success<ResultType>, Error> {
        preRequest()
        try {
            val httpResponse = createCall()

            val baseStringOf = httpResponse.bodyAsText()

            val baseResponseOf = json.decodeFromString(deserialize(baseStringOf), baseStringOf)
            if (httpResponse.status.value in 200..299) {
                if (baseResponseOf.results == null) {
                    return Either.Left(Success(null))
                }
                saveCallResult(baseResponseOf.results)

                val domainData = baseResponseOf.results.mapResponse()
                return Either.Left(Success(domainData))
            } else {
                val backupData = backupCall()
                return if (backupData != null) Either.Left(Success(backupData)) else Either.Right(Error("Something Went Wrong"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ClientRequestException) {
            e.printStackTrace()
            val errorMessage = json.parseToJsonElement(e.response.bodyAsText())
                .jsonObject["status_message"]?.jsonPrimitive
                ?.contentOrNull?.ifBlank { null }
            return Either.Right(Error(errorMessage ?: "Request error (${e.response.status.value})"))
        } catch (e: ServerResponseException) {
            e.printStackTrace()
            return Either.Right(Error("Server is currently unavailable. Please try again."))
        } catch (e: HttpRequestTimeoutException) {
            e.printStackTrace()
            return Either.Right(Error("Connection timed out. Please try again."))
        } catch (e: IOException) {
            e.printStackTrace()
            return Either.Right(Error("No internet connection. Please check your network."))
        } catch (e: SerializationException) {
            e.printStackTrace()
            return Either.Right(Error("Failed to parse server response."))
        } catch (e: Exception) {
            e.printStackTrace()
            return Either.Right(Error(e.localizedMessage ?: "An unexpected error occurred."))
        }
    }

    protected open suspend fun preRequest() {}

    protected abstract suspend fun createCall(): HttpResponse

    protected abstract fun deserialize(responseJson: String): DeserializationStrategy<BaseResponse<ResponseType>>

    protected abstract suspend fun ResponseType.mapResponse(): ResultType

    protected open suspend fun saveCallResult(data: ResponseType) { }

    protected open suspend fun backupCall(): ResultType? { return null }

}
