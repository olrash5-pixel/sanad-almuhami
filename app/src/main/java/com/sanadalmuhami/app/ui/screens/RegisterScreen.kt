package com.sanadalmuhami.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.FirebaseRepository
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.VerificationStatus
import com.sanadalmuhami.app.ui.theme.ProBadge
import com.sanadalmuhami.app.ui.theme.VerifiedGreen
import com.sanadalmuhami.app.ui.theme.WarmGold

@Composable
fun RegisterScreen(
    existingLawyer: Lawyer? = null,
    onSubmitted: (String) -> Unit
) {
    if (existingLawyer?.verificationStatus == VerificationStatus.VERIFIED) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, VerifiedGreen)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "تم توثيق حسابك بنجاح ✓",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerifiedGreen
                    )
                    Text(
                        text = existingLawyer.fullName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (existingLawyer.barNumber.isNotBlank()) {
                        Text(
                            text = "رقم البطاقة: ${existingLawyer.barNumber}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                        )
                    }
                    if (existingLawyer.isPro) {
                        ProBadge("حساب برو مميز")
                    }
                    Text(
                        text = "أنت مسجّل ومعتمد الآن في دليل المحامين، ولا حاجة لإعادة التوثيق.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }
        return
    }

    if (existingLawyer?.verificationStatus == VerificationStatus.PENDING) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, WarmGold)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(52.dp)
                    )
                    Text(
                        text = "طلب التوثيق قيد المراجعة",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmGold
                    )
                    Text(
                        text = "تم إرسال بياناتك وبطاقة المحاماة للإدارة. سيظهر حسابك موثّقاً فور الاعتماد.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
            }
        }
        return
    }

    val context = LocalContext.current
    var fullName by remember { mutableStateOf("") }
    var barNumber by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var cardUri by remember { mutableStateOf<Uri?>(null) }
    var submitted by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            cardUri = uri
        }
    }

    val cardSelected = cardUri != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        "التسجيل مجاني للمحامين فقط",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "تُراجع صورة بطاقة المحاماة السارية يدوياً لضمان موثوقية المنصة.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        if (submitted) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = VerifiedGreen.copy(alpha = 0.14f)),
                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "تم إرسال طلب التوثيق بنجاح",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "تم حفظ بياناتك وصورة البطاقة وسيتم مراجعتها قريباً.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    )
                }
            }
        } else {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("الاسم الكامل") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = barNumber,
                onValueChange = { barNumber = it },
                label = { Text("رقم القيد / البطاقة") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state,
                    onValueChange = { state = it },
                    label = { Text("الولاية") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("المدينة / المحلية") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("رقم الهاتف / واتساب (يُضاف +249 تلقائياً)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("عنوان المكتب والمحاكم الرئيسية") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (cardSelected) VerifiedGreen else WarmGold)
            ) {
                Icon(
                    if (cardSelected) Icons.Rounded.CheckCircle else Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = if (cardSelected) VerifiedGreen else WarmGold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (cardSelected) "تم اختيار صورة البطاقة من الهاتف ✓" else "إرفاق صورة بطاقة المحاماة السارية",
                    color = if (cardSelected) VerifiedGreen else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }

            errorMessage?.let { msg ->
                Text(msg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Button(
                enabled = !isSaving,
                onClick = {
                    if (fullName.isNotBlank() && barNumber.isNotBlank() && cardSelected) {
                        isSaving = true
                        errorMessage = null
                        FirebaseRepository.registerLawyer(
                            context = context,
                            fullName = fullName.trim(),
                            barNumber = barNumber.trim(),
                            state = state.trim(),
                            city = city.trim(),
                            phone = phone.trim(),
                            officeAddress = address.trim(),
                            cardUri = cardUri
                        ) { ok, err ->
                            isSaving = false
                            if (ok) {
                                submitted = true
                                onSubmitted(fullName.trim())
                            } else {
                                errorMessage = err ?: "تعذر الإرسال، تأكد من الاتصال بالإنترنت"
                            }
                        }
                    } else {
                        errorMessage = "يرجى إدخال الاسم ورقم القيد وإرفاق صورة البطاقة."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (isSaving) "جاري الحفظ..." else "إرسال طلب التسجيل والتوثيق",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
