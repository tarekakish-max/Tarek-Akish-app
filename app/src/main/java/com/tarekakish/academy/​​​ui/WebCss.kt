package com.tarekakish.academy.ui

import org.json.JSONObject

/**
 * CSS خفيف يُحقن داخل صفحات المدونة لإخفاء الترويسة والتذييل (يوجد بدلاً منها شريط التطبيق).
 * إن غيّرت قالب المدونة وظهرت عناصر زائدة، أضف محدّداتها (selectors) هنا فقط.
 */
object WebCss {
    private val css = """
        #navbar, #navbar-iframe, .Navbar, .navbar-iframe,
        body > header, body > nav, body > footer,
        .site-header, .site-footer, .site-nav,
        #header-wrapper, .header-outer, .footer-outer,
        #backToTop, .back-to-top {
            display: none !important;
        }
        html, body {
            margin-top: 0 !important;
            padding-top: 0 !important;
        }
    """.trimIndent()

    /** سكربت يضيف وسم style مرة واحدة فقط لكل صفحة. */
    val injectionScript: String =
        "(function(){try{var id='__tarek_app_css';if(document.getElementById(id))return;" +
            "var s=document.createElement('style');s.id=id;s.textContent=" + JSONObject.quote(css) + ";" +
            "(document.head||document.documentElement).appendChild(s);}catch(e){}})();"
}
