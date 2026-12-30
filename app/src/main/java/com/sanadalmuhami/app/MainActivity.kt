package com.sanadalmuhami.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.data.FirebaseRepository
import com.sanadalmuhami.app.data.SampleData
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

private enum class AppTab(val label: String, val icon: ImageVector) {
    REQUESTS("الإنابات", Icons.Default.Gavel),
    DIRECTORY("الدليل", Icons.Default.People),
    LIBRARY("المكتبة", Icons.Default.MenuBook),
    REGISTER("التوثيق", Icons.Default.Badge),
    PROFILE("حسابي", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SanadAlMuhamiTheme {
                var showSplash by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(1400)
                    showSplash = false
                }

                if (showSplash) {
                    SplashScreen()
                } else {
                    SanadApp()
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepEspresso),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Balance,
                contentDescription = "شعار سند المحامي",
                tint = WarmGold,
                modifier = Modifier.size(84.dp)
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
private fun SanadApp() {
    var currentTab by remember { mutableStateOf(AppTab.REQUESTS) }
    var showAgenda by remember { mutableStateOf(false) }

    var requests by remember { mutableStateOf(SampleData.sampleRequests) }
    var lawyers by remember { mutableStateOf(SampleData.sampleLawyers) }
    var libraryItems by remember { mutableStateOf(SampleData.sampleLibraryItems) }
    var sessions by remember { mutableStateOf(SampleData.sampleSessions) }
    var registeredName by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val reqListener = FirebaseRepository.listenToDelegationRequests { requests = it }
        val lawyerListener = FirebaseRepository.listenToLawyers { lawyers = it }
        val libListener = FirebaseRepository.listenToLibrary { libraryItems = it }
        val sessionListener = FirebaseRepository.listenToSessions { sessions = it }
        onDispose {
            reqListener.remove()
            lawyerListener.remove()
            libListener.remove()
            sessionListener.remove()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (showAgenda) {
                            "أجندة الجلسات والتذكيرات"
                        } else {
                            when (currentTab) {
                                AppTab.REQUESTS -> "سند المحامي • الإنابات"
                                AppTab.DIRECTORY -> "دليل المحامين"
                                AppTab.LIBRARY -> "المكتبة القانونية"
                                AppTab.REGISTER -> "التسجيل والتوثيق"
                                AppTab.PROFILE -> "حسابي"
                            }
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (showAgenda) {
                        IconButton(onClick = { showAgenda = false }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                    }
                },
                actions = {
                    if (!showAgenda) {
                        IconButton(onClick = { showAgenda = true }) {
                            Icon(
                                Icons.Default.EventNote,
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
            if (!showAgenda) {
                NavigationBar(containerColor = Color.White) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepEspresso,
                                selectedTextColor = DeepEspresso,
                                indicatorColor = WarmGold.copy(alpha = 0.25f)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (showAgenda) {
                AgendaScreen(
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
            } else {
                when (currentTab) {
                    AppTab.REQUESTS -> DelegationRequestsScreen(
                        requests = requests,
                        onAddRequest = { newReq ->
                            requests = listOf(newReq) + requests
                            FirebaseRepository.addDelegationRequest(newReq) {}
                        }
                    )
                    AppTab.DIRECTORY -> DirectoryScreen(lawyers = lawyers)
                    AppTab.LIBRARY -> LibraryScreen(
                        items = libraryItems,
                        onAddResource = { newRes ->
                            libraryItems = listOf(newRes) + libraryItems
                            FirebaseRepository.addLibraryResource(newRes) {}
                        }
                    )
                    AppTab.REGISTER -> RegisterScreen(
                        onSubmitted = { name -> registeredName = name }
                    )
                    AppTab.PROFILE -> ProfileScreen(
                        registeredName = registeredName,
                        lawyers = lawyers
                    )
                }
            }
        }
    }
}
