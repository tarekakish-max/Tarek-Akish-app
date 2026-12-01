package com.tarekakish.academy.data

/** منشور واحد مسحوب من تغذية بلوجر. */
data class Post(
    val url: String,
    val title: String,
    val summary: String,
    val labels: List<String>,
    val time: Long
)

/** تصنيف (Label) أو أكثر من تصنيفات بلوجر يُعرض كبند واحد. */
data class Category(
    val title: String,
    val emoji: String,
    val labels: List<String>,
    val note: String = ""
)

/** قسم رئيسي (صف دراسي، ألعاب، مادة متخصصة...). */
data class Section(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val categories: List<Category> = emptyList(),
    val children: List<Section> = emptyList()
) {
    val allLabels: Set<String>
        get() = (categories.flatMap { it.labels } + children.flatMap { it.allLabels }).toSet()
}

/** حالة قائمة المنشورات في الواجهة. */
data class ListState(
    val posts: List<Post> = emptyList(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val offline: Boolean = false,
    val error: String? = null
)
