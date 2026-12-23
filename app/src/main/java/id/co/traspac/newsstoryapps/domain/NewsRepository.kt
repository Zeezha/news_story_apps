package id.co.traspac.newsstoryapps.domain

data class Source(val id: String, val name: String, val description: String)
data class Article(val title: String, val url: String, val date: String, val image: String?)
data class Page<T>(val items: List<T>, val hasNext: Boolean)

interface NewsRepository {
    suspend fun sources(category: String): List<Source>
    suspend fun headlines(category: String?, query: String, page: Int): Page<Article>
    suspend fun articles(source: String, query: String, page: Int): Page<Article>
}

class FindSources(private val repository: NewsRepository, private val category: String) {
    private var sources: List<Source>? = null

    suspend operator fun invoke(query: String, page: Int): Page<Source> {
        val all = sources ?: repository.sources(category).also { sources = it }
        val matches = all.filter { it.name.contains(query.trim(), ignoreCase = true) }
        val size = 10
        return Page(matches.drop((page - 1) * size).take(size), matches.size > page * size)
    }
}
