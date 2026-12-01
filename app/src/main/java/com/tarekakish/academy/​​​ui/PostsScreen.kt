package com.tarekakish.academy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarekakish.academy.data.FavoritesViewModel
import com.tarekakish.academy.data.ListViewModel
import com.tarekakish.academy.data.Post

@Composable
fun PostsScreen(
    title: String,
    vm: ListViewModel,
    favVm: FavoritesViewModel,
    extraLink: Pair<String, String>?,
    onBack: () -> Unit,
    onOpenPost: (Post) -> Unit,
    onOpenUrl: (String, String) -> Unit
) {
    val state by vm.state.collectAsState()
    val favorites by favVm.items.collectAsState()
    val favoriteUrls = remember(favorites) { favorites.map { it.url }.toSet() }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = title, onBack = onBack)

        RefreshBox(state = state, onRefresh = { vm.refresh() }, modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (extraLink != null) {
                    item {
                        AppCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onOpenUrl(extraLink.first, extraLink.second) }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("馃殌", fontSize = 26.sp)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = extraLink.second,
                                    color = AppColors.Gold,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (state.offline) item { OfflineBanner() }

                val error = state.error
                when {
                    state.loading -> item { LoadingBox() }
                    error != null -> item {
                        EmptyState(
                            emoji = "馃摗",
                            title = "賱丕 賷賵噩丿 丕鬲氐丕賱",
                            message = error,
                            actionText = "廿毓丕丿丞 丕賱賲丨丕賵賱丞",
                            onAction = { vm.refresh() }
                        )
                    }
                    state.posts.isEmpty() -> item {
                        EmptyState(
                            emoji = "馃摥",
                            title = "賱丕 鬲賵噩丿 賲賳卮賵乇丕鬲 賴賳丕 亘毓丿",
                            message = "爻賷馗賴乇 丕賱賲丨鬲賵賶 鬲賱賯丕卅賷丕賸 賮賵乇 賳卮乇賴 賮賷 丕賱賲丿賵賳丞. 丕爻丨亘 賱賱兀爻賮賱 賱賱鬲丨丿賷孬."
                        )
                    }
                    else -> {
                        item {
                            Text(
                                text = "${state.posts.size} 賲賳卮賵乇",
                                color = AppColors.TextDim,
                                fontSize = 13.sp
                            )
                        }
                        items(state.posts, key = { it.url }) { post ->
                            PostCard(
                                post = post,
                                isFavorite = post.url in favoriteUrls,
                                onClick = { onOpenPost(post) },
                                onToggleFavorite = { favVm.toggle(post) }
                            )
                        }
                    }
                }
            }
        }
    }
}
