package id.my.kylix.watchnow.base

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import arrow.core.Either
import id.my.kylix.watchnow.data.sources.network.response.BaseResponse
import id.my.kylix.watchnow.util.Success
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException

data class PaginatedResult<out T>(
    val page: Int,
    val totalPages: Int,
    val items: List<T>,
)

abstract class BasePaginationNetworkRequest<ResultType : Any, ResponseType> {

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    protected open val startingPage: Int = STARTING_PAGE_INDEX

    suspend fun run(page: Int = startingPage): Either<Success<PaginatedResult<ResultType>>, Error> =
        coroutineScope {
            preRequest()
            try {
                val httpResponse = createCall(page)

                if (httpResponse.status.isSuccess()) {
                    val responseString = httpResponse.bodyAsText()
                    val (responsePage, totalPages, results) = json.decodeFromString(
                        deserialize(responseString),
                        responseString,
                    )

                    if (results == null) {
                        return@coroutineScope Either.Left(
                            Success(
                                PaginatedResult(
                                    page = responsePage ?: 0,
                                    totalPages = totalPages ?: 0,
                                    items = emptyList(),
                                ),
                            ),
                        )
                    }

                    saveCallResult(results)
                    val domainData = results.map { it.mapResponse() }
                    Either.Left(
                        Success(
                            PaginatedResult(
                                page = responsePage ?: 0,
                                totalPages = totalPages ?: 0,
                                items = domainData,
                            ),
                        ),
                    )
                } else {
                    val backupData = backupCall(page)
                    if (backupData != null) {
                        Either.Left(
                            Success(
                                PaginatedResult(
                                    page = page,
                                    totalPages = page,
                                    items = backupData,
                                ),
                            ),
                        )
                    } else {
                        Either.Right(Error("Something Went Wrong"))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ClientRequestException) {
                e.printStackTrace()
                val errorMessage = runCatching {
                    json.parseToJsonElement(e.response.bodyAsText())
                        .jsonObject["status_message"]?.jsonPrimitive
                        ?.contentOrNull?.ifBlank { null }
                }.getOrNull()
                Either.Right(Error(errorMessage ?: "Request error (${e.response.status.value})"))
            } catch (e: ServerResponseException) {
                e.printStackTrace()
                Either.Right(Error("Server is currently unavailable. Please try again."))
            } catch (e: HttpRequestTimeoutException) {
                e.printStackTrace()
                Either.Right(Error("Connection timed out. Please try again."))
            } catch (e: IOException) {
                e.printStackTrace()
                Either.Right(Error("No internet connection. Please check your network."))
            } catch (e: SerializationException) {
                e.printStackTrace()
                Either.Right(Error("Failed to parse server response."))
            } catch (e: Exception) {
                e.printStackTrace()
                Either.Right(Error(e.localizedMessage ?: "An unexpected error occurred."))
            }
        }

    fun asPagingSource(): PagingSource<Int, ResultType> =
        object : PagingSource<Int, ResultType>() {
            override fun getRefreshKey(state: PagingState<Int, ResultType>): Int? {
                return state.anchorPosition?.let { anchorPosition ->
                    val anchorPage = state.closestPageToPosition(anchorPosition)
                    anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
                }
            }

            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ResultType> {
                val currentPage = params.key ?: startingPage
                return when (val result = run(currentPage)) {
                    is Either.Left -> {
                        val paginated = result.value.data
                        if (paginated == null) {
                            LoadResult.Page(
                                data = emptyList(),
                                prevKey = null,
                                nextKey = null,
                            )
                        } else {
                            LoadResult.Page(
                                data = paginated.items,
                                prevKey = if (paginated.page > startingPage) paginated.page - 1 else null,
                                nextKey = if ((paginated.page < paginated.totalPages) && paginated.items.isNotEmpty()) {
                                    paginated.page + 1
                                } else {
                                    null
                                },
                            )
                        }
                    }
                    is Either.Right -> LoadResult.Error(result.value)
                }
            }
        }

    fun asPagingFlow(
        config: PagingConfig = PagingConfig(DEFAULT_PAGE_SIZE, enablePlaceholders = false),
    ): Flow<PagingData<ResultType>> = Pager(config = config) {
        asPagingSource()
    }.flow

    protected open suspend fun preRequest() {}

    protected abstract suspend fun createCall(page: Int): HttpResponse

    protected abstract fun deserialize(responseJson: String): DeserializationStrategy<BaseResponse<List<ResponseType>>>

    protected abstract suspend fun ResponseType.mapResponse(): ResultType

    protected open suspend fun saveCallResult(data: List<ResponseType>) {}

    protected open suspend fun backupCall(page: Int): List<ResultType>? = null

    companion object {
        const val STARTING_PAGE_INDEX = 1
        const val DEFAULT_PAGE_SIZE = 20
    }
}
