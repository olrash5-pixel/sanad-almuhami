package com.sanadalmuhami.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.FirebaseRepository
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.VerificationStatus
import com.sanadalmuhami.app.ui.theme.*

@Composable
fun ProfileScreen(
    registeredName: String?,
    lawyers: List<Lawyer> = emptyList(),
    onOpenAdmin: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var available by remember { mutableStateOf(true) }
    var currentUserEmail by remember { mutableStateOf(FirebaseRepository.currentUser()?.email) }
    var authMessage by remember { mutableStateOf<String?>(null) }
    var isAuthLoading by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var ticketType by remember { mutableStateOf("اقتراح") }
    var ticketMessage by remember { mutableStateOf("") }
    var rejectTargetLawyer by remember { mutableStateOf<Lawyer?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    val isAdmin = remember(currentUserEmail) { FirebaseRepository.isCurrentUserAdmin() }

    val pendingLawyers = remember(lawyers) {
        lawyers.filter { it.verificationStatus == VerificationStatus.PENDING }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = currentUserEmail ?: registeredName ?: "حساب محامٍ",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentUserEmail != null) "مسجّل الدخول بحساب Google" else "الباقة المجانية للمؤسسين",
                            fontSize = 12.sp,
                            color = VerifiedGreen
                        )
                    }
                }
            }
        }

        // Google Sign-In Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("تسجيل الدخول بحساب Google", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                if (currentUserEmail != null) {
                    Text("أنت مسجّل الدخول حالياً بـ: $currentUserEmail", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    OutlinedButton(
                        onClick = {
                            FirebaseRepository.signOut()
                            currentUserEmail = null
                            authMessage = "تم تسجيل الخروج"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("تسجيل الخروج", color = MaterialTheme.colorScheme.onSurface)
                    }
                } else {
                    Text(
                        "دخول سريع وآمن بحساب Google الخاص بك بدون الحاجة لكلمة مرور.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Button(
                        enabled = !isAuthLoading && activity != null,
                        onClick = {
                            activity?.let { act ->
                                isAuthLoading = true
                                authMessage = null
                                FirebaseRepository.signInWithGoogle(act) { ok, err ->
                                    isAuthLoading = false
                                    if (ok) {
                                        currentUserEmail = FirebaseRepository.currentUser()?.email
                                        authMessage = "تم تسجيل الدخول بنجاح ✓"
                                    } else {
                                        authMessage = err ?: "تعذر تسجيل الدخول بحساب Google"
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isAuthLoading) "جاري الدخول..." else "المتابعة بحساب Google",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                authMessage?.let {
                    Text(it, fontSize = 12.sp, color = WarmGold)
                }
            }
        }

        // Availability Switch
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("متاح لاستلام طلبات الإنابة", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("عند التفعيل يظهر اسمك لزملائك كمحامٍ متاح حالياً.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
                Switch(
                    checked = available,
                    onCheckedChange = { available = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = VerifiedGreen)
                )
            }
        }

        // Notifications Subscribe Button
        OutlinedButton(
            onClick = {
                FirebaseRepository.subscribeToGeneralAlerts()
                authMessage = "تم تفعيل إشعارات طلبات الإنابة الجديدة بصوت ✓"
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, WarmGold)
        ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = WarmGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("تفعيل إشعارات الإنابات الجديدة", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        }

        // Suggestions / Complaints / Violation Reports
        OutlinedButton(
            onClick = { showSupportDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = WarmGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("الاقتراحات والشكاوى • تواصل مع الإدارة", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        }

        // Admin Review Panel Button — ONLY visible to Admin accounts
        if (isAdmin) {
            Button(
                onClick = onOpenAdmin,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "لوحة الإدارة الكاملة (${pendingLawyers.size} معلّق)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text("تواصل مع الإدارة", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("اختر نوع الرسالة:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("اقتراح", "شكوى", "مخالفة").forEach { t ->
                            FilterChip(
                                selected = ticketType == t,
                                onClick = { ticketType = t },
                                label = { Text(t, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmGold,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = ticketMessage,
                        onValueChange = { ticketMessage = it },
                        label = { Text("اكتب رسالتك أو تفاصيل المخالفة...") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ticketMessage.isNotBlank()) {
                            FirebaseRepository.submitSupportTicket(ticketType, ticketMessage) { ok ->
                                authMessage = if (ok) "تم إرسال رسالتك إلى الإدارة بنجاح ✓" else "تعذر الإرسال، حاول مرة أخرى"
                            }
                            ticketMessage = ""
                            showSupportDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("إرسال")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupportDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            title = { Text("مراجعة طلبات التوثيق (${pendingLawyers.size})", fontWeight = FontWeight.Bold) },
            text = {
                if (pendingLawyers.isEmpty()) {
                    Text("لا توجد طلبات توثيق قيد المراجعة حالياً.", color = MutedText)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.heightIn(max = 360.dp)
                    ) {
                        items(pendingLawyers, key = { it.id }) { lawyer ->
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(lawyer.fullName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("رقم القيد: ${lawyer.barNumber} • ${lawyer.state} - ${lawyer.city}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))

                                    val cardBitmap = remember(lawyer.cardImageBase64) {
                                        if (lawyer.cardImageBase64.isNotBlank()) {
                                            runCatching {
                                                val bytes = Base64.decode(lawyer.cardImageBase64, Base64.DEFAULT)
                                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                            }.getOrNull()
                                        } else null
                                    }

                                    if (cardBitmap != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Image(
                                            bitmap = cardBitmap.asImageBitmap(),
                                            contentDescription = "صورة بطاقة المحاماة",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(170.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    } else if (lawyer.cardImageUrl.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lawyer.cardImageUrl)))
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("معاينة صورة البطاقة", fontSize = 12.sp)
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("لم تُرفق صورة البطاقة بعد.", fontSize = 11.sp, color = Color(0xFFD97706))
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                FirebaseRepository.updateLawyerVerification(lawyer.id, VerificationStatus.VERIFIED) {}
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("توثيق", fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                rejectTargetLawyer = lawyer
                                                rejectReason = ""
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("رفض", fontSize = 12.sp, color = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdminDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    rejectTargetLawyer?.let { target ->
        AlertDialog(
            onDismissRequest = { rejectTargetLawyer = null },
            title = { Text("سبب رفض طلب ${target.fullName}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("اكتب المطلوب تعديله (مثلاً: صورة البطاقة غير واضحة)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        FirebaseRepository.updateLawyerVerification(
                            lawyerId = target.id,
                            newStatus = VerificationStatus.REJECTED,
                            reason = rejectReason
                        ) {}
                        rejectTargetLawyer = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("تأكيد الرفض")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTargetLawyer = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
