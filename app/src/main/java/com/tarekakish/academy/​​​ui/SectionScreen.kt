package com.tarekakish.academy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarekakish.academy.data.Catalog
import com.tarekakish.academy.data.ListViewModel

@Composable
fun SectionScreen(
    sectionId: String,
    allVm: ListViewModel,
    onBack: () -> Unit,
    onOpenSection: (String) -> Unit,
    onOpenPosts: (String, List<String>?) -> Unit
) {
    val section = remember(sectionId) { Catalog.find(sectionId) }
    val state by allVm.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = section?.title ?: "丕賱賯爻賲", onBack = onBack)

        if (section == null) {
            EmptyState("馃", "丕賱賯爻賲 睾賷乇 賲賵噩賵丿", "丕乇噩毓 廿賱賶 丕賱氐賮丨丞 丕賱乇卅賷爻賷丞 賵丨丕賵賱 賲乇丞 兀禺乇賶")
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(section.subtitle, color = AppColors.TextDim, fontSize = 14.sp)
                }

                if (section.children.isNotEmpty()) {
                    items(section.children.chunked(2), key = { row -> "child_" + row.first().id }) { row ->
                        TileRow {
                            row.forEach { child ->
                                TileCard(
                                    badge = child.badge,
                                    title = child.title,
                                    subtitle = child.subtitle,
                                    count = Catalog.countFor(state.posts, child.allLabels),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = { onOpenSection(child.id) }
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                items(section.categories, key = { it.labels.first() }) { category ->
                    CategoryRow(
                        category = category,
                        count = Catalog.countFor(state.posts, category.labels),
                        onClick = { onOpenPosts(section.title + " 路 " + category.title, category.labels) }
                    )
                }
            }
        }
    }
}
