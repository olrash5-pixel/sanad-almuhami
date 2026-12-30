package com.sanadalmuhami.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.SampleData
import com.sanadalmuhami.app.model.LegalResource
import com.sanadalmuhami.app.ui.theme.*

@Composable
fun LibraryScreen(items: List<LegalResource>) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var selectedItem by remember { mutableStateOf<LegalResource?>(null) }

    val filtered = remember(items, query, selectedCategory) {
        items.filter { item ->
            val matchesCategory = selectedCategory == "الكل" || item.category == selectedCategory
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.summary.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث في القوانين، العقود، والنماذج...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SampleData.libraryCategories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepEspresso,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("لا توجد ملفات مطابقة للبحث", color = MutedText)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { resource ->
                    LibraryItemCard(
                        resource = resource,
                        onClick = { selectedItem = resource }
                    )
                }
            }
        }
    }

    selectedItem?.let { resource ->
        AlertDialog(
            onDismissRequest = { selectedItem = null },
            title = { Text(resource.title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${resource.category} • صيغة الملف: ${resource.fileType}",
                        fontSize = 12.sp,
                        color = WarmGold,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(resource.summary, fontSize = 14.sp, color = DeepEspresso, lineHeight = 20.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "سيتم تفعيل الفتح والتحميل المباشر فور ربط التطبيق بقاعدة البيانات السحابية.",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedItem = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEspresso)
                ) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun LibraryItemCard(
    resource: LegalResource,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = SoftGoldContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = DeepEspresso,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = resource.category,
                        fontSize = 11.sp,
                        color = WarmGold,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        color = Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (resource.isFree) "مجاني • ${resource.fileType}" else resource.fileType,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            color = VerifiedGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = resource.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepEspresso
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = resource.summary,
                    fontSize = 13.sp,
                    color = MutedText,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
