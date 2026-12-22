package id.co.traspac.newsstoryapps

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import id.co.traspac.newsstoryapps.domain.*
import id.co.traspac.newsstoryapps.ui.theme.NewsStoryAppsTheme
import org.junit.Rule
import org.junit.Test

class NewsFlowTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun selectSourceAndSearchArticles() {
        val repository = object : NewsRepository {
            override suspend fun sources(category: String) =
                listOf(Source("bbc-news", "BBC News", category))

            override suspend fun articles(source: String, query: String, page: Int): Page<Article> {
                val article = Article("Android news", "https://example.com", "", null)
                return Page(listOf(article).filter { it.title.contains(query) }, false)
            }
        }
        compose.setContent { NewsStoryAppsTheme { NewsApp(repository) } }
        compose.onNodeWithText("General").performClick()
        compose.onNodeWithText("BBC News").performClick()
        compose.onNodeWithText("Android news").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput("missing")
        compose.waitUntil(5000) {
            compose.onAllNodesWithText("Tidak ada hasil.").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Kembali").performClick()
        compose.onNodeWithText("BBC News").assertIsDisplayed()
    }
}
