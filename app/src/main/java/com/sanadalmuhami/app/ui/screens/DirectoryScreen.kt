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
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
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
import com.sanadalmuhami.app.data.SampleData
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.ui.theme.VerifiedGreen
import com.sanadalmuhami.app.ui.theme.WarmGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(
    lawyers: List<Lawyer>,
    onRefresh: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf("الكل") }
    var selectedLocality by remember { mutableStateOf("الكل") }
    var selectedSpecialty by remember { mutableStateOf("الكل") }
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val localities = remember(selectedState) {
        if (selectedState == "الكل") emptyList()
        else listOf("الكل") + (SampleData.stateLocalities[selectedState] ?: emptyList())
    }

    val nowMillis = System.currentTimeMillis()
    val filtered = remember(lawyers, query, selectedState, selectedLocality, selectedSpecialty) {
        lawyers.filter { lawyer ->
            val isVerified = lawyer.verificationStatus == com.sanadalmuhami.app.model.VerificationStatus.VERIFIED
            val matchesState = selectedState == "الكل" || lawyer.state == selectedState
            val matchesLocality = selectedLocality == "الكل" || lawyer.city == selectedLocality
            val matchesSpec = selectedSpecialty == "الكل" || lawyer.specialties.contains(selectedSpecialty)
            val matchesQuery = query.isBlank() ||
                lawyer.fullName.contains(query, ignoreCase = true) ||
                lawyer.city.contains(query, ignoreCase = true) ||
                lawyer.courts.any { it.contains(query, ignoreCase = true) }
            isVerified && matchesState && matchesLocality && matchesSpec && matchesQuery
        }.sortedWith(
            compareByDescending<Lawyer> {
                it.isPro && (it.proExpiresAt == 0L || it.proExpiresAt > nowMillis)
            }.thenByDescending { it.isFounder }
        )
    }

    var showFilters by remember { mutableStateOf(false) }
    val hasActiveFilter = selectedState != "الكل" || selectedLocality != "الكل" || selectedSpecialty != "الكل"

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث بالاسم، المدينة، أو المحكمة...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = WarmGold) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { showFilters = !showFilters },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (showFilters || hasActiveFilter) 1.5.dp else 1.dp,
                    color = if (showFilters || hasActiveFilter) WarmGold else MaterialTheme.colorScheme.outline
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Text(
                    text = if (hasActiveFilter) "تصفية ●" else "تصفية",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (showFilters || hasActiveFilter) WarmGold else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (showFilters) {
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
}

@Composable
private fun LawyerCard(lawyer: Lawyer) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Rounded.Verified,
                        contentDescription = "موثّق",
                        tint = VerifiedGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    if (lawyer.isPro && (lawyer.proExpiresAt == 0L || lawyer.proExpiresAt > System.currentTimeMillis())) {
                        Spacer(modifier = Modifier.width(6.dp))
                        com.sanadalmuhami.app.ui.theme.ProBadge("برو")
                    }
                    if (lawyer.isFounder) {
                        Spacer(modifier = Modifier.width(6.dp))
                        com.sanadalmuhami.app.ui.theme.FounderBadge("مؤسس")
                    }
                }

                Surface(
                    color = if (lawyer.isAvailableForDelegation) VerifiedGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (lawyer.isAvailableForDelegation) "متاح للإنابة" else "مشغول حالياً",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = if (lawyer.isAvailableForDelegation) VerifiedGreen else MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            val specText = lawyer.specialties.filter { it.isNotBlank() }.joinToString("، ")
            Text(
                text = if (specText.isNotBlank()) "رقم القيد: ${lawyer.barNumber} • $specText" else "رقم القيد: ${lawyer.barNumber}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "${lawyer.state} - ${lawyer.city} | ${lawyer.officeAddress}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            val courtsText = lawyer.courts.filter { it.isNotBlank() }.joinToString(" • ")
            if (courtsText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "المحاكم: $courtsText",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            val prefs = remember { context.getSharedPreferences("sanad_prefs", android.content.Context.MODE_PRIVATE) }
            val currentUid = remember { com.sanadalmuhami.app.data.FirebaseRepository.currentUser()?.uid ?: "guest" }
            val rateKey = "rated_${currentUid}_${lawyer.id}"
            var hasRated by remember(rateKey) { mutableStateOf(prefs.getBoolean(rateKey, false)) }
            val isSelf = currentUid != "guest" && lawyer.ownerId == currentUid
            var showRateDialog by remember { mutableStateOf(false) }
            var selectedStars by remember { mutableIntStateOf(5) }
            var isSubmittingRate by remember { mutableStateOf(false) }
            var rateMessage by remember { mutableStateOf<String?>(null) }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (lawyer.ratingCount > 0) {
                    val avg = lawyer.ratingSum / lawyer.ratingCount
                    Text(
                        text = String.format(java.util.Locale.US, "★ %.1f (%d)", avg, lawyer.ratingCount),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmGold
                    )
                } else {
                    Text(
                        text = "لا توجد تقييمات بعد",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                }
                if (!isSelf) {
                    if (hasRated) {
                        Text(
                            text = "تم التقييم ✓",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerifiedGreen
                        )
                    } else {
                        TextButton(
                            onClick = {
                                selectedStars = 5
                                showRateDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("تقييم المحامي", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = WarmGold)
                        }
                    }
                }
            }
            rateMessage?.let { msg ->
                Text(msg, fontSize = 11.sp, color = VerifiedGreen)
            }

            if (showRateDialog && !hasRated) {
                AlertDialog(
                    onDismissRequest = { if (!isSubmittingRate) showRateDialog = false },
                    title = { Text("تقييم ${lawyer.fullName}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("اختر تقييمك المهني (مرة واحدة):", fontSize = 13.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..5).forEach { star ->
                                    val filled = star <= selectedStars
                                    IconButton(
                                        onClick = { selectedStars = star },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = "$star نجوم",
                                            tint = if (filled) WarmGold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "$selectedStars من 5 نجوم",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmGold
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            enabled = !isSubmittingRate && !hasRated,
                            onClick = {
                                isSubmittingRate = true
                                hasRated = true
                                prefs.edit().putBoolean(rateKey, true).apply()
                                val chosen = selectedStars
                                showRateDialog = false
                                com.sanadalmuhami.app.data.FirebaseRepository.rateLawyer(lawyer.id, chosen) { ok ->
                                    isSubmittingRate = false
                                    if (ok) {
                                        rateMessage = "شكراً لك، تم تسجيل تقييمك ($chosen ★) ✓"
                                    } else {
                                        hasRated = false
                                        prefs.edit().remove(rateKey).apply()
                                        rateMessage = "تعذر إرسال التقييم، حاول مجدداً"
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("إرسال التقييم", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRateDialog = false }) { Text("إلغاء") }
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        runCatching {
                            val formatted = com.sanadalmuhami.app.model.formatSudanWhatsApp(lawyer.phone)
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$formatted")))
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اتصال", fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = {
                        runCatching {
                            val url = "https://wa.me/${lawyer.whatsapp}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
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
