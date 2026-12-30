package com.sanadalmuhami.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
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
    val clipboardManager = LocalClipboardManager.current

    var available by remember { mutableStateOf(true) }
    var currentUserEmail by remember { mutableStateOf(FirebaseRepository.currentUser()?.email) }
    var authMessage by remember { mutableStateOf<String?>(null) }
    var isAuthLoading by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var ticketType by remember { mutableStateOf("اقتراح") }
    var ticketMessage by remember { mutableStateOf("") }
    var rejectTargetLawyer by remember { mutableStateOf<Lawyer?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    var paymentInfo by remember { mutableStateOf(FirebaseRepository.PaymentInfo()) }
    var copiedNotice by remember { mutableStateOf(false) }
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf("برو شهري") }
    var selectedPayment by remember { mutableStateOf("بنكك") }
    var receiptUri by remember { mutableStateOf<Uri?>(null) }
    var isSubmittingSub by remember { mutableStateOf(false) }

    val receiptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        receiptUri = uri
    }

    DisposableEffect(Unit) {
        val reg = FirebaseRepository.listenToPaymentInfo { paymentInfo = it }
        onDispose { reg.remove() }
    }

    val isAdmin = remember(currentUserEmail) { FirebaseRepository.isCurrentUserAdmin() }

    val pendingLawyers = remember(lawyers) {
        lawyers.filter { it.verificationStatus == VerificationStatus.PENDING }
    }
    val prefs = remember { context.getSharedPreferences("sanad_prefs", android.content.Context.MODE_PRIVATE) }
    val currentUid = remember(currentUserEmail) { FirebaseRepository.currentUser()?.uid ?: "guest" }
    var displayName by remember(currentUid) {
        mutableStateOf(
            prefs.getString("display_name_$currentUid", null)?.takeIf { it.isNotBlank() }
                ?: FirebaseRepository.currentUser()?.displayName?.takeIf { it.isNotBlank() }
                ?: registeredName?.takeIf { it.isNotBlank() }
                ?: ""
        )
    }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf("") }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName.ifBlank { currentUserEmail ?: "حساب محامٍ" },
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
                TextButton(
                    onClick = {
                        nameDraft = displayName
                        showEditNameDialog = true
                    }
                ) {
                    Text("تعديل الاسم", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarmGold)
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

        // Premium Upgrade Card
        Surface(
            onClick = { showUpgradeDialog = true },
            shape = RoundedCornerShape(16.dp),
            color = DeepEspresso,
            border = BorderStroke(1.2.dp, WarmGold),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = WarmGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "رقّي حسابك الآن",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            ProBadge("برو")
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "أولوية الظهور • شارة ذهبية • إنابات بلا حدود",
                            color = CreamBackground.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = WarmGold,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        "ترقية",
                        color = DeepEspresso,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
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

        // Privacy Policy & Terms of Use
        OutlinedButton(
            onClick = { showPrivacyDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                "سياسة الخصوصية وشروط الاستخدام",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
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

    if (showUpgradeDialog) {
        AlertDialog(
            onDismissRequest = { showUpgradeDialog = false },
            title = { Text("ترقية الحساب والاشتراكات", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("اختر الباقة المناسبة:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    val plans = listOf(
                        Triple("برو شهري", "10,000", "شهرياً"),
                        Triple("برو سنوي", "90,000", "وفر 25%"),
                        Triple("مكتب قانوني", "25,000", "شهرياً")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        plans.forEach { (plan, priceNum, note) ->
                            val isSelected = selectedPlan == plan
                            val isSavings = note.contains("وفر")
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedPlan = plan },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) WarmGold.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) WarmGold else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = plan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = priceNum,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                                            letterSpacing = 0.5.sp,
                                            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
                                            color = if (isSelected) Color(0xFFB8860B) else WarmGold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "ج.س",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(bottom = 2.dp),
                                            maxLines = 1
                                        )
                                    }
                                    if (isSavings) {
                                        Surface(
                                            color = VerifiedGreen,
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.65f)),
                                            shadowElevation = 2.dp
                                        ) {
                                            Text(
                                                text = "★ $note",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                maxLines = 1
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = note,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        color = Color(0xFF3E2723),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "★ للمؤسسين الأوائل: شهر برو مجاناً بالكامل",
                            color = Color(0xFFFFF8E1),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Text("طريقة التحويل المحلي:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val methods = listOf(
                            Triple("بنكك", "MBOK", Color(0xFFC62828)),
                            Triple("فوري", "FAWRY", Color(0xFF6A1B9A)),
                            Triple("أوكاش", "OCASH", Color(0xFF00796B))
                        )
                        methods.forEach { (pm, code, brandColor) ->
                            val isSelected = selectedPayment == pm
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedPayment = pm
                                        copiedNotice = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) brandColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) brandColor else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(brandColor, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = code,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = pm,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) brandColor else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    val accountNumber = when (selectedPayment) {
                        "بنكك" -> paymentInfo.bankakNumber
                        "فوري" -> paymentInfo.fawryNumber
                        else -> paymentInfo.ocashNumber
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (paymentInfo.accountName.isNotBlank()) {
                                Text(
                                    "باسم: ${paymentInfo.accountName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (accountNumber.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = accountNumber,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(accountNumber))
                                            copiedNotice = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = WarmGold, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            if (copiedNotice) "تم النسخ ✓" else "نسخ",
                                            fontSize = 12.sp,
                                            color = if (copiedNotice) VerifiedGreen else WarmGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    "لم تُضف الإدارة رقم حساب $selectedPayment بعد.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { receiptPickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (receiptUri != null) VerifiedGreen else WarmGold)
                    ) {
                        Icon(
                            if (receiptUri != null) Icons.Default.CheckCircle else Icons.Rounded.UploadFile,
                            contentDescription = null,
                            tint = if (receiptUri != null) VerifiedGreen else WarmGold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (receiptUri != null) "تم إرفاق إشعار التحويل ✓" else "إرفاق صورة إشعار التحويل",
                            fontSize = 12.sp,
                            color = if (receiptUri != null) VerifiedGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        "أول 500 محامٍ موثّق يحصلون على لقب «مؤسس» وباقة برو مجاناً لمدة 6 أشهر!",
                        fontSize = 11.sp,
                        color = WarmGold
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmittingSub && receiptUri != null,
                    onClick = {
                        isSubmittingSub = true
                        FirebaseRepository.submitSubscriptionRequest(
                            context = context,
                            plan = selectedPlan,
                            paymentMethod = selectedPayment,
                            receiptUri = receiptUri
                        ) { ok, err ->
                            isSubmittingSub = false
                            authMessage = if (ok) "تم إرسال طلب الترقية للمراجعة ✓" else (err ?: "تعذر الإرسال")
                            if (ok) {
                                receiptUri = null
                                showUpgradeDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarmGold)
                ) {
                    Text(if (isSubmittingSub) "جاري الإرسال..." else "إرسال طلب الترقية", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpgradeDialog = false }) { Text("إلغاء") }
            }
        )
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

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("تعديل الاسم الظاهر", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("الاسم الذي سيظهر في الطلبات") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = nameDraft.trim()
                        if (cleaned.isNotBlank()) {
                            displayName = cleaned
                            prefs.edit().putString("display_name_$currentUid", cleaned).apply()
                            FirebaseRepository.currentUser()?.let { user ->
                                val req = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                    .setDisplayName(cleaned)
                                    .build()
                                user.updateProfile(req)
                            }
                            authMessage = "تم تحديث اسمك بنجاح ✓"
                        }
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarmGold)
                ) {
                    Text("حفظ", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = {
                Text(
                    "سياسة الخصوصية وشروط الاستخدام",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "يمثّل استخدامك لتطبيق «سند المحامي» موافقة صريحة على هذه السياسة والشروط، بوصفه منصة تقنية مهنية مخصّصة حصراً للمحامين المزاولين في جمهورية السودان لتيسير التواصل المهني، وتنسيق الإنابات القانونية، وإتاحة الدليل والمكتبة القانونية.",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text("1. البيانات التي نجمعها:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
                    Text(
                        "• بيانات المصادقة عبر حساب Google (الاسم والبريد الإلكتروني).\n• بيانات القيد المهني التي يُدخلها المحامي طوعاً (الولاية، المحلية، المحاكم، التخصص، ورقم التواصل).\n• سجل التفاعلات داخل التطبيق (طلبات الإنابة، التعليقات، وأجندة الجلسات الخاصة).",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                    Text("2. الخصوصية وحماية صور الوثائق:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
                    Text(
                        "• تُستخدم صورة بطاقة المحاماة للتحقق من الصفة المهنية حصراً، وتُحذف تلقائياً من قاعدة البيانات فور قبول التوثيق.\n• تُحذف صورة إيصال التحويل البنكي تلقائياً فور البتّ في طلب الترقية.\n• لا نبيع بيانات المستخدمين أو نشاركها مع أي جهة إعلانية أو طرف ثالث خارج نطاق تشغيل المنصة.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                    Text("3. سياسة الاشتراكات والمدفوعات والاسترداد:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
                    Text(
                        "• التسجيل الأساسي وتصفح الدليل وطلبات الإنابة متاح مجاناً.\n• تُفعَّل الباقات المدفوعة (برو شهري، برو سنوي، مكتب قانوني) يدوياً بعد التحقق من إيصال التحويل الفعلي ومطابقته للمدة والمبلغ.\n• المبالغ المدفوعة مقابل الباقات المفعّلة غير قابلة للاسترداد بعد التفعيل، ما لم يثبت خطأ تقني من الإدارة أو تحويل مكرر.\n• تحتفظ الإدارة بحق تعديل أسعار الباقات أو مزاياها مستقبلاً دون المساس بالفترات المفعّلة مسبقاً.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                    Text("4. حقوق الملكية الفكرية والنماذج الذكية:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
                    Text(
                        "• جميع حقوق التصميم والبرمجة والاسم التجاري والشعار مملوكة حصراً لتطبيق «سند المحامي».\n• النماذج الذكية (برو) متاحة للاستخدام المهني الشخصي للمشترك فقط، ويُحظر إعادة بيعها أو نشرها أو مشاركة روابطها للعامة أو لغير المشتركين.\n• تُقدَّم النماذج كمساعدات صياغة مرجعية، وتقع مسؤولية مراجعتها وتكييفها قانونياً مع كل واقعة على عاتق المحامي المستخدم.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                    Text("5. شروط الاستخدام المهني وإخلاء المسؤولية:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
                    Text(
                        "• يُحظر انتحال صفة محامٍ، أو تقديم بيانات غير صحيحة، أو استخدام التطبيق لأي غرض غير مهني أو مسيء.\n• يحق للإدارة حظر أي حساب مخالف فوراً مع الاحتفاظ بسجله الداخلي.\n• التطبيق وسيط تقني للتنسيق فقط، ولا يُعد طرفاً أو ضامناً في الاتفاقات المالية أو الأتعاب أو النتائج القضائية بين المحامين.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                    Text("6. التعديلات والتواصل والشكاوى:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
                    Text(
                        "يجوز تحديث هذه السياسة من وقت لآخر مع إشعار المستخدمين داخل التطبيق. لأي استفسار أو طلب تعديل أو بلاغ عن مخالفة، يرجى التواصل عبر زر «الاقتراحات والشكاوى».",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("موافق / إغلاق", fontWeight = FontWeight.Bold, color = WarmGold)
                }
            }
        )
    }
}
