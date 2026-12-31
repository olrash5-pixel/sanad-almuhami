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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.FirebaseRepository
import com.sanadalmuhami.app.data.SampleData
import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.model.RequestComment
import com.sanadalmuhami.app.model.formatSudanWhatsApp
import com.sanadalmuhami.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DelegationRequestsScreen(
    requests: List<DelegationRequest>,
    onAddRequest: (DelegationRequest) -> Unit,
    onRefresh: () -> Unit = {}
) {
    var selectedState by remember { mutableStateOf("الكل") }
    var selectedLocality by remember { mutableStateOf("الكل") }
    var showAddDialog by remember { mutableStateOf(false) }
    var commentTargetRequest by remember { mutableStateOf<DelegationRequest?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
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

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    scope.launch {
                        isRefreshing = true
                        onRefresh()
                        delay(700)
                        isRefreshing = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("لا توجد طلبات إنابة في هذا الاختيار حالياً", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { req ->
                            DelegationRequestCard(
                                request = req,
                                onOpenComments = { commentTargetRequest = req }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = WarmGold,
            contentColor = DeepEspresso,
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

    commentTargetRequest?.let { req ->
        CommentsDialog(
            request = req,
            onDismiss = { commentTargetRequest = null }
        )
    }
}

@Composable
private fun DelegationRequestCard(
    request: DelegationRequest,
    onOpenComments: () -> Unit
) {
    val context = LocalContext.current
    val waNumber = remember(request.contactPhone) { formatSudanWhatsApp(request.contactPhone) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = request.taskType,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "${request.state} - ${request.city}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = request.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(request.court, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(request.date, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = request.details,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "مقدّم الطلب: ${request.requesterName} (${request.requesterCity}) • ${request.offeredFee ?: "حسب الاتفاق"}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            if (request.contactPhone.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "رقم التواصل: ",
                        fontSize = 12.sp,
                        color = WarmGold,
                        fontWeight = FontWeight.Medium
                    )
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                    ) {
                        Text(
                            text = "+$waNumber",
                            fontSize = 12.sp,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            val statusColor = when (request.status) {
                "تم الاتفاق" -> WarmGold
                "مكتمل" -> VerifiedGreen
                else -> VerifiedGreen
            }
            val currentUid = FirebaseRepository.currentUser()?.uid
            val canManageStatus = FirebaseRepository.isCurrentUserAdmin() ||
                (currentUid != null && request.ownerId == currentUid)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = statusColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.8.dp, statusColor)
                ) {
                    Text(
                        text = when (request.status) {
                            "تم الاتفاق" -> "● تم الاتفاق / محجوز"
                            "مكتمل" -> "✓ مكتمل"
                            else -> "● مفتوح"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (canManageStatus) {
                    listOf("مفتوح", "تم الاتفاق", "مكتمل").forEach { st ->
                        if (st != request.status) {
                            TextButton(
                                onClick = { FirebaseRepository.updateDelegationStatus(request.id, st) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text(st, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenComments) {
                    Icon(Icons.Default.Chat, contentDescription = "تعليقات واستفسارات", tint = WarmGold)
                }

                IconButton(
                    onClick = {
                        val shareText = buildString {
                            appendLine("⚖️ طلب إنابة قانونية عبر تطبيق سند المحامي")
                            appendLine("📌 العنوان: ${request.title}")
                            appendLine("📍 المكان: ${request.state} - ${request.city} (${request.court})")
                            appendLine("📅 الموعد: ${request.date}")
                            appendLine("📝 التفاصيل: ${request.details}")
                            appendLine("👤 مقدّم الطلب: ${request.requesterName} (${request.requesterCity})")
                            append("📞 للتواصل: +$waNumber")
                        }
                        runCatching {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "مشاركة طلب الإنابة"))
                        }
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = WarmGold)
                }

                Spacer(modifier = Modifier.weight(1f))

                OutlinedButton(
                    onClick = {
                        if (waNumber.isNotBlank()) {
                            runCatching {
                                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNumber"))
                                context.startActivity(waIntent)
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VerifiedGreen),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("واتساب", fontSize = 12.sp, color = VerifiedGreen, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (request.contactPhone.isNotBlank()) {
                            runCatching {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$waNumber"))
                                context.startActivity(intent)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("اتصال", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun CommentsDialog(
    request: DelegationRequest,
    onDismiss: () -> Unit
) {
    var comments by remember { mutableStateOf<List<RequestComment>>(emptyList()) }
    var newText by remember { mutableStateOf("") }

    DisposableEffect(request.id) {
        val listener = FirebaseRepository.listenToComments(request.id) { comments = it }
        onDispose { listener.remove() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("استفسارات وتعليقات الطلب", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (comments.isEmpty()) {
                    Text("لا توجد استفسارات بعد. كن أول من يعلّق أو يوضح!", fontSize = 13.sp, color = MutedText)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.heightIn(max = 220.dp)
                    ) {
                        items(comments, key = { it.id }) { c ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(c.authorName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = WarmGold)
                                    Text(c.text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = newText,
                    onValueChange = { newText = it },
                    label = { Text("اكتب استفسارك أو توضيحك...") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newText.isNotBlank()) {
                        val author = FirebaseRepository.currentUser()?.email?.substringBefore("@") ?: "محامٍ"
                        FirebaseRepository.addComment(request.id, author, newText) { ok ->
                            if (ok) newText = ""
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("إرسال")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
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
    var phone by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    val dialogCtx = androidx.compose.ui.platform.LocalContext.current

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
                    label = { Text("المدينة / المحلية") },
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
                val pickerContext = androidx.compose.ui.platform.LocalContext.current
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("التاريخ / الوقت (اختر من التقويم)") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            val cal = java.util.Calendar.getInstance()
                            android.app.DatePickerDialog(
                                pickerContext,
                                { _, year, month, day ->
                                    date = String.format("%04d-%02d-%02d", year, month + 1, day)
                                },
                                cal.get(java.util.Calendar.YEAR),
                                cal.get(java.util.Calendar.MONTH),
                                cal.get(java.util.Calendar.DAY_OF_MONTH)
                            ).show()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "اختيار التاريخ",
                                tint = WarmGold
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم التواصل / واتساب (يُضاف +249 تلقائياً)") },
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
                    if (title.isNotBlank() && city.isNotBlank() && phone.isNotBlank()) {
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
                                requesterName = run {
                                    val uid = FirebaseRepository.currentUser()?.uid ?: "guest"
                                    dialogCtx.getSharedPreferences("sanad_prefs", android.content.Context.MODE_PRIVATE)
                                        .getString("display_name_$uid", null)
                                        ?.takeIf { it.isNotBlank() }
                                        ?: FirebaseRepository.currentUser()?.displayName?.takeIf { it.isNotBlank() }
                                        ?: "محامٍ"
                                },
                                requesterCity = city.trim(),
                                contactPhone = formatSudanWhatsApp(phone),
                                offeredFee = "حسب الاتفاق"
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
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
