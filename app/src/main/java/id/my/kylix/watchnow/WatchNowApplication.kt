package id.my.kylix.watchnow

import android.app.Application
import id.my.kylix.watchnow.di.networkModule
import id.my.kylix.watchnow.di.repositoryModule
import id.my.kylix.watchnow.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class WatchNowApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.DEBUG else Level.NONE)
            androidContext(this@WatchNowApplication)
            modules(
                networkModule,
                repositoryModule,
                viewModelModule,
            )
        }
    }
}
