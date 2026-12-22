package id.co.traspac.newsstoryapps.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import id.co.traspac.newsstoryapps.viewmodel.NewsViewModel

private val categories = listOf(
    "General", "Business", "Entertainment", "Health", "Science", "Sports", "Technology"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScaffold(title: String, back: (() -> Unit)? = null, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (back != null) TextButton(onClick = back) { Text("Kembali") }
                }
            )
        },
        content = content
    )
}

@Composable
fun Categories(select: (String) -> Unit) {
    NewsScaffold("Kategori berita") { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories) { name ->
                NewsRow(name, "") { select(name.lowercase()) }
            }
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
            Text("›", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun <T> NewsList(
    title: String,
    placeholder: String,
    model: NewsViewModel<T>,
    back: () -> Unit,
    row: @Composable (T) -> Unit
) {
    val state by model.state.collectAsStateWithLifecycle()
    val list = rememberLazyListState()
    NewsScaffold(title, back) { padding ->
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
