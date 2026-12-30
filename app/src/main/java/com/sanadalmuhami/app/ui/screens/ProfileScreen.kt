package com.sanadalmuhami.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.FirebaseRepository
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.VerificationStatus
import com.sanadalmuhami.app.ui.theme.*

@Composable
fun ProfileScreen(
    registeredName: String?,
    lawyers: List<Lawyer> = emptyList()
) {
    var available by remember { mutableStateOf(true) }
    var currentUserEmail by remember { mutableStateOf(FirebaseRepository.currentUser()?.email) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var authMessage by remember { mutableStateOf<String?>(null) }
    var isAuthLoading by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }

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
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = DeepEspresso,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = currentUserEmail ?: registeredName ?: "حساب محامٍ",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepEspresso
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentUserEmail != null) "مسجّل الدخول عبر Firebase" else "الباقة المجانية للمؤسسين",
                            fontSize = 12.sp,
                            color = VerifiedGreen
                        )
                    }
                }
            }
        }

        // Auth Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("حسابي (تسجيل الدخول / إنشاء حساب)", fontWeight = FontWeight.Bold, color = DeepEspresso)

                if (currentUserEmail != null) {
                    Text("أنت مسجّل الدخول حالياً بـ: $currentUserEmail", fontSize = 13.sp, color = MutedText)
                    OutlinedButton(
                        onClick = {
                            FirebaseRepository.signOut()
                            currentUserEmail = null
                            authMessage = "تم تسجيل الخروج"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("تسجيل الخروج", color = DeepEspresso)
                    }
                } else {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("البريد الإلكتروني") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("كلمة المرور (6 أحرف فأكثر)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = !isAuthLoading,
                            onClick = {
                                if (email.isNotBlank() && password.length >= 6) {
                                    isAuthLoading = true
                                    FirebaseRepository.signInWithEmail(email, password) { ok, err ->
                                        isAuthLoading = false
                                        if (ok) {
                                            currentUserEmail = FirebaseRepository.currentUser()?.email
                                            authMessage = "تم تسجيل الدخول بنجاح"
                                        } else {
                                            authMessage = err ?: "خطأ في تسجيل الدخول"
                                        }
                                    }
                                } else {
                                    authMessage = "أدخل البريد الإلكتروني وكلمة مرور صحيحة."
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEspresso),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("دخول")
                        }
                        OutlinedButton(
                            enabled = !isAuthLoading,
                            onClick = {
                                if (email.isNotBlank() && password.length >= 6) {
                                    isAuthLoading = true
                                    FirebaseRepository.registerWithEmail(email, password) { ok, err ->
                                        isAuthLoading = false
                                        if (ok) {
                                            currentUserEmail = FirebaseRepository.currentUser()?.email
                                            authMessage = "تم إنشاء الحساب بنجاح"
                                        } else {
                                            authMessage = err ?: "تعذر إنشاء الحساب"
                                        }
                                    }
                                } else {
                                    authMessage = "أدخل البريد الإلكتروني وكلمة مرور 6 أحرف فأكثر."
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("حساب جديد", color = DeepEspresso)
                        }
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
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("متاح لاستلام طلبات الإنابة", fontWeight = FontWeight.Bold, color = DeepEspresso)
                    Text("عند التفعيل يظهر اسمك لزملائك كمحامٍ متاح حالياً.", fontSize = 12.sp, color = MutedText)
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
                authMessage = "تم تفعيل إشعارات طلبات الإنابة الجديدة ✓"
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, WarmGold)
        ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = WarmGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("تفعيل إشعارات الإنابات الجديدة", color = DeepEspresso, fontWeight = FontWeight.SemiBold)
        }

        // Admin Review Panel Button
        Button(
            onClick = { showAdminDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "لوحة الأدمن • مراجعة طلبات التوثيق (${pendingLawyers.size})",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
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
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        items(pendingLawyers, key = { it.id }) { lawyer ->
                            Surface(
                                color = CreamBackground,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(lawyer.fullName, fontWeight = FontWeight.Bold, color = DeepEspresso)
                                    Text("رقم القيد: ${lawyer.barNumber} • ${lawyer.state} - ${lawyer.city}", fontSize = 12.sp, color = MutedText)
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
                                                FirebaseRepository.updateLawyerVerification(lawyer.id, VerificationStatus.REJECTED) {}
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
}
