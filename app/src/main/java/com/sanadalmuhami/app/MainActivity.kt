package com.sanadalmuhami.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.sanadalmuhami.app.data.SampleData
import com.sanadalmuhami.app.ui.screens.DelegationRequestsScreen
import com.sanadalmuhami.app.ui.screens.DirectoryScreen
import com.sanadalmuhami.app.ui.screens.LibraryScreen
import com.sanadalmuhami.app.ui.screens.ProfileScreen
import com.sanadalmuhami.app.ui.screens.RegisterScreen
import com.sanadalmuhami.app.ui.theme.DeepEspresso
import com.sanadalmuhami.app.ui.theme.SanadAlMuhamiTheme
import com.sanadalmuhami.app.ui.theme.WarmGold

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
                SanadApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SanadApp() {
    var currentTab by remember { mutableStateOf(AppTab.REQUESTS) }
    var requests by remember { mutableStateOf(SampleData.sampleRequests) }
    var registeredName by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentTab) {
                            AppTab.REQUESTS -> "سند المحامي • الإنابات"
                            AppTab.DIRECTORY -> "دليل المحامين"
                            AppTab.LIBRARY -> "المكتبة القانونية"
                            AppTab.REGISTER -> "التسجيل والتوثيق"
                            AppTab.PROFILE -> "حسابي"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepEspresso,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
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
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (currentTab) {
                AppTab.REQUESTS -> DelegationRequestsScreen(
                    requests = requests,
                    onAddRequest = { newReq -> requests = listOf(newReq) + requests }
                )
                AppTab.DIRECTORY -> DirectoryScreen(lawyers = SampleData.sampleLawyers)
                AppTab.LIBRARY -> LibraryScreen(items = SampleData.sampleLibraryItems)
                AppTab.REGISTER -> RegisterScreen(
                    onSubmitted = { name -> registeredName = name }
                )
                AppTab.PROFILE -> ProfileScreen(registeredName = registeredName)
            }
        }
    }
}
