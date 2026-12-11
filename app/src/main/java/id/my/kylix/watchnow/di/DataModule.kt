package id.my.kylix.watchnow.di

import id.my.kylix.watchnow.BuildConfig
import id.my.kylix.watchnow.data.repositories.MovieRepository
import id.my.kylix.watchnow.data.repositories.MovieRepositoryImpl
import id.my.kylix.watchnow.data.sources.network.services.MovieService
import id.my.kylix.watchnow.data.sources.network.util.defaultContentNegotiation
import id.my.kylix.watchnow.data.sources.network.util.defaultLogging
import id.my.kylix.watchnow.data.sources.network.util.defaultRequest
import id.my.kylix.watchnow.data.sources.network.util.defaultRetries
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import org.koin.dsl.module
import org.koin.dsl.onClose

private const val TIMEOUT_MILLIS = 30_000

val networkModule = module {
    single {
        HttpClient(Android) {
            expectSuccess = true
            engine {
                connectTimeout = TIMEOUT_MILLIS
                socketTimeout = TIMEOUT_MILLIS
            }
            defaultRequest()
            defaultContentNegotiation()
            defaultRetries()
            if (BuildConfig.DEBUG) {
                defaultLogging()
            }
        }
    } onClose {
        it?.close()
    }

    single { MovieService(get()) }
}

val repositoryModule = module {
    single<MovieRepository> {
        MovieRepositoryImpl(get())
    }
}
