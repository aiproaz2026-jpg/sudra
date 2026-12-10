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
                    fontFamily = uiFont(),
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
                    fontFamily = uiFont(),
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
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { story ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyCard, RoundedCornerShape(18.dp))
                        .clickable { onOpen(story.id) }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(46.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AyahMedallion(n = story.id, color = Gold, numberSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = story.title,
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = story.category + " · " + story.source,
                                fontFamily = uiFont(),
                                fontSize = 11.sp,
                                color = Color(0xFF7A8AA5),
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = story.paragraphs.first(),
                        fontFamily = uiFont(),
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        color = TextSoft,
                        maxLines = 2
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
                    fontFamily = uiFont(),
                    fontSize = 14.sp,
                    color = Gold,
                    modifier = Modifier
                        .clickable { onBack() }
                        .padding(end = 12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "✦",
                    fontSize = 14.sp,
                    color = Gold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = story.title,
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 30.sp,
                    color = Gold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(1.dp)
                        .background(Gold.copy(alpha = 0.4f))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = story.category + " · " + story.source,
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    color = Color(0xFF7A8AA5),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            story.paragraphs.forEachIndexed { i, p ->
                Row {
                    if (i == 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp, end = 8.dp)
                                .size(6.dp)
                                .background(Gold.copy(alpha = 0.8f), androidx.compose.foundation.shape.CircleShape)
                        )
                    }
                    Text(
                        text = p,
                        fontFamily = uiFont(),
                        fontSize = 16.sp,
                        lineHeight = 29.sp,
                        color = Color(0xFFE9E2D0)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "✦ تمت القصة ✦",
                    fontFamily = ElMessiriFamily,
                    fontSize = 13.sp,
                    color = Gold.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
