package com.tarekakish.academy.data

import org.json.JSONArray
import org.json.JSONObject

fun postsToJson(posts: List<Post>): JSONArray {
    val array = JSONArray()
    posts.forEach { post ->
        array.put(
            JSONObject()
                .put("url", post.url)
                .put("title", post.title)
                .put("summary", post.summary)
                .put("time", post.time)
                .put("labels", JSONArray(post.labels))
        )
    }
    return array
}

fun postsFromJson(array: JSONArray): List<Post> {
    val out = ArrayList<Post>(array.length())
    for (i in 0 until array.length()) {
        val o = array.optJSONObject(i) ?: continue
        val labelsArray = o.optJSONArray("labels")
        val labels = ArrayList<String>()
        if (labelsArray != null) {
            for (j in 0 until labelsArray.length()) labels.add(labelsArray.optString(j))
        }
        val url = o.optString("url")
        if (url.isBlank()) continue
        out.add(Post(url, o.optString("title"), o.optString("summary"), labels, o.optLong("time")))
    }
    return out
}
