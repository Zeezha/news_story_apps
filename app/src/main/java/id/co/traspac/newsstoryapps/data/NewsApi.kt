package id.co.traspac.newsstoryapps.data

import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET("top-headlines/sources")
    suspend fun sources(@Query("category") category: String?): SourceResponse

    @GET("top-headlines")
    suspend fun headlines(
        @Query("category") category: String?,
        @Query("q") query: String?,
        @Query("page") page: Int,
        @Query("pageSize") size: Int,
        @Query("country") country: String = "us"
    ): ArticleResponse

    @GET("everything")
    suspend fun articles(
        @Query("sources") source: String,
        @Query("q") query: String?,
        @Query("page") page: Int,
        @Query("pageSize") size: Int,
        @Query("sortBy") sort: String = "publishedAt"
    ): ArticleResponse
}

data class SourceResponse(val sources: List<SourceDto>?)
data class SourceDto(val id: String?, val name: String?, val description: String?)
data class ArticleResponse(val totalResults: Int, val articles: List<ArticleDto>?)
data class ArticleDto(
    val title: String?,
    val url: String?,
    val publishedAt: String?,
    val urlToImage: String?
)
