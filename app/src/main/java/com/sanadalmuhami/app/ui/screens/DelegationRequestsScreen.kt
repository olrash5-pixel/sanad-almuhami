package com.sanadalmuhami.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.SampleData
import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.ui.theme.*

@Composable
fun DelegationRequestsScreen(
    requests: List<DelegationRequest>,
    onAddRequest: (DelegationRequest) -> Unit
) {
    var selectedState by remember { mutableStateOf("الكل") }
    var selectedLocality by remember { mutableStateOf("الكل") }
    var showAddDialog by remember { mutableStateOf(false) }

    val localities = remember(selectedState) {
        if (selectedState == "الكل") emptyList()
        else listOf("الكل") + (SampleData.stateLocalities[selectedState] ?: emptyList())
    }

    val filtered = remember(requests, selectedState, selectedLocality) {
        requests.filter { req ->
            val matchesState = selectedState == "الكل" || req.state == selectedState
            val matchesLocality = selectedLocality == "الكل" || req.city == selectedLocality
            matchesState && matchesLocality
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SampleData.sudanStates) { state ->
                    FilterChip(
                        selected = selectedState == state,
                        onClick = {
                            selectedState = state
                            selectedLocality = "الكل"
                        },
                        label = { Text(state, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepEspresso,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (localities.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(localities) { locality ->
                        FilterChip(
                            selected = selectedLocality == locality,
                            onClick = { selectedLocality = locality },
                            label = { Text(locality, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmGold,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد طلبات إنابة في هذا الاختيار حالياً", color = MutedText)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { req ->
                        DelegationRequestCard(req)
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = WarmGold,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "نشر طلب إنابة")
        }
    }

    if (showAddDialog) {
        AddDelegationDialog(
            onDismiss = { showAddDialog = false },
            onSubmit = { newReq ->
                onAddRequest(newReq)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun DelegationRequestCard(request: DelegationRequest) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SoftGoldContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = request.taskType,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        color = DeepEspresso,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "${request.state} - ${request.city}",
                    fontSize = 12.sp,
                    color = MutedText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = request.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DeepEspresso
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(request.court, fontSize = 13.sp, color = MutedText)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(request.date, fontSize = 13.sp, color = MutedText)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = request.details,
                fontSize = 14.sp,
                color = DeepEspresso,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderColor)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "مقدّم الطلب: ${request.requesterName}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeepEspresso
                    )
                    Text(
                        text = "من: ${request.requesterCity} • ${request.offeredFee ?: "حسب الاتفاق"}",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                appendLine("⚖️ طلب إنابة قانونية عبر تطبيق سند المحامي")
                                appendLine("📌 العنوان: ${request.title}")
                                appendLine("📍 المكان: ${request.state} - ${request.city} (${request.court})")
                                appendLine("📅 الموعد: ${request.date}")
                                appendLine("📝 التفاصيل: ${request.details}")
                                appendLine("👤 مقدّم الطلب: ${request.requesterName} (${request.requesterCity})")
                                append("📞 للتواصل: ${request.contactPhone}")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "مشاركة طلب الإنابة"))
                        }
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "مشاركة",
                            tint = WarmGold
                        )
                    }

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${request.contactPhone}"))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepEspresso),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تواصل", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddDelegationDialog(
    onDismiss: () -> Unit,
    onSubmit: (DelegationRequest) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("البحر الأحمر") }
    var city by remember { mutableStateOf("") }
    var court by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نشر طلب إنابة جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الطلب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state,
                    onValueChange = { state = it },
                    label = { Text("الولاية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("المدينة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = court,
                    onValueChange = { court = it },
                    label = { Text("المحكمة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("التاريخ / الوقت") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("التفاصيل") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && city.isNotBlank()) {
                        onSubmit(
                            DelegationRequest(
                                id = "r_${System.currentTimeMillis()}",
                                title = title.trim(),
                                state = state.trim().ifBlank { "الخرطوم" },
                                city = city.trim(),
                                court = court.trim().ifBlank { "المحكمة الجزئية" },
                                taskType = "إنابة جديدة",
                                date = date.trim().ifBlank { "قريباً" },
                                details = details.trim().ifBlank { "التفاصيل عند التواصل" },
                                requesterName = "حسابي",
                                requesterCity = "السودان",
                                contactPhone = "0912345678",
                                offeredFee = "حسب الاتفاق"
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepEspresso)
            ) {
                Text("نشر مجاناً")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
