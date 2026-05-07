package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.database.ValueEventListener
import com.example.trackable.data.AuthViewModel
import com.example.trackable.ui.theme.RoyalBlue
import com.example.trackable.ui.theme.Background
import com.example.trackable.ui.theme.TrackableTheme

@Composable
fun UserHomeScreen(
    navController: NavHostController,
    activeCount: Int = 0,
    pendingCount: Int = 0,
    alertCount: Int = 0,
    onCreateDelivery: () -> Unit,
    onViewHistory: () -> Unit,
    onTrackDelivery: () -> Unit,
    onViewSummary: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    val currentUserId = authViewModel.getCurrentUserId()
    var profilePicUrl by remember { mutableStateOf<String?>(null) }

    DisposableEffect(currentUserId) {
        var listener: com.google.firebase.database.ValueEventListener? = null
        if (currentUserId != null) {
            listener = authViewModel.observeUserData(currentUserId) { data ->
                profilePicUrl = data?.get("profilePic") as? String
            }
        }
        onDispose {
            if (currentUserId != null && listener != null) {
                authViewModel.removeObserver(currentUserId, listener)
            }
        }
    }

    Scaffold(
        bottomBar = { EnterpriseBottomBar() }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            
            // Header with User Profile concept
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Good Morning,",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Operations Manager",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RoyalBlue.copy(alpha = 0.1f))
                        .clickable { onSettingsClick() },
                    contentAlignment = Alignment.Center
                ) {
                    if (profilePicUrl != null) {
                        Image(
                            painter = rememberAsyncImagePainter(profilePicUrl),
                            contentDescription = "Profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.Person, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(24.dp))
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard("Active", String.format("%02d", activeCount), Icons.AutoMirrored.Filled.DirectionsRun, Modifier.weight(1f), RoyalBlue)
                StatCard("Pending", String.format("%02d", pendingCount), Icons.Default.Schedule, Modifier.weight(1f), Color(0xFFFF9800))
                StatCard("Alerts", String.format("%02d", alertCount), Icons.Default.Warning, Modifier.weight(1f), Color(0xFFE91E63))
            }

            Spacer(Modifier.height(32.dp))

            // Main Action with Gradient
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clickable { onCreateDelivery() },
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(RoyalBlue, Color(0xFF2B4FC1))
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(Modifier.width(20.dp))
                        Column {
                            Text("New Shipment", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("Create a logistics request", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(36.dp))

            Text(
                "Fleet Operations",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )

            Spacer(Modifier.height(16.dp))

            val menuItems = listOf(
                MenuItem("Logs", Icons.AutoMirrored.Filled.Assignment, onViewHistory, RoyalBlue),
                MenuItem("Live Map", Icons.Default.Map, onTrackDelivery, RoyalBlue),
                MenuItem("Reports", Icons.Default.Assessment, onViewSummary, RoyalBlue),
                MenuItem("Settings", Icons.Default.Settings, onSettingsClick, RoyalBlue)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(menuItems) { item ->
                    NavigationIconCard(item)
                }
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier, tint: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(tint.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon, 
                    contentDescription = null, 
                    modifier = Modifier.size(16.dp),
                    tint = tint
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
            Text(label, fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun EnterpriseBottomBar() {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val selectedColor = RoyalBlue
        val unselectedColor = Color.Gray

        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = selectedColor,
                selectedTextColor = selectedColor,
                unselectedIconColor = unselectedColor,
                unselectedTextColor = unselectedColor,
                indicatorColor = selectedColor.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = { Icon(Icons.Default.LocalShipping, contentDescription = null) },
            label = { Text("Fleet") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = selectedColor,
                selectedTextColor = selectedColor,
                unselectedIconColor = unselectedColor,
                unselectedTextColor = unselectedColor,
                indicatorColor = selectedColor.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            label = { Text("Alerts") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = selectedColor,
                selectedTextColor = selectedColor,
                unselectedIconColor = unselectedColor,
                unselectedTextColor = unselectedColor,
                indicatorColor = selectedColor.copy(alpha = 0.1f)
            )
        )
    }
}

data class MenuItem(val title: String, val icon: ImageVector, val onClick: () -> Unit, val color: Color)

@Composable
fun NavigationIconCard(item: MenuItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { item.onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(item.color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = "Tap to manage",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserHomeScreenPreview() {
    TrackableTheme {
        UserHomeScreen(
            navController = rememberNavController(),
            activeCount = 12,
            pendingCount = 5,
            alertCount = 2,
            onCreateDelivery = {},
            onViewHistory = {},
            onTrackDelivery = {},
            onViewSummary = {},
            onSettingsClick = {}
        )
    }
}
