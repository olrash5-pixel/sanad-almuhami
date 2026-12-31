package com.sanadalmuhami.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.FirebaseRepository
import com.sanadalmuhami.app.data.SampleData
import com.sanadalmuhami.app.ui.screens.AdminScreen
import com.sanadalmuhami.app.ui.screens.AgendaScreen
import com.sanadalmuhami.app.ui.screens.DelegationRequestsScreen
import com.sanadalmuhami.app.ui.screens.DirectoryScreen
import com.sanadalmuhami.app.ui.screens.LibraryScreen
import com.sanadalmuhami.app.ui.screens.ProfileScreen
import com.sanadalmuhami.app.ui.screens.RegisterScreen
import com.sanadalmuhami.app.ui.theme.CreamBackground
import com.sanadalmuhami.app.ui.theme.DeepEspresso
import com.sanadalmuhami.app.ui.theme.SanadAlMuhamiTheme
import com.sanadalmuhami.app.ui.theme.WarmGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AppTab(val label: String, val icon: ImageVector) {
    REQUESTS("الإنابات", Icons.Rounded.Gavel),
    DIRECTORY("الدليل", Icons.Rounded.Groups),
    LIBRARY("المكتبة", Icons.Rounded.AutoStories),
    REGISTER("التوثيق", Icons.Rounded.VerifiedUser),
    PROFILE("حسابي", Icons.Rounded.AccountCircle)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("sanad_prefs", MODE_PRIVATE)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember {
                mutableStateOf(
                    if (prefs.contains("is_dark_theme")) prefs.getBoolean("is_dark_theme", systemDark)
                    else systemDark
                )
            }

            SanadAlMuhamiTheme(darkTheme = isDarkTheme) {
                var showSplash by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(1500)
                    showSplash = false
                }

                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(320))
                    },
                    label = "splash_transition"
                ) { splash ->
                    if (splash) {
                        SplashScreen()
                    } else {
                        SanadApp(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = {
                                val next = !isDarkTheme
                                isDarkTheme = next
                                prefs.edit().putBoolean("is_dark_theme", next).apply()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(600))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepEspresso),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Balance,
                contentDescription = "شعار سند المحامي",
                tint = WarmGold,
                modifier = Modifier.size(88.dp)
            )
            Text(
                text = "سند المحامي",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "شبكة المحامين السودانيين والإنابة القانونية",
                color = CreamBackground.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SanadApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentTab by remember { mutableStateOf(AppTab.REQUESTS) }
    var showAgenda by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }

    var requests by remember { mutableStateOf(SampleData.sampleRequests) }
    var lawyers by remember { mutableStateOf(SampleData.sampleLawyers) }
    var libraryItems by remember { mutableStateOf(SampleData.sampleLibraryItems) }
    var sessions by remember { mutableStateOf(SampleData.sampleSessions) }
    var announcement by remember { mutableStateOf("") }
    var announcementData by remember { mutableStateOf(FirebaseRepository.AnnouncementData()) }
    var appVisits by remember { mutableLongStateOf(0L) }
    var registeredName by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var lastUpdatedText by remember {
        mutableStateOf(
            java.text.SimpleDateFormat("hh:mm a", java.util.Locale("ar")).format(java.util.Date())
        )
    }

    // تسجيل زيارة جديدة عند فتح التطبيق
    LaunchedEffect(Unit) {
        FirebaseRepository.recordAppVisit()
    }

    // تحديث تلقائي احتياطي كل 5 دقائق (بالإضافة للمزامنة الفورية من Firestore)
    LaunchedEffect(Unit) {
        while (true) {
            delay(5 * 60 * 1000L)
            refreshKey++
        }
    }

    DisposableEffect(refreshKey) {
        lastUpdatedText = java.text.SimpleDateFormat("hh:mm a", java.util.Locale("ar")).format(java.util.Date())
        val reqListener = FirebaseRepository.listenToDelegationRequests { requests = it }
        val lawyerListener = FirebaseRepository.listenToLawyers { lawyers = it }
        val libListener = FirebaseRepository.listenToLibrary { libraryItems = it }
        val sessionListener = FirebaseRepository.listenToSessions { sessions = it }
        val annListener = FirebaseRepository.listenToAnnouncementData {
            announcementData = it
            announcement = it.text
        }
        val visitsListener = FirebaseRepository.listenToAppVisits { appVisits = it }
        onDispose {
            reqListener.remove()
            lawyerListener.remove()
            libListener.remove()
            sessionListener.remove()
            annListener.remove()
            visitsListener.remove()
        }
    }

    val isSubScreen = showAgenda || showAdmin
    val screenKey = when {
        showAdmin -> "ADMIN"
        showAgenda -> "AGENDA"
        else -> currentTab.name
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    AnimatedContent(
                        targetState = when {
                            showAdmin -> "لوحة الإدارة الكاملة"
                            showAgenda -> "أجندة الجلسات والتذكيرات"
                            else -> when (currentTab) {
                                AppTab.REQUESTS -> "سند المحامي • الإنابات"
                                AppTab.DIRECTORY -> "دليل المحامين"
                                AppTab.LIBRARY -> "المكتبة القانونية"
                                AppTab.REGISTER -> "التسجيل والتوثيق"
                                AppTab.PROFILE -> "حسابي"
                            }
                        },
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                        },
                        label = "title_transition"
                    ) { titleText ->
                        Text(text = titleText, fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    if (isSubScreen) {
                        IconButton(onClick = {
                            showAgenda = false
                            showAdmin = false
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "تبديل الثيم",
                            tint = WarmGold
                        )
                    }
                    if (!isSubScreen) {
                        IconButton(onClick = { showAgenda = true }) {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = "أجندة الجلسات",
                                tint = WarmGold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepEspresso,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !isSubScreen,
                enter = expandVertically() + fadeIn(tween(200)),
                exit = shrinkVertically() + fadeOut(tween(150))
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    val currentUidForNav = FirebaseRepository.currentUser()?.uid
                    val isVerifiedUser = currentUidForNav != null && lawyers.any {
                        it.ownerId == currentUidForNav &&
                            it.verificationStatus == com.sanadalmuhami.app.model.VerificationStatus.VERIFIED
                    }
                    AppTab.entries.forEach { tab ->
                        val isAgendaSlot = tab == AppTab.REGISTER && isVerifiedUser
                        val tabLabel = if (isAgendaSlot) "الجلسات" else tab.label
                        val tabIcon = if (isAgendaSlot) Icons.Rounded.CalendarMonth else tab.icon
                        NavigationBarItem(
                            selected = if (isAgendaSlot) showAgenda else currentTab == tab,
                            onClick = {
                                if (isAgendaSlot) {
                                    showAgenda = true
                                } else {
                                    showAgenda = false
                                    currentTab = tab
                                }
                            },
                            icon = { Icon(tabIcon, contentDescription = tabLabel) },
                            label = { Text(tabLabel) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                indicatorColor = WarmGold.copy(alpha = 0.25f)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            var showAnnouncementDialog by remember { mutableStateOf(false) }
            var dismissedAnnouncement by remember { mutableStateOf("") }

            AnimatedVisibility(
                visible = announcement.isNotBlank() && announcement != dismissedAnnouncement && !showAdmin && !showAgenda && currentTab == AppTab.REQUESTS,
                enter = expandVertically(tween(280)) + fadeIn(tween(280)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
            ) {
                Surface(
                    color = WarmGold.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAnnouncementDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = announcement,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                            maxLines = if (announcementData.isMarquee) 1 else 2,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = if (announcementData.isMarquee) {
                                Modifier
                                    .weight(1f)
                                    .basicMarquee(iterations = Int.MAX_VALUE)
                            } else {
                                Modifier.weight(1f)
                            }
                        )
                        TextButton(
                            onClick = { dismissedAnnouncement = announcement },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("إخفاء", fontSize = 11.sp, color = WarmGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (showAnnouncementDialog) {
                val annBitmap = remember(announcementData.imageBase64) {
                    if (announcementData.imageBase64.isNotBlank()) {
                        runCatching {
                            val bytes = android.util.Base64.decode(announcementData.imageBase64, android.util.Base64.DEFAULT)
                            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        }.getOrNull()
                    } else null
                }
                AlertDialog(
                    onDismissRequest = { showAnnouncementDialog = false },
                    title = { Text("إعلان الإدارة", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (annBitmap != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = annBitmap.asImageBitmap(),
                                    contentDescription = "صورة الإعلان",
                                    contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 260.dp)
                                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                )
                            } else if (announcementData.imageUrl.isNotBlank()) {
                                androidx.compose.ui.viewinterop.AndroidView(
                                    factory = { ctx ->
                                        android.webkit.WebView(ctx).apply {
                                            settings.loadWithOverviewMode = true
                                            settings.useWideViewPort = true
                                            loadUrl(announcementData.imageUrl)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                )
                            }
                            if (announcement.isNotBlank()) {
                                Text(
                                    text = announcement,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showAnnouncementDialog = false }) {
                            Text("إغلاق", fontWeight = FontWeight.Bold, color = WarmGold)
                        }
                    }
                )
            }

            if (!isSubScreen) {
                Text(
                    text = "آخر تحديث: $lastUpdatedText  •  اسحب للأسفل للتحديث اليدوي",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            AnimatedContent(
                targetState = screenKey,
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 12 }) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 12 })
                },
                modifier = Modifier.weight(1f),
                label = "screen_transition"
            ) { key ->
                when (key) {
                    "ADMIN" -> AdminScreen(
                        lawyers = lawyers,
                        requests = requests,
                        libraryItems = libraryItems,
                        currentAnnouncement = announcement,
                        visitsCount = appVisits
                    )
                    "AGENDA" -> AgendaScreen(
                        sessions = sessions,
                        onAddSession = { newSession ->
                            sessions = listOf(newSession) + sessions
                            FirebaseRepository.addSession(newSession) {}
                        },
                        onDeleteSession = { id ->
                            sessions = sessions.filterNot { it.id == id }
                            FirebaseRepository.deleteSession(id)
                        }
                    )
                    AppTab.REQUESTS.name -> DelegationRequestsScreen(
                        requests = requests,
                        onAddRequest = { newReq ->
                            requests = listOf(newReq) + requests
                            FirebaseRepository.addDelegationRequest(newReq) {}
                        },
                        onRefresh = { refreshKey++ }
                    )
                    AppTab.DIRECTORY.name -> DirectoryScreen(
                        lawyers = lawyers,
                        onRefresh = { refreshKey++ }
                    )
                    AppTab.LIBRARY.name -> {
                        val currentUid = FirebaseRepository.currentUser()?.uid
                        val myLawyer = if (currentUid != null) lawyers.firstOrNull { it.ownerId == currentUid } else null
                        val isProActive = myLawyer != null && (
                            myLawyer.isFounder ||
                                (myLawyer.isPro && (myLawyer.proExpiresAt == 0L || myLawyer.proExpiresAt > System.currentTimeMillis()))
                            )
                        val isCurrentUserPro = FirebaseRepository.isCurrentUserAdmin() || isProActive
                        LibraryScreen(
                            items = libraryItems,
                            isProUser = isCurrentUserPro,
                            onUpgradeClick = { currentTab = AppTab.PROFILE },
                            onAddResource = { newRes ->
                                libraryItems = listOf(newRes) + libraryItems
                                FirebaseRepository.addLibraryResource(newRes) {}
                            },
                            onRefresh = { refreshKey++ }
                        )
                    }
                    AppTab.REGISTER.name -> {
                        val currentUid = FirebaseRepository.currentUser()?.uid
                        val myLawyer = if (currentUid != null) {
                            lawyers.firstOrNull { it.ownerId == currentUid }
                        } else null
                        RegisterScreen(
                            existingLawyer = myLawyer,
                            onSubmitted = { name -> registeredName = name }
                        )
                    }
                    AppTab.PROFILE.name -> ProfileScreen(
                        registeredName = registeredName,
                        lawyers = lawyers,
                        onOpenAdmin = { showAdmin = true }
                    )
                }
            }
        }
    }
}
