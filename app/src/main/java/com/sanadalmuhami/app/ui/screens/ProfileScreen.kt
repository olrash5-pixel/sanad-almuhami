package com.sanadalmuhami.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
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
fun ProfileScreen(registeredName: String?) {
    var available by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
                        text = registeredName ?: "حساب محامٍ تجريبي",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepEspresso
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (registeredName != null) "قيد المراجعة (بطاقة المحاماة)" else "الباقة المجانية للمؤسسين",
                            fontSize = 13.sp,
                            color = VerifiedGreen
                        )
                    }
                }
            }
        }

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

        Surface(
            color = SoftGoldContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("المرحلة الأولى: مجانية بالكامل", fontWeight = FontWeight.Bold, color = DeepEspresso)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "جميع الخدمات الأساسية (التسجيل، البحث في الولايات والمحاكم، وطلبات الإنابة) مجانية للمحامين السودانيين.",
                    fontSize = 13.sp,
                    color = MutedText,
                    lineHeight = 19.sp
                )
            }
        }
    }
}
