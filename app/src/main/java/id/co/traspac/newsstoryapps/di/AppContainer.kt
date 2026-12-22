package id.co.traspac.newsstoryapps.di

import id.co.traspac.newsstoryapps.data.NewsApi
import id.co.traspac.newsstoryapps.data.NewsRepositoryImpl
import id.co.traspac.newsstoryapps.domain.NewsRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(key: String) {
    private val client = OkHttpClient.Builder()
        .followRedirects(false)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("X-Api-Key", key)
                .build()
            chain.proceed(request)
        }.build()

    private val api = Retrofit.Builder()
        .baseUrl("https://newsapi.org/v2/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NewsApi::class.java)

    val repository: NewsRepository = NewsRepositoryImpl(api)
}
