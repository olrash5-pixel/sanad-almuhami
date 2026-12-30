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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.ui.theme.*

@Composable
fun RegisterScreen(onSubmitted: (String) -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var barNumber by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var cardUri by remember { mutableStateOf<Uri?>(null) }
    var submitted by remember { mutableStateOf(false) }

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
            color = SoftGoldContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Badge, contentDescription = null, tint = DeepEspresso)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        "التسجيل مجاني للمحامين فقط",
                        fontWeight = FontWeight.Bold,
                        color = DeepEspresso
                    )
                    Text(
                        "تُراجع صورة بطاقة المحاماة السارية يدوياً لضمان موثوقية المنصة.",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            }
        }

        if (submitted) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("تم إرسال طلب التوثيق بنجاح", fontWeight = FontWeight.Bold, color = DeepEspresso, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("سيتم مراجعة بطاقة المحاماة وتفعيل حسابك قريباً.", fontSize = 13.sp, color = MutedText)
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
                label = { Text("رقم الهاتف / الواتساب") },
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
                    if (cardSelected) Icons.Default.CheckCircle else Icons.Default.UploadFile,
                    contentDescription = null,
                    tint = if (cardSelected) VerifiedGreen else WarmGold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (cardSelected) "تم اختيار صورة البطاقة من الهاتف ✓" else "إرفاق صورة بطاقة المحاماة السارية",
                    color = if (cardSelected) VerifiedGreen else DeepEspresso,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = {
                    if (fullName.isNotBlank() && barNumber.isNotBlank() && cardSelected) {
                        submitted = true
                        onSubmitted(fullName.trim())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepEspresso),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("إرسال طلب التسجيل والتوثيق", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
