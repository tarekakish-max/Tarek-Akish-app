package com.tarekakish.academy.ui

import android.app.Application
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tarekakish.academy.data.Catalog
import com.tarekakish.academy.data.FavoritesViewModel
import com.tarekakish.academy.data.ListViewModel
import com.tarekakish.academy.data.Post
import com.tarekakish.academy.data.listFactory

private object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val ABOUT = "about"
    const val SECTION = "section/{id}"
    const val POSTS = "posts?title={title}&labels={labels}"
    const val READER = "reader?url={url}&title={title}"

    fun section(id: String) = "section/" + Uri.encode(id)

    fun posts(title: String, labels: List<String>?) =
        "posts?title=" + Uri.encode(title) + "&labels=" + Uri.encode(labels?.joinToString("|").orEmpty())

    fun reader(url: String, title: String) =
        "reader?url=" + Uri.encode(url) + "&title=" + Uri.encode(title)
}

private class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "الرئيسية", Icons.Filled.Home),
    BottomItem(Routes.FAVORITES, "المفضلة", Icons.Filled.Favorite),
    BottomItem(Routes.ABOUT, "تواصل وحول", Icons.Filled.Info)
)

@Composable
fun TarekApp() {
    val app = LocalContext.current.applicationContext as Application
    // يبدأ تحميل المنشورات فوراً أثناء شاشة البداية
    val allVm: ListViewModel = viewModel(key = "all", factory = listFactory(app, null))
    val favVm: FavoritesViewModel = viewModel()
    var showSplash by rememberSaveable { mutableStateOf(true) }

    Box(
        Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        MainShell(allVm, favVm)
        AnimatedVisibility(visible = showSplash, exit = fadeOut()) {
            SplashScreen(onFinished = { showSplash = false })
        }
    }
}

@Composable
private fun MainShell(allVm: ListViewModel, favVm: FavoritesViewModel) {
    val app = LocalContext.current.applicationContext as Application
    val nav = rememberNavController()
    val backEntry by nav.currentBackStackEntryAsState()
    val route = backEntry?.destination?.route
    val showBottomBar = route == Routes.HOME || route == Routes.FAVORITES || route == Routes.ABOUT

    val openPost: (Post) -> Unit = { post -> nav.navigate(Routes.reader(post.url, post.title)) }
    val openUrl: (String, String) -> Unit = { url, title -> nav.navigate(Routes.reader(url, title)) }
    val openSection: (String) -> Unit = { id -> nav.navigate(Routes.section(id)) }
    val openPosts: (String, List<String>?) -> Unit = { title, labels -> nav.navigate(Routes.posts(title, labels)) }

    Scaffold(
        containerColor = AppColors.Bg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = AppColors.Card) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = route == item.route,
                            onClick = { nav.navigateTop(item.route) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AppColors.Bg,
                                selectedTextColor = AppColors.Gold,
                                indicatorColor = AppColors.Gold,
                                unselectedIconColor = AppColors.TextDim,
                                unselectedTextColor = AppColors.TextDim
                            )
                        )
                    }
                }
            }
        }
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    allVm = allVm,
                    favVm = favVm,
                    onOpenSection = openSection,
                    onOpenPosts = openPosts,
                    onOpenPost = openPost
                )
            }

            composable(
                route = Routes.SECTION,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                SectionScreen(
                    sectionId = entry.arguments?.getString("id").orEmpty(),
                    allVm = allVm,
                    onBack = { nav.popBackStack() },
                    onOpenSection = openSection,
                    onOpenPosts = openPosts
                )
            }

            composable(
                route = Routes.POSTS,
                arguments = listOf(
                    navArgument("title") { type = NavType.StringType; defaultValue = "" },
                    navArgument("labels") { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                val title = entry.arguments?.getString("title").orEmpty()
                val labels = entry.arguments?.getString("labels").orEmpty()
                    .split("|")
                    .filter { it.isNotBlank() }
                    .ifEmpty { null }
                val vm: ListViewModel = if (labels == null) {
                    allVm
                } else {
                    viewModel(key = "posts:" + labels.joinToString("|"), factory = listFactory(app, labels))
                }
                val extraLink = if (labels == listOf(Catalog.TOOLS_LABEL)) {
                    Catalog.TOOLS_PAGE to "عرض صفحة الأدوات التفاعلية كاملة"
                } else {
                    null
                }
                PostsScreen(
                    title = title,
                    vm = vm,
                    favVm = favVm,
                    extraLink = extraLink,
                    onBack = { nav.popBackStack() },
                    onOpenPost = openPost,
                    onOpenUrl = openUrl
                )
            }

            composable(
                route = Routes.READER,
                arguments = listOf(
                    navArgument("url") { type = NavType.StringType; defaultValue = "" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                val url = entry.arguments?.getString("url").orEmpty()
                val title = entry.arguments?.getString("title").orEmpty()
                val favorites by favVm.items.collectAsState()
                val post = allVm.state.value.posts.firstOrNull { it.url == url }
                    ?: Post(url, title, "", emptyList(), 0L)
                ReaderScreen(
                    url = url,
                    title = title,
                    isFavorite = favorites.any { it.url == url },
                    onToggleFavorite = { favVm.toggle(post) },
                    onBack = { nav.popBackStack() }
                )
            }

            composable(Routes.FAVORITES) {
                FavoritesScreen(favVm = favVm, onOpenPost = openPost)
            }

            composable(Routes.ABOUT) {
                AboutScreen(onOpenPage = openUrl)
            }
        }
    }
}

private fun NavHostController.navigateTop(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
