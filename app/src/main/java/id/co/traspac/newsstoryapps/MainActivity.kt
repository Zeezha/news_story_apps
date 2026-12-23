package id.co.traspac.newsstoryapps

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.co.traspac.newsstoryapps.domain.Article
import id.co.traspac.newsstoryapps.domain.FindSources
import id.co.traspac.newsstoryapps.domain.NewsRepository
import id.co.traspac.newsstoryapps.domain.Source
import id.co.traspac.newsstoryapps.ui.ArticleScreen
import id.co.traspac.newsstoryapps.ui.NewsHome
import id.co.traspac.newsstoryapps.ui.categories
import id.co.traspac.newsstoryapps.ui.NewsList
import id.co.traspac.newsstoryapps.ui.NewsRow
import id.co.traspac.newsstoryapps.ui.theme.NewsStoryAppsTheme
import id.co.traspac.newsstoryapps.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as NewsApplication).container.repository
        setContent {
            NewsStoryAppsTheme { NewsApp(repository) }
        }
    }
}

@Composable
internal fun NewsApp(repository: NewsRepository) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.navigateUp() }
    val openArticle: (Article) -> Unit = { nav.navigate("reader/${Uri.encode(it.url)}") }
    NavHost(nav, startDestination = "home") {
        composable("home") {
            var category by rememberSaveable { mutableStateOf("all") }
            val model = viewModel<NewsViewModel<Article>>(key = category) {
                val filter = category.takeUnless { it == "all" }
                NewsViewModel(Article::url) { query, page -> repository.headlines(filter, query, page) }
            }
            NewsHome(
                category = category,
                model = model,
                select = { category = it },
                sources = { nav.navigate("sources/$category") },
                openArticle = openArticle
            )
        }
        composable("sources/{category}") { entry ->
            val category = requireNotNull(entry.arguments?.getString("category"))
            val model = viewModel<NewsViewModel<Source>> {
                NewsViewModel(Source::id, FindSources(repository, category)::invoke)
            }
            val title = if (category == "all") "Semua sumber" else "Sumber · ${categories.getValue(category)}"
            NewsList(title, "Cari sumber berita", model, back) {
                NewsRow(it.name, it.description) {
                    nav.navigate("articles/${Uri.encode(it.id)}/${Uri.encode(it.name)}")
                }
            }
        }
        composable("articles/{id}/{name}") { entry ->
            val id = requireNotNull(entry.arguments?.getString("id"))
            val title = entry.arguments?.getString("name").orEmpty()
            val model = viewModel<NewsViewModel<Article>> {
                NewsViewModel(Article::url) { query, page -> repository.articles(id, query, page) }
            }
            NewsList(title, "Cari artikel", model, back) {
                NewsRow(it.title, it.date, it.image) { openArticle(it) }
            }
        }
        composable("reader/{url}") { entry ->
            ArticleScreen(requireNotNull(entry.arguments?.getString("url")), back)
        }
    }
}
