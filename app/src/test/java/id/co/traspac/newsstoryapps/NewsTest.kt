package id.co.traspac.newsstoryapps

import id.co.traspac.newsstoryapps.data.*
import id.co.traspac.newsstoryapps.domain.FindSources
import id.co.traspac.newsstoryapps.domain.Page
import id.co.traspac.newsstoryapps.viewmodel.NewsViewModel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsTest {
    private val api = FakeApi()
    private val repository = NewsRepositoryImpl(api)

    @Before
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun cleanup() = Dispatchers.resetMain()

    @Test
    fun sourceSearchUsesEntireCategoryAndCachesIt() = runTest {
        val sources = FindSources(repository, "general")
        assertTrue(sources("", 1).hasNext)
        assertEquals(2, sources("", 2).items.size)
        assertFalse(sources("", 2).hasNext)
        assertEquals("12", sources(" NEWS 12 ", 1).items.single().id)
        assertTrue(sources("missing", 1).items.isEmpty())
        assertEquals(1, api.calls)
    }

    @Test
    fun articlePageExcludesRemovedAndInvalidLinks() = runTest {
        val page = repository.articles("bbc-news", "  ", 1)
        assertNull(api.query)
        assertEquals("News", page.items.single().title)
        assertTrue(page.hasNext)
        assertFalse(repository.articles("bbc-news", " science ", 2).hasNext)
        assertEquals("science", api.query)
    }

    @Test
    fun retryKeepsPreviousItemsAndRetriesSamePage() = runTest {
        val pages = mutableListOf<Int>()
        val model = NewsViewModel<String>({ it }) { _, page ->
            pages.add(page)
            if (pages.size == 2) throw IOException()
            Page(if (page == 1) listOf("a") else listOf("a", "b"), page == 1)
        }
        model.loadMore()
        advanceUntilIdle()
        model.loadMore()
        advanceUntilIdle()
        assertNotNull(model.state.value.error)
        assertEquals(listOf("a"), model.state.value.items)
        model.loadMore()
        advanceUntilIdle()
        model.loadMore()
        advanceUntilIdle()
        assertNull(model.state.value.error)
        assertEquals(listOf("a", "b"), model.state.value.items)
        assertEquals(listOf(1, 2, 2), pages)
    }

    @Test
    fun rapidSearchOnlyLoadsLastQuery() = runTest {
        val requests = mutableListOf<String>()
        val model = NewsViewModel<String>({ it }) { query, page ->
            requests.add("$query/$page")
            Page(listOf(query), false)
        }
        advanceUntilIdle()
        model.search("a")
        model.search("android")
        advanceUntilIdle()
        assertEquals(listOf("/1", "android/1"), requests)
        assertEquals(listOf("android"), model.state.value.items)
    }

    @Test
    fun homeLoadsHeadlinesWithoutSelectingSource() = runTest {
        val page = repository.headlines(null, "", 1)
        assertEquals("Headline", page.items.single().title)
        assertFalse(page.hasNext)
        assertEquals(0, api.calls)
    }

    private class FakeApi : NewsApi {
        var calls = 0
        var query: String? = null

        override suspend fun headlines(
            category: String?, query: String?, page: Int, size: Int, country: String
        ) = ArticleResponse(1, listOf(ArticleDto("Headline", "https://example.com", null, null)))

        override suspend fun sources(category: String?): SourceResponse {
            calls++
            return SourceResponse((1..12).map { SourceDto("$it", "News $it", null) })
        }

        override suspend fun articles(
            source: String, query: String?, page: Int, size: Int, sort: String
        ): ArticleResponse {
            this.query = query
            return ArticleResponse(21, listOf(
                ArticleDto("News", "https://example.com/news", null, null),
                ArticleDto("[Removed]", "https://example.com", null, null),
                ArticleDto("Invalid", "javascript:alert(1)", null, null)
            ))
        }
    }
}
