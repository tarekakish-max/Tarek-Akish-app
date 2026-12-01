package com.tarekakish.academy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tarekakish.academy.data.FavoritesViewModel
import com.tarekakish.academy.data.Post

@Composable
fun FavoritesScreen(favVm: FavoritesViewModel, onOpenPost: (Post) -> Unit) {
    val favorites by favVm.items.collectAsState()

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = "المفضلة")
        if (favorites.isEmpty()) {
            EmptyState(
                emoji = "💛",
                title = "لا توجد عناصر في المفضلة",
                message = "اضغط على القلب بجانب أي درس أو اختبار أو لعبة ليظهر هنا ويسهل الرجوع إليه."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.url }) { post ->
                    PostCard(
                        post = post,
                        isFavorite = true,
                        onClick = { onOpenPost(post) },
                        onToggleFavorite = { favVm.toggle(post) }
                    )
                }
            }
        }
    }
}
