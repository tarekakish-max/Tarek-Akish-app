package com.tarekakish.academy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarekakish.academy.data.Catalog
import com.tarekakish.academy.data.FavoritesViewModel
import com.tarekakish.academy.data.ListViewModel
import com.tarekakish.academy.data.Post
import com.tarekakish.academy.util.normalizeArabic

private class Tile(
    val badge: String,
    val title: String,
    val subtitle: String,
    val count: Int?,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    allVm: ListViewModel,
    favVm: FavoritesViewModel,
    onOpenSection: (String) -> Unit,
    onOpenPosts: (String, List<String>?) -> Unit,
    onOpenPost: (Post) -> Unit
) {
    val state by allVm.state.collectAsState()
    val favorites by favVm.items.collectAsState()
    val favoriteUrls = remember(favorites) { favorites.map { it.url }.toSet() }
    var query by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current

    val index = remember(state.posts) {
        state.posts.map { post ->
            post to normalizeArabic(post.title + " " + post.labels.joinToString(" ") + " " + post.summary)
        }
    }
    val results = remember(query, index) {
        val terms = normalizeArabic(query).split(" ").filter { it.isNotBlank() }
        if (terms.isEmpty()) emptyList()
        else index.filter { entry -> terms.all { entry.second.contains(it) } }.map { it.first }
    }

    val extras = listOf(
        Tile("馃И", "丕賱兀丿賵丕鬲 丕賱鬲賮丕毓賱賷丞", "鬲購丨丿賻賾孬 鬲賱賯丕卅賷丕賸 賲賳 丕賱賲丿賵賳丞", Catalog.countFor(state.posts, listOf(Catalog.TOOLS_LABEL))) {
            onOpenPosts("丕賱兀丿賵丕鬲 丕賱鬲賮丕毓賱賷丞", listOf(Catalog.TOOLS_LABEL))
        },
        Tile("馃幃", Catalog.games.title, Catalog.games.subtitle, Catalog.countFor(state.posts, Catalog.games.allLabels)) {
            onOpenSection(Catalog.games.id)
        },
        Tile("馃幆", Catalog.specialized.title, "鬲賵丕亘毓貙 賲毓丕丿賱丕鬲貙 丕丨鬲賲丕賱丕鬲貙 噩丕賲毓賷", Catalog.countFor(state.posts, Catalog.specialized.allLabels)) {
            onOpenSection(Catalog.specialized.id)
        },
        Tile("馃啎", "兀丨丿孬 丕賱賲賳卮賵乇丕鬲", "丌禺乇 賲丕 賳購卮乇 賮賷 丕賱賲丿賵賳丞", state.posts.size) {
            onOpenPosts("兀丨丿孬 丕賱賲賳卮賵乇丕鬲", null)
        }
    )

    RefreshBox(state = state, onRefresh = { allVm.refresh() }) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "賲賳氐丞 丕賱兀爻鬲丕匕 胤丕乇賯 丕賱鬲毓賱賷賲賷丞",
                        color = AppColors.Gold,
                        fontSize = 24.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "丕賱乇賷丕囟賷丕鬲 賵丕賱賮賷夭賷丕亍 賱賱賲賳賴丕噩 丕賱爻賵乇賷 鈥� 賲噩丕賳丕賸",
                        color = AppColors.TextDim,
                        fontSize = 13.sp
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("丕亘丨孬 賮賷 丕賱丿乇賵爻 賵丕賱丕禺鬲亘丕乇丕鬲 賵丕賱兀賱毓丕亘...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "賲爻丨")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary,
                        focusedContainerColor = AppColors.Card,
                        unfocusedContainerColor = AppColors.Card,
                        focusedBorderColor = AppColors.Gold,
                        unfocusedBorderColor = AppColors.Border,
                        cursorColor = AppColors.Gold,
                        focusedPlaceholderColor = AppColors.TextDim,
                        unfocusedPlaceholderColor = AppColors.TextDim,
                        focusedLeadingIconColor = AppColors.Gold,
                        unfocusedLeadingIconColor = AppColors.TextDim,
                        focusedTrailingIconColor = AppColors.Gold,
                        unfocusedTrailingIconColor = AppColors.TextDim
                    )
                )
            }

            if (query.isNotBlank()) {
                item { SectionTitle("賳鬲丕卅噩 丕賱亘丨孬 (${results.size})") }
                if (results.isEmpty()) {
                    item {
                        EmptyState(
                            emoji = "馃攷",
                            title = "賱丕 鬲賵噩丿 賳鬲丕卅噩",
                            message = if (state.loading) "賲丕 夭丕賱 丕賱賲丨鬲賵賶 賯賷丿 丕賱鬲丨賲賷賱..." else "噩乇賾亘 賰賱賲丕鬲 兀禺乇賶 賲孬賱: 鬲賵丕亘毓貙 丕丨鬲賲丕賱丕鬲貙 丕禺鬲亘丕乇"
                        )
                    }
                } else {
                    items(results, key = { it.url }) { post ->
                        PostCard(
                            post = post,
                            isFavorite = post.url in favoriteUrls,
                            onClick = { onOpenPost(post) },
                            onToggleFavorite = { favVm.toggle(post) }
                        )
                    }
                }
            } else {
                item { SectionTitle("丕賱氐賮賵賮 丕賱丿乇丕爻賷丞") }
                items(Catalog.grades.chunked(2), key = { row -> row.first().id }) { row ->
                    TileRow {
                        row.forEach { section ->
                            TileCard(
                                badge = section.badge,
                                title = section.title,
                                subtitle = section.subtitle,
                                count = Catalog.countFor(state.posts, section.allLabels),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = { onOpenSection(section.id) }
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                item { SectionTitle("丕賱賲賵丕丿 丕賱廿囟丕賮賷丞") }
                items(extras.chunked(2), key = { row -> "extra_" + row.first().title }) { row ->
                    TileRow {
                        row.forEach { tile ->
                            TileCard(
                                badge = tile.badge,
                                title = tile.title,
                                subtitle = tile.subtitle,
                                count = tile.count,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = tile.onClick
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                item {
                    SectionTitle("兀丨丿孬 丕賱賲賳卮賵乇丕鬲", "毓乇囟 丕賱賰賱") { onOpenPosts("兀丨丿孬 丕賱賲賳卮賵乇丕鬲", null) }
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
                            onAction = { allVm.refresh() }
                        )
                    }
                    else -> items(state.posts.take(8), key = { it.url }) { post ->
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
