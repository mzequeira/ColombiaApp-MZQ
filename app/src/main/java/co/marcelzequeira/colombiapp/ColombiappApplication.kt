package co.marcelzequeira.colombiapp

import android.app.Application
import co.marcelzequeira.colombiapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ColombiappApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ColombiappApplication)
            modules(appModule)
        }
    }
}
