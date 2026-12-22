package id.co.traspac.newsstoryapps

import android.app.Application
import id.co.traspac.newsstoryapps.di.AppContainer

class NewsApplication : Application() {
    val container by lazy { AppContainer(BuildConfig.NEWS_API_KEY) }
}
