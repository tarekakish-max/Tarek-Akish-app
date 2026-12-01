package com.tarekakish.academy.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/** المفضلة: تُحفظ محلياً على الجهاز. */
class FavoritesViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    private val _items = MutableStateFlow(load())
    val items: StateFlow<List<Post>> = _items.asStateFlow()

    fun toggle(post: Post) {
        val current = _items.value
        _items.value = if (current.any { it.url == post.url }) {
            current.filterNot { it.url == post.url }
        } else {
            listOf(post) + current
        }
        prefs.edit().putString(KEY, postsToJson(_items.value).toString()).apply()
    }

    private fun load(): List<Post> = try {
        postsFromJson(JSONArray(prefs.getString(KEY, "[]") ?: "[]"))
    } catch (e: Exception) {
        emptyList()
    }

    private companion object {
        const val KEY = "items"
    }
}
