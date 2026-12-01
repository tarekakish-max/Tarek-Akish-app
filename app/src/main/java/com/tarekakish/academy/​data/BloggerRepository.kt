package com.tarekakish.academy.data

import android.content.Context
import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * سحب المنشورات من تغذية بلوجر JSON مع تخزين محلي (Cache) للعمل دون إنترنت.
 *
 * يستخدم تغذية "summary" الخفيفة (تحتوي ملخصاً فقط) بدل "default" الثقيلة التي تحمل
 * كود المختبرات التفاعلية كاملاً، وإن فشلت يعود تلقائياً إلى "default".
 */
class BloggerRepository(context: Context) {

    private val cacheDir = File(context.filesDir, "feed_cache").apply { mkdirs() }

    private class Page(val posts: List<Post>, val total: Int)

    // ───────────────────────── التخزين المحلي ─────────────────────────

    private fun cacheFile(label: String?): File =
        File(cacheDir, if (label == null) "all.json" else "label_${label.hashCode()}.json")

    fun readCache(label: String?): List<Post> = try {
        val file = cacheFile(label)
        if (file.exists()) postsFromJson(JSONArray(file.readText())) else emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    fun writeCache(label: String?, posts: List<Post>) {
        try {
            cacheFile(label).writeText(postsToJson(posts).toString())
        } catch (_: Exception) {
        }
    }

    // ───────────────────────── الشبكة ─────────────────────────

    /** يجلب كل منشورات التصنيف (أو كل المدونة إن كان label = null) صفحة بعد صفحة. */
    suspend fun fetchAll(label: String?): List<Post> = withContext(Dispatchers.IO) {
        val result = ArrayList<Post>()
        var start = 1
        while (start <= MAX_POSTS) {
            val page = fetchPage(label, start)
            result.addAll(page.posts)
            start += PAGE_SIZE
            if (page.posts.isEmpty() || page.posts.size < PAGE_SIZE || result.size >= page.total) break
        }
        result.distinctBy { it.url }.sortedByDescending { it.time }
    }

    private fun fetchPage(label: String?, start: Int): Page {
        val suffix = if (label == null) "" else "/-/" + encode(label)
        var failure: Exception? = null
        for (kind in listOf("summary", "default")) {
            try {
                val url = "$BASE/feeds/posts/$kind$suffix?alt=json&max-results=$PAGE_SIZE&start-index=$start"
                return parseFeed(httpGet(url))
            } catch (e: Exception) {
                failure = e
            }
        }
        throw failure ?: IOException("feed unavailable")
    }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 25_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "TarekAcademyApp/1.0 (Android)")
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("HTTP $code")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(label: String): String =
        URLEncoder.encode(label, "UTF-8").replace("+", "%20")

    // ───────────────────────── التحليل ─────────────────────────

    private fun parseFeed(body: String): Page {
        val feed = JSONObject(body).getJSONObject("feed")
        val total = feed.optJSONObject("openSearch\$totalResults")?.optString("\$t")?.toIntOrNull() ?: 0
        val entries = feed.optJSONArray("entry") ?: return Page(emptyList(), total)
        val posts = ArrayList<Post>(entries.length())

        for (i in 0 until entries.length()) {
            val entry = entries.getJSONObject(i)

            var url = ""
            val links = entry.optJSONArray("link")
            if (links != null) {
                for (j in 0 until links.length()) {
                    val link = links.getJSONObject(j)
                    if (link.optString("rel") == "alternate") {
                        url = link.optString("href")
                        break
                    }
                }
            }
            if (url.isBlank()) continue

            val title = entry.optJSONObject("title")?.optString("\$t").orEmpty().trim()

            val labels = ArrayList<String>()
            val categories = entry.optJSONArray("category")
            if (categories != null) {
                for (j in 0 until categories.length()) {
                    val term = categories.getJSONObject(j).optString("term")
                    if (term.isNotBlank()) labels.add(term)
                }
            }

            val rawSummary = entry.optJSONObject("summary")?.optString("\$t")
                ?: entry.optJSONObject("content")?.optString("\$t")
                ?: ""

            posts.add(
                Post(
                    url = url.replace("http://", "https://"),
                    title = title.ifBlank { "بدون عنوان" },
                    summary = cleanText(rawSummary).take(220),
                    labels = labels,
                    time = parseTime(entry.optJSONObject("published")?.optString("\$t"))
                )
            )
        }
        return Page(posts, total)
    }

    private fun cleanText(raw: String): String {
        if (raw.isBlank()) return ""
        val withoutCode = SCRIPT_STYLE.replace(raw, " ")
        val withoutTags = TAGS.replace(withoutCode, " ").take(1500)
        val decoded = Html.fromHtml(withoutTags, Html.FROM_HTML_MODE_LEGACY).toString()
        return WHITESPACE.replace(decoded, " ").trim()
    }

    private fun parseTime(value: String?): Long {
        if (value.isNullOrBlank()) return 0L
        for (pattern in listOf("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX")) {
            try {
                return SimpleDateFormat(pattern, Locale.US).parse(value)?.time ?: 0L
            } catch (_: Exception) {
            }
        }
        return 0L
    }

    private companion object {
        const val BASE = Catalog.BASE_URL
        const val PAGE_SIZE = 100
        const val MAX_POSTS = 1000
        val SCRIPT_STYLE = Regex("<(script|style)[\\s\\S]*?</\\1>", RegexOption.IGNORE_CASE)
        val TAGS = Regex("<[^>]*>")
        val WHITESPACE = Regex("\\s+")
    }
}
