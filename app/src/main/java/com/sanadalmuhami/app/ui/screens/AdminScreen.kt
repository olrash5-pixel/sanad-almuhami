package com.sanadalmuhami.app.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInNew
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
import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.LegalResource
import com.sanadalmuhami.app.model.SubscriptionRequest
import com.sanadalmuhami.app.model.SupportTicket
import com.sanadalmuhami.app.model.VerificationStatus
import com.sanadalmuhami.app.model.formatSudanWhatsApp
import com.sanadalmuhami.app.ui.theme.VerifiedGreen
import com.sanadalmuhami.app.ui.theme.WarmGold

@Composable
fun AdminScreen(
    lawyers: List<Lawyer>,
    requests: List<DelegationRequest>,
    libraryItems: List<LegalResource>,
    currentAnnouncement: String,
    visitsCount: Long = 0L
) {
    val context = LocalContext.current
    var selectedSection by remember { mutableIntStateOf(0) }
    var lawyerFilter by remember { mutableStateOf("قيد المراجعة") }
    var rejectTarget by remember { mutableStateOf<Lawyer?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    var announcementDraft by remember(currentAnnouncement) { mutableStateOf(currentAnnouncement) }
    var annImageUrlDraft by remember { mutableStateOf("") }
    var annImageBase64Draft by remember { mutableStateOf("") }
    var annIsMarquee by remember { mutableStateOf(true) }
    var announcementStatus by remember { mutableStateOf<String?>(null) }

    val annImagePicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            annImageBase64Draft = FirebaseRepository.compressImageToBase64(context, uri)
            announcementStatus = if (annImageBase64Draft.isNotBlank()) "تم تجهيز الصورة ✓" else "تعذر قراءة الصورة"
        }
    }
    var tickets by remember { mutableStateOf<List<SupportTicket>>(emptyList()) }
    var subRequests by remember { mutableStateOf<List<SubscriptionRequest>>(emptyList()) }
    var activateTargetSub by remember { mutableStateOf<SubscriptionRequest?>(null) }
    var fullscreenBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var accountNameDraft by remember { mutableStateOf("") }
    var bankakDraft by remember { mutableStateOf("") }
    var fawryDraft by remember { mutableStateOf("") }
    var ocashDraft by remember { mutableStateOf("") }
    var paymentSaveStatus by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val tListener = FirebaseRepository.listenToSupportTickets { tickets = it }
        val sListener = FirebaseRepository.listenToSubscriptionRequests { subRequests = it }
        val pListener = FirebaseRepository.listenToPaymentInfo { info ->
            accountNameDraft = info.accountName
            bankakDraft = info.bankakNumber
            fawryDraft = info.fawryNumber
            ocashDraft = info.ocashNumber
        }
        onDispose {
            tListener.remove()
            sListener.remove()
            pListener.remove()
        }
    }

    val pendingCount = remember(lawyers) { lawyers.count { it.verificationStatus == VerificationStatus.PENDING } }
    val verifiedCount = remember(lawyers) { lawyers.count { it.verificationStatus == VerificationStatus.VERIFIED } }
    val rejectedCount = remember(lawyers) { lawyers.count { it.verificationStatus == VerificationStatus.REJECTED } }
    val proCount = remember(lawyers) { lawyers.count { it.isPro } }

    val filteredLawyers = remember(lawyers, lawyerFilter) {
        when (lawyerFilter) {
            "قيد المراجعة" -> lawyers.filter { it.verificationStatus == VerificationStatus.PENDING }
            "موثّق" -> lawyers.filter { it.verificationStatus == VerificationStatus.VERIFIED }
            "مرفوض" -> lawyers.filter { it.verificationStatus == VerificationStatus.REJECTED }
            "برو" -> lawyers.filter { it.isPro }
            "مؤسس" -> lawyers.filter { it.isFounder }
            else -> lawyers
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 1. Quick Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatMiniCard("الزوار", visitsCount.toString(), WarmGold, Modifier.weight(1f))
            StatMiniCard("موثّق", verifiedCount.toString(), VerifiedGreen, Modifier.weight(1f))
            StatMiniCard("برو", proCount.toString(), WarmGold, Modifier.weight(1f))
            StatMiniCard("مراجعة", pendingCount.toString(), WarmGold, Modifier.weight(1f))
            StatMiniCard("إنابات", requests.size.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        }

        // Section Tabs
        val tabs = listOf("المحامون", "الإنابات", "المكتبة", "الإعلان", "البلاغات", "الترقيات")
        ScrollableTabRow(
            selectedTabIndex = selectedSection,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = WarmGold,
            edgePadding = 8.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSection == index,
                    onClick = { selectedSection = index },
                    text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (selectedSection) {
            // 2. Lawyers Management
            0 -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf("الكل", "قيد المراجعة", "موثّق", "مرفوض", "برو", "مؤسس")
                    items(filters) { f ->
                        FilterChip(
                            selected = lawyerFilter == f,
                            onClick = { lawyerFilter = f },
                            label = { Text(f, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredLawyers, key = { it.id }) { lawyer ->
                        AdminLawyerCard(
                            lawyer = lawyer,
                            onApprove = {
                                FirebaseRepository.updateLawyerVerification(lawyer.id, VerificationStatus.VERIFIED) {}
                            },
                            onReject = {
                                rejectTarget = lawyer
                                rejectReason = ""
                            },
                            onSuspend = {
                                FirebaseRepository.updateLawyerVerification(lawyer.id, VerificationStatus.PENDING) {}
                            },
                            onDelete = {
                                FirebaseRepository.updateLawyerVerification(
                                    lawyerId = lawyer.id,
                                    newStatus = VerificationStatus.REJECTED,
                                    reason = "تم حظر الحساب من الإدارة لمخالفة السياسات"
                                ) {}
                            },
                            onCall = {
                                val wa = formatSudanWhatsApp(lawyer.phone)
                                runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$wa"))) }
                            },
                            onWhatsApp = {
                                val wa = formatSudanWhatsApp(lawyer.whatsapp.ifBlank { lawyer.phone })
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$wa"))) }
                            },
                            onPreviewImage = { bmp -> fullscreenBitmap = bmp }
                        )
                    }
                }
            }

            // 3. Delegation Requests Management
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(requests, key = { it.id }) { req ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${req.state} - ${req.city} • ${req.requesterName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                }
                                IconButton(onClick = { FirebaseRepository.deleteDelegationRequest(req.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الطلب", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Library Management
            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(libraryItems, key = { it.id }) { res ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${res.category} • ${res.fileType}", fontSize = 12.sp, color = WarmGold)
                                }
                                IconButton(onClick = { FirebaseRepository.deleteLibraryResource(res.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المرجع", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }

            // 5. Broadcast Announcement
            3 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = WarmGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "إعلان عام يظهر لكل المحامين أعلى التطبيق",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = annIsMarquee,
                            onClick = { annIsMarquee = true },
                            label = { Text("شريط متحرك", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmGold,
                                selectedLabelColor = Color.Black
                            )
                        )
                        FilterChip(
                            selected = !annIsMarquee,
                            onClick = { annIsMarquee = false },
                            label = { Text("إعلان ثابت مع صورة", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmGold,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }

                    OutlinedTextField(
                        value = announcementDraft,
                        onValueChange = { announcementDraft = it },
                        label = { Text("نص الإعلان أو التنبيه...") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!annIsMarquee) {
                        OutlinedTextField(
                            value = annImageUrlDraft,
                            onValueChange = { annImageUrlDraft = it },
                            label = { Text("رابط صورة عالية الدقة HD (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { annImagePicker.launch("image/*") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    if (annImageBase64Draft.isNotBlank()) "تغيير الصورة المرفقة ✓" else "رفع صورة من الهاتف",
                                    fontSize = 12.sp
                                )
                            }
                            if (annImageBase64Draft.isNotBlank()) {
                                TextButton(onClick = { annImageBase64Draft = "" }) {
                                    Text("إزالة", fontSize = 12.sp, color = Color.Red)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                FirebaseRepository.setAnnouncement(
                                    text = announcementDraft,
                                    imageBase64 = if (annIsMarquee) "" else annImageBase64Draft,
                                    imageUrl = if (annIsMarquee) "" else annImageUrlDraft,
                                    isMarquee = annIsMarquee
                                ) { ok ->
                                    announcementStatus = if (ok) "تم نشر الإعلان بنجاح ✓" else "تعذر نشر الإعلان"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("نشر الإعلان", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                announcementDraft = ""
                                FirebaseRepository.setAnnouncement("") { ok ->
                                    announcementStatus = if (ok) "تم إخفاء الإعلان ✓" else "تعذر التحديث"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("إخفاء", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    announcementStatus?.let {
                        Text(it, fontSize = 13.sp, color = VerifiedGreen, fontWeight = FontWeight.Medium)
                    }

                    Text(
                        "إجمالي المرفوضين: $rejectedCount",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // 6. Suggestions / Complaints / Violation Reports
            4 -> {
                if (tickets.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("لا توجد اقتراحات أو شكاوى حالياً.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tickets, key = { it.id }) { ticket ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            "${ticket.type} • ${ticket.senderName}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (ticket.type == "مخالفة" || ticket.type == "شكوى") Color.Red else WarmGold
                                        )
                                        if (ticket.senderEmail.isNotBlank()) {
                                            Text(
                                                ticket.senderEmail,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                            )
                                        }
                                        Text(ticket.message, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        if (ticket.senderEmail.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    runCatching {
                                                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${ticket.senderEmail}")).apply {
                                                            putExtra(Intent.EXTRA_SUBJECT, "بخصوص ${ticket.type} في تطبيق سند المحامي")
                                                        }
                                                        context.startActivity(intent)
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                border = BorderStroke(1.dp, WarmGold)
                                            ) {
                                                Text("تواصل مع مقدم الشكوى", fontSize = 11.sp, color = WarmGold, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                    IconButton(onClick = { FirebaseRepository.deleteSupportTicket(ticket.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. Subscription Upgrade Requests & Payment Settings
            5 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "payment_editor") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "بيانات حسابات التحويل",
                                    fontWeight = FontWeight.Bold,
                                    color = WarmGold,
                                    fontSize = 15.sp
                                )
                                OutlinedTextField(
                                    value = accountNameDraft,
                                    onValueChange = { accountNameDraft = it; paymentSaveStatus = null },
                                    label = { Text("اسم صاحب الحساب") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = bankakDraft,
                                    onValueChange = { bankakDraft = it; paymentSaveStatus = null },
                                    label = { Text("رقم حساب بنكك") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = fawryDraft,
                                    onValueChange = { fawryDraft = it; paymentSaveStatus = null },
                                    label = { Text("رقم حساب فوري") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = ocashDraft,
                                    onValueChange = { ocashDraft = it; paymentSaveStatus = null },
                                    label = { Text("رقم حساب أوكاش") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        FirebaseRepository.setPaymentInfo(
                                            FirebaseRepository.PaymentInfo(
                                                accountName = accountNameDraft,
                                                bankakNumber = bankakDraft,
                                                fawryNumber = fawryDraft,
                                                ocashNumber = ocashDraft
                                            )
                                        ) { ok ->
                                            paymentSaveStatus = if (ok) "تم حفظ بيانات التحويل بنجاح ✓" else "تعذر الحفظ، تحقق من صلاحيات Firestore"
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("حفظ بيانات الدفع", fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                                paymentSaveStatus?.let { msg ->
                                    Text(
                                        msg,
                                        fontSize = 12.sp,
                                        color = if (msg.contains("✓")) VerifiedGreen else Color.Red
                                    )
                                }
                            }
                        }
                    }

                    val pendingSubs = subRequests.filter { it.status == "PENDING" }
                    if (pendingSubs.isEmpty()) {
                        item(key = "no_sub_requests") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "لا توجد طلبات ترقية قيد المراجعة حالياً ✓",
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                )
                            }
                        }
                    } else {
                        items(pendingSubs, key = { it.id }) { sub ->
                            val receiptBitmap = remember(sub.receiptBase64) {
                                if (sub.receiptBase64.isNotBlank()) {
                                    runCatching {
                                        val bytes = Base64.decode(sub.receiptBase64, Base64.DEFAULT)
                                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                    }.getOrNull()
                                } else null
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${sub.plan} • ${sub.paymentMethod}", fontWeight = FontWeight.Bold, color = WarmGold)
                                        Text(
                                            when (sub.status) {
                                                "APPROVED" -> "مفعّل ✓"
                                                "REJECTED" -> "مرفوض"
                                                else -> "قيد المراجعة"
                                            },
                                            fontSize = 11.sp,
                                            color = when (sub.status) {
                                                "APPROVED" -> VerifiedGreen
                                                "REJECTED" -> Color.Red
                                                else -> WarmGold
                                            },
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text("${sub.senderName} (${sub.senderEmail})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))

                                    if (receiptBitmap != null) {
                                        Image(
                                            bitmap = receiptBitmap.asImageBitmap(),
                                            contentDescription = "إشعار التحويل",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(170.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { fullscreenBitmap = receiptBitmap }
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { activateTargetSub = sub },
                                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) { Text("تفعيل", fontSize = 12.sp, color = Color.White) }
                                        OutlinedButton(
                                            onClick = { FirebaseRepository.updateSubscriptionStatus(sub.id, "REJECTED", sub.ownerId) {} },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) { Text("رفض", fontSize = 12.sp, color = Color.Red) }
                                        IconButton(onClick = { FirebaseRepository.deleteSubscriptionRequest(sub.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    rejectTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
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
                        rejectTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("تأكيد الرفض", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) { Text("إلغاء") }
            }
        )
    }

    activateTargetSub?.let { targetSub ->
        AlertDialog(
            onDismissRequest = { activateTargetSub = null },
            title = {
                Text(
                    "تأكيد تفعيل باقة ${targetSub.senderName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "الطلب المسجّل: ${targetSub.plan} • ${targetSub.paymentMethod}\nاختر المدة بناءً على المبلغ الفعلي في الإيصال:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Button(
                        onClick = {
                            FirebaseRepository.updateSubscriptionStatus(
                                requestId = targetSub.id,
                                newStatus = "APPROVED",
                                ownerId = targetSub.ownerId,
                                selectedPlan = "برو شهري",
                                durationDays = 30
                            ) {}
                            activateTargetSub = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("برو شهري (30 يوم) • 10,000 ج.س", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            FirebaseRepository.updateSubscriptionStatus(
                                requestId = targetSub.id,
                                newStatus = "APPROVED",
                                ownerId = targetSub.ownerId,
                                selectedPlan = "برو سنوي",
                                durationDays = 365
                            ) {}
                            activateTargetSub = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("برو سنوي (365 يوم) • 90,000 ج.س", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            FirebaseRepository.updateSubscriptionStatus(
                                requestId = targetSub.id,
                                newStatus = "APPROVED",
                                ownerId = targetSub.ownerId,
                                selectedPlan = "مكتب قانوني",
                                durationDays = 30
                            ) {}
                            activateTargetSub = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("مكتب قانوني (30 يوم) • 25,000 ج.س", color = MaterialTheme.colorScheme.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { activateTargetSub = null }) { Text("إلغاء") }
            }
        )
    }

    fullscreenBitmap?.let { bmp ->
        Dialog(
            onDismissRequest = { fullscreenBitmap = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { fullscreenBitmap = null },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "معاينة الصورة كاملة",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = accent)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun AdminLawyerCard(
    lawyer: Lawyer,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onSuspend: () -> Unit,
    onDelete: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onPreviewImage: (Bitmap) -> Unit = {}
) {
    val context = LocalContext.current
    val cardBitmap = remember(lawyer.cardImageBase64) {
        if (lawyer.cardImageBase64.isNotBlank()) {
            runCatching {
                val bytes = Base64.decode(lawyer.cardImageBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull()
        } else null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(lawyer.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                Surface(
                    color = when (lawyer.verificationStatus) {
                        VerificationStatus.VERIFIED -> VerifiedGreen.copy(alpha = 0.16f)
                        VerificationStatus.PENDING -> WarmGold.copy(alpha = 0.2f)
                        VerificationStatus.REJECTED -> Color.Red.copy(alpha = 0.15f)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        lawyer.verificationStatus.label,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = when (lawyer.verificationStatus) {
                            VerificationStatus.VERIFIED -> VerifiedGreen
                            VerificationStatus.PENDING -> WarmGold
                            VerificationStatus.REJECTED -> Color.Red
                        }
                    )
                }
            }

            Text(
                "رقم القيد: ${lawyer.barNumber} • ${lawyer.state} - ${lawyer.city}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            if (lawyer.rejectionReason.isNotBlank()) {
                Text("سبب الرفض: ${lawyer.rejectionReason}", fontSize = 12.sp, color = Color.Red)
            }

            if (cardBitmap != null) {
                Image(
                    bitmap = cardBitmap.asImageBitmap(),
                    contentDescription = "صورة بطاقة المحاماة",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onPreviewImage(cardBitmap) }
                )
            } else if (lawyer.cardImageUrl.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lawyer.cardImageUrl))) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("معاينة صورة البطاقة", fontSize = 12.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onCall, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("اتصال", fontSize = 11.sp)
                }
                OutlinedButton(onClick = onWhatsApp, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, VerifiedGreen)) {
                    Text("واتساب", fontSize = 11.sp, color = VerifiedGreen, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حظر الحساب", tint = Color.Red)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { FirebaseRepository.updateLawyerFounder(lawyer.id, !lawyer.isFounder) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (lawyer.isFounder) WarmGold else MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        if (lawyer.isFounder) "إزالة ★ مؤسس" else "منح ★ مؤسس",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lawyer.isFounder) WarmGold else MaterialTheme.colorScheme.onSurface
                    )
                }
                OutlinedButton(
                    onClick = { FirebaseRepository.updateLawyerPro(lawyer.id, !lawyer.isPro) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (lawyer.isPro) VerifiedGreen else MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        if (lawyer.isPro) "إيقاف برو" else "تفعيل برو يدوي",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lawyer.isPro) VerifiedGreen else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("توثيق", fontSize = 12.sp, color = Color.White)
                }
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("رفض", fontSize = 12.sp, color = Color.Red)
                }
                OutlinedButton(
                    onClick = onSuspend,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("تعليق", fontSize = 12.sp, color = WarmGold)
                }
            }
        }
    }
}
