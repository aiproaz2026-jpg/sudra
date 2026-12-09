@file:OptIn(ExperimentalMaterial3Api::class)
package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler

@Composable
fun StoriesScreen(
    onOpen: (Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = selectedCategory != null) { selectedCategory = null }
    val list = if (selectedCategory == null) StoriesData.stories else StoriesData.byCategory(selectedCategory!!)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectedCategory != null) {
                Text(
                    text = "رجوع",
                    fontFamily = CairoFamily,
                    fontSize = 14.sp,
                    color = Gold,
                    modifier = Modifier
                        .clickable { selectedCategory = null }
                        .padding(end = 12.dp)
                )
            }
            Text(
                text = if (selectedCategory == null) "القصص" else selectedCategory!!,
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Gold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StoriesData.categories.forEach { cat ->
                val active = selectedCategory == cat
                Text(
                    text = cat,
                    fontFamily = CairoFamily,
                    fontSize = 13.sp,
                    color = if (active) Color(0xFF0C1A2E) else TextSoft,
                    modifier = Modifier
                        .background(
                            if (active) Gold else NavyCard,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedCategory = if (active) null else cat }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.id }) { story ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyCard, RoundedCornerShape(16.dp))
                        .clickable { onOpen(story.id) }
                        .padding(16.dp)
                ) {
                    Text(
                        text = story.title,
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Gold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = story.paragraphs.first().take(90) + "…",
                        fontFamily = CairoFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = TextSoft,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = story.source,
                        fontFamily = CairoFamily,
                        fontSize = 11.sp,
                        color = Color(0xFF7A8AA5)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun StoryScreen(
    storyId: Int,
    onBack: () -> Unit
) {
    val story = StoriesData.byId(storyId)
    BackHandler { onBack() }
    if (story == null) {
        Text("القصة غير موجودة", color = Color.White)
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "رجوع",
                    fontFamily = CairoFamily,
                    fontSize = 14.sp,
                    color = Gold,
                    modifier = Modifier
                        .clickable { onBack() }
                        .padding(end = 12.dp)
                )
                Text(
                    text = story.category,
                    fontFamily = CairoFamily,
                    fontSize = 13.sp,
                    color = TextSoft
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = story.title,
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 32.sp,
                color = Gold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = story.source,
                fontFamily = CairoFamily,
                fontSize = 12.sp,
                color = Color(0xFF7A8AA5)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            story.paragraphs.forEachIndexed { i, p ->
                Text(
                    text = p,
                    fontFamily = CairoFamily,
                    fontSize = 16.sp,
                    lineHeight = 28.sp,
                    color = Color(0xFFE9E2D0)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
