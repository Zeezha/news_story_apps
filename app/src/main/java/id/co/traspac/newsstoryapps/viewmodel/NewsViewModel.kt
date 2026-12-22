package id.co.traspac.newsstoryapps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.co.traspac.newsstoryapps.domain.Page
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class NewsState<T>(
    val query: String = "",
    val items: List<T> = emptyList(),
    val loading: Boolean = false,
    val hasNext: Boolean = true,
    val error: String? = null
)

class NewsViewModel<T>(
    private val key: (T) -> String,
    private val load: suspend (String, Int) -> Page<T>
) : ViewModel() {
    private val mutableState = MutableStateFlow(NewsState<T>())
    val state = mutableState.asStateFlow()
    private var nextPage = 1
    private var request: Job? = null

    init {
        loadMore()
    }

    fun search(query: String) {
        if (query == state.value.query) return
        request?.cancel()
        nextPage = 1
        mutableState.value = NewsState(query = query)
        loadMore(debounce = true)
    }

    fun loadMore(debounce: Boolean = false) {
        val previous = state.value
        if (previous.loading || !previous.hasNext) return
        mutableState.value = previous.copy(loading = true, error = null)
        request = viewModelScope.launch {
            if (debounce) delay(400)
            try {
                val result = load(previous.query, nextPage)
                ensureActive()
                nextPage++
                mutableState.value = previous.copy(
                    items = (previous.items + result.items).distinctBy(key),
                    hasNext = result.hasNext,
                    error = null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                mutableState.value = previous.copy(error = e.userMessage())
            }
        }
    }

    private fun Exception.userMessage() = when (this) {
        is HttpException -> when (code()) {
            401, 403 -> "Periksa API key dan izin akun NewsAPI."
            426 -> "Batas artikel untuk paket ini tercapai."
            429 -> "Kuota permintaan habis. Coba lagi nanti."
            else -> "Layanan berita bermasalah (${code()})."
        }
        is IOException -> "Gagal terhubung. Periksa koneksi internet."
        else -> "Data berita tidak dapat dibaca."
    }
}
