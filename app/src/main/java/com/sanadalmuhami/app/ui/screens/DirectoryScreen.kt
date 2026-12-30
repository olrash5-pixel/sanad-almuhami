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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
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
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.ui.theme.*

@Composable
fun DirectoryScreen(lawyers: List<Lawyer>) {
    var query by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf("الكل") }
    var selectedLocality by remember { mutableStateOf("الكل") }
    var selectedSpecialty by remember { mutableStateOf("الكل") }

    val localities = remember(selectedState) {
        if (selectedState == "الكل") emptyList()
        else listOf("الكل") + (SampleData.stateLocalities[selectedState] ?: emptyList())
    }

    val filtered = remember(lawyers, query, selectedState, selectedLocality, selectedSpecialty) {
        lawyers.filter { lawyer ->
            val matchesState = selectedState == "الكل" || lawyer.state == selectedState
            val matchesLocality = selectedLocality == "الكل" || lawyer.city == selectedLocality
            val matchesSpec = selectedSpecialty == "الكل" || lawyer.specialties.contains(selectedSpecialty)
            val matchesQuery = query.isBlank() ||
                lawyer.fullName.contains(query, ignoreCase = true) ||
                lawyer.city.contains(query, ignoreCase = true) ||
                lawyer.courts.any { it.contains(query, ignoreCase = true) }
            matchesState && matchesLocality && matchesSpec && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث بالاسم، المدينة، أو المحكمة...") },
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
            items(SampleData.sudanStates) { state ->
                FilterChip(
                    selected = selectedState == state,
                    onClick = {
                        selectedState = state
                        selectedLocality = "الكل"
                    },
                    label = { Text(state, fontSize = 12.sp) },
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
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SampleData.specialties) { spec ->
                FilterChip(
                    selected = selectedSpecialty == spec,
                    onClick = { selectedSpecialty = spec },
                    label = { Text(spec, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WarmGold,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { lawyer ->
                LawyerCard(lawyer)
            }
        }
    }
}

@Composable
private fun LawyerCard(lawyer: Lawyer) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lawyer.fullName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepEspresso
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "موثّق",
                        tint = VerifiedGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    color = if (lawyer.isAvailableForDelegation) Color(0xFFE8F5E9) else Color(0xFFF3EFEA),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (lawyer.isAvailableForDelegation) "متاح للإنابة" else "مشغول حالياً",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = if (lawyer.isAvailableForDelegation) VerifiedGreen else MutedText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "رقم القيد: ${lawyer.barNumber} • ${lawyer.specialties.joinToString("، ")}",
                fontSize = 12.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${lawyer.state} - ${lawyer.city} | ${lawyer.officeAddress}", fontSize = 13.sp, color = DeepEspresso)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "المحاكم: ${lawyer.courts.joinToString(" • ")}",
                fontSize = 12.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${lawyer.phone}")))
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEspresso),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اتصال", fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = {
                        val url = "https://wa.me/${lawyer.whatsapp}"
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VerifiedGreen)
                ) {
                    Text("واتساب", fontSize = 13.sp, color = VerifiedGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
