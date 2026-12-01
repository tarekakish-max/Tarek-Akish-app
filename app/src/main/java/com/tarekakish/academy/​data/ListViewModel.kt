package com.tarekakish.academy.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * قائمة منشورات مرتبطة بتصنيف واحد أو أكثر (labels)، أو بكل المدونة عندما تكون labels = null.
 * تُعرض النسخة المخزنة فوراً ثم تُحدَّث من الإنترنت.
 */
class ListViewModel(app: Application, private val labels: List<String>?) : AndroidViewModel(app) {

    private val repository = BloggerRepository(app)
    private val _state = MutableStateFlow(ListState())
    val state: StateFlow<ListState> = _state.asStateFlow()
    private var job: Job? = null

    init {
        load()
    }

    fun refresh() {
        load()
    }

    private fun load() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            val keys: List<String?> = labels ?: listOf<String?>(null)

            if (_state.value.posts.isEmpty()) {
                val cached = withContext(Dispatchers.IO) { merge(keys.map { repository.readCache(it) }) }
                if (cached.isNotEmpty()) _state.value = _state.value.copy(posts = cached, loading = false)
            }
            _state.value = _state.value.copy(refreshing = true, error = null, offline = false)

            val results = coroutineScope {
                keys.map { key ->
                    async {
                        runCatching {
                            repository.fetchAll(key).also { fetched ->
                                withContext(Dispatchers.IO) { repository.writeCache(key, fetched) }
                            }
                        }
                    }
                }.awaitAll()
            }

            val fresh = results.mapNotNull { it.getOrNull() }
            if (fresh.isEmpty()) {
                val hasData = _state.value.posts.isNotEmpty()
                _state.value = _state.value.copy(
                    loading = false,
                    refreshing = false,
                    offline = hasData,
                    error = if (hasData) null else "تعذّر تحميل المحتوى. تأكد من اتصالك بالإنترنت ثم أعد المحاولة."
                )
            } else {
                val fallback = withContext(Dispatchers.IO) {
                    keys.indices.filter { results[it].isFailure }.map { repository.readCache(keys[it]) }
                }
                _state.value = _state.value.copy(
                    posts = merge(fresh + fallback),
                    loading = false,
                    refreshing = false,
                    offline = fallback.isNotEmpty()
                )
            }
        }
    }

    private fun merge(lists: List<List<Post>>): List<Post> =
        lists.flatten().distinctBy { it.url }.sortedByDescending { it.time }
}

fun listFactory(app: Application, labels: List<String>?) = viewModelFactory {
    initializer { ListViewModel(app, labels) }
}
