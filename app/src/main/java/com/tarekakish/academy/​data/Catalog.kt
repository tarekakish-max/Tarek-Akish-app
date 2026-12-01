package com.tarekakish.academy.data

/**
 * خريطة أقسام المنصة وتصنيفات بلوجر الفعلية.
 * عند إضافة صف أو قسم جديد في المدونة يكفي تعديل هذا الملف فقط.
 */
object Catalog {
    const val BASE_URL = "https://tarekakish.blogspot.com"
    const val WHATSAPP_NUMBER = "963933418014"
    const val PHONE_DIAL = "+963933418014"
    const val TOOLS_LABEL = "أدوات"

    val TOOLS_PAGE = "$BASE_URL/p/tools.html"
    val ABOUT_PAGE = "$BASE_URL/p/blog-page_360.html"
    val PRIVACY_PAGE = "$BASE_URL/p/blog-page_07.html"
    val TERMS_PAGE = "$BASE_URL/p/blog-page.html"

    private fun kindCategory(kind: String, prefixes: List<String>, extra: List<String> = emptyList()): Category {
        val (emoji, title) = when (kind) {
            "نوطات" -> "📄" to "نوطات"
            "رقمي" -> "💻" to "رقمي"
            "اختبارات" -> "✍️" to "اختبارات"
            else -> "⚛️" to "فيزياء"
        }
        return Category(title, emoji, prefixes.map { "$it-$kind" } + extra)
    }

    private fun grade(
        id: String,
        badge: String,
        title: String,
        subtitle: String,
        prefix: String,
        physicsExtra: List<String> = emptyList()
    ) = Section(
        id = id,
        title = title,
        subtitle = subtitle,
        badge = badge,
        categories = listOf(
            kindCategory("نوطات", listOf(prefix)),
            kindCategory("رقمي", listOf(prefix)),
            kindCategory("اختبارات", listOf(prefix)),
            kindCategory("فيزياء", listOf(prefix), physicsExtra)
        )
    )

    private fun topic(
        id: String,
        badge: String,
        title: String,
        subtitle: String,
        prefixes: List<String>
    ) = Section(
        id = id,
        title = title,
        subtitle = subtitle,
        badge = badge,
        categories = listOf("نوطات", "رقمي", "اختبارات").map { kindCategory(it, prefixes) }
    )

    val grades: List<Section> = listOf(
        // في المدونة وسم قديم "السابع-فيزياء،" بفاصلة زائدة، أُضيف هنا ليظهر المنشور
        grade("g7", "7", "الصف السابع", "أساسيات الرياضيات", "السابع", listOf("السابع-فيزياء،")),
        grade("g8", "8", "الصف الثامن", "بناء الأساس", "الثامن"),
        grade("g9", "9", "الصف التاسع", "التحضير للثانوي", "التاسع"),
        grade("g10", "10", "الصف العاشر", "بداية الثانوية", "العاشر"),
        grade("g11", "11", "الحادي عشر", "الاستعداد للبكالوريا", "الحادي-عشر"),
        grade("g12", "🎓", "الثالث الثانوي", "البكالوريا", "الثالث-الثانوي")
    )

    val games: Section = Section(
        id = "games",
        title = "الألعاب التعليمية",
        subtitle = "من الصف الرابع للبكالوريا",
        badge = "🎮",
        categories = listOf(
            Category("ألعاب الحساب", "🎯", listOf("ألعاب-الحساب"), "جمع، طرح، ضرب، قسمة — صف 4 ← بكالوريا"),
            Category("ألعاب الجبر", "🧮", listOf("ألعاب-الجبر"), "معادلات ومتغيرات — صف 7 ← بكالوريا"),
            Category("ألعاب الهندسة", "📐", listOf("ألعاب-الهندسة"), "أشكال وزوايا ومساحات — صف 4 ← بكالوريا"),
            Category("ألعاب المنطق", "🧩", listOf("ألعاب-المنطق"), "ألغاز وأنماط واستنتاجات — صف 4 ← 9"),
            Category("تحدي السرعة", "⚡", listOf("ألعاب-السرعة"), "اختبر سرعة بديهتك — صف 4 ← بكالوريا")
        )
    )

    // في المدونة تصنيفات قديمة بصيغ مختلفة ("التابع-..." و"معادلات-...") ضُمّت إلى نفس البند
    private val specializedChildren: List<Section> = listOf(
        topic("tawabi", "📐", "التوابع", "عائلة التوابع وتطبيقاتها", listOf("التوابع", "التابع")),
        topic("equations", "✏️", "المعادلات", "حل المعادلات بأنواعها", listOf("المعادلات", "معادلات")),
        topic("probability", "🎲", "الاحتمالات", "رياضيات الصدفة والاحتمال", listOf("الاحتمالات")),
        topic("university", "🎓", "المواد الجامعية", "دروس المستوى الجامعي", listOf("المواد-الجامعية"))
    )

    val specialized: Section = Section(
        id = "specialized",
        title = "المواد المتخصصة",
        subtitle = "التوابع، المعادلات، الاحتمالات، المواد الجامعية",
        badge = "🎯",
        children = specializedChildren
    )

    private val everySection: List<Section> =
        grades + games + specialized + specializedChildren

    fun find(id: String): Section? = everySection.firstOrNull { it.id == id }

    fun countFor(posts: List<Post>, labels: Collection<String>): Int {
        val set = labels.toSet()
        return posts.count { post -> post.labels.any { it in set } }
    }

    fun isInternalHost(host: String): Boolean = host.contains("tarekakish.blogspot.")

    fun isInternalUrl(url: String): Boolean = try {
        isInternalHost(java.net.URI(url).host.orEmpty())
    } catch (e: Exception) {
        false
    }

    /** تحويل اسم التصنيف إلى نص مقروء: "الثالث-الثانوي-نوطات" ← "الثالث الثانوي · نوطات". */
    fun prettyLabel(label: String): String {
        val clean = label.trim().trimEnd('،', ',')
        for (kind in listOf("نوطات", "رقمي", "اختبارات", "فيزياء")) {
            if (clean.endsWith("-$kind")) {
                return clean.removeSuffix("-$kind").replace('-', ' ') + " · " + kind
            }
        }
        return clean.replace('-', ' ')
    }
}
