package id.co.traspac.newsstoryapps.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import id.co.traspac.newsstoryapps.domain.Article
import id.co.traspac.newsstoryapps.R
import id.co.traspac.newsstoryapps.viewmodel.NewsViewModel

internal val categories = mapOf(
    "all" to "Semua", "general" to "Umum", "business" to "Bisnis",
    "entertainment" to "Hiburan", "health" to "Kesehatan", "science" to "Sains",
    "sports" to "Olahraga", "technology" to "Teknologi"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScaffold(
    title: String,
    back: (() -> Unit)? = null,
    menu: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (back == null) menu() else {
                        IconButton(onClick = back) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = "Kembali"
                            )
                        }
                    }
                }
            )
        },
        content = content
    )
}

@Composable
fun NewsHome(
    category: String,
    model: NewsViewModel<Article>,
    select: (String) -> Unit,
    sources: () -> Unit,
    openArticle: (Article) -> Unit
) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(drawer.currentValue) {
        if (drawer.isClosed) expanded = false
    }

    fun closeMenu(action: () -> Unit) {
        scope.launch {
            drawer.close()
            action()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(drawerState = drawer) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
                    NavigationDrawerItem(
                        label = { Text("Sumber") },
                        selected = false,
                        onClick = { closeMenu(sources) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Kategori") },
                        selected = false,
                        onClick = { expanded = !expanded },
                        modifier = Modifier.semantics {
                            stateDescription = if (expanded) "Terbuka" else "Tertutup"
                        },
                        badge = {
                            Icon(
                                painterResource(R.drawable.ic_expand_more),
                                contentDescription = null,
                                modifier = Modifier.rotate(if (expanded) 180f else 0f)
                            )
                        }
                    )
                    if (expanded) {
                        categories.forEach { (id, name) ->
                            NavigationDrawerItem(
                                label = { Text(name) },
                                selected = category == id,
                                onClick = { closeMenu { select(id) } },
                                modifier = Modifier.padding(start = 24.dp)
                            )
                        }
                    }
                }
            }
        }
    ) {
        NewsList(
            title = if (category == "all") "Berita utama" else categories.getValue(category),
            placeholder = "Cari berita",
            model = model,
            listKey = category,
            menu = {
                IconButton(onClick = { scope.launch { drawer.open() } }) {
                    Icon(painterResource(R.drawable.ic_menu), contentDescription = "Menu")
                }
            }
        ) { article ->
            NewsRow(article.title, article.date, article.image) { openArticle(article) }
        }
    }
}

@Composable
fun NewsRow(title: String, subtitle: String, image: String? = null, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (image != null) {
                AsyncImage(
                    model = image,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.medium)
                )
            } else {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Text(title.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle, Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun <T> NewsList(
    title: String,
    placeholder: String,
    model: NewsViewModel<T>,
    back: (() -> Unit)? = null,
    menu: @Composable () -> Unit = {},
    listKey: String = "default",
    row: @Composable (T) -> Unit
) {
    val state by model.state.collectAsStateWithLifecycle()
    val list = key(listKey) { rememberLazyListState() }
    NewsScaffold(title, back, menu) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp).imePadding()) {
            OutlinedTextField(
                value = state.query,
                onValueChange = model::search,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(placeholder) },
                singleLine = true
            )
            LazyColumn(
                state = list,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(state.items) { row(it) }
                item {
                    val error = state.error
                    when {
                        error != null -> Retry(error) { model.loadMore() }
                        state.loading -> CircularProgressIndicator()
                        state.hasNext -> LaunchedEffect(state.items.size) { model.loadMore() }
                        state.items.isEmpty() -> Text("Tidak ada hasil.")
                    }
                }
            }
        }
    }
}

@Composable
fun Retry(message: String, retry: () -> Unit) {
    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message)
        TextButton(onClick = retry) { Text("Coba lagi") }
    }
}
