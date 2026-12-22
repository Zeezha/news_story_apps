package id.co.traspac.newsstoryapps.data

import id.co.traspac.newsstoryapps.domain.Article
import id.co.traspac.newsstoryapps.domain.NewsRepository
import id.co.traspac.newsstoryapps.domain.Page
import id.co.traspac.newsstoryapps.domain.Source
import java.net.URI

class NewsRepositoryImpl(private val api: NewsApi) : NewsRepository {
    override suspend fun sources(category: String): List<Source> =
        checkNotNull(api.sources(category).sources).mapNotNull {
            if (it.id.isNullOrBlank() || it.name.isNullOrBlank()) null
            else Source(it.id, it.name, it.description.orEmpty())
        }.distinctBy { it.id }.sortedBy { it.name.lowercase() }

    override suspend fun articles(source: String, query: String, page: Int): Page<Article> {
        val size = 20
        val result = api.articles(source, query.trim().ifBlank { null }, page, size)
        val rows = checkNotNull(result.articles)
        val articles = rows.mapNotNull {
            if (it.title.isNullOrBlank() || it.title == "[Removed]") return@mapNotNull null
            val url = it.url ?: return@mapNotNull null
            val uri = runCatching { URI(url) }.getOrNull()
            if (uri?.scheme != "https" || uri.host == null) return@mapNotNull null
            Article(it.title, url, it.publishedAt.orEmpty().take(10), it.urlToImage)
        }
        return Page(articles, rows.isNotEmpty() && page * size < result.totalResults)
    }
}
