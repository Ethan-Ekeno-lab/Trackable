package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@Composable
fun DriverHomeScreen(
    navController: NavHostController,
    assignedCount: Int = 0,
    finishedCount: Int = 0,
    onViewJobs: () -> Unit,
    onStatusChange: (Boolean) -> Unit,
    onSettingsClick: () -> Unit
) {
    var available by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    val currentUserId = authViewModel.getCurrentUserId()
    var profilePicUrl by remember { mutableStateOf<String?>(null) }

    DisposableEffect(currentUserId) {
        var listener: ValueEventListener? = null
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {

        // --- ENTERPRISE HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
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
                        Icon(Icons.Default.Person, contentDescription = null, tint = RoyalBlue)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Welcome back,",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Driver Team",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E)
                    )
                }
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .size(40.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        // --- STATUS MONITOR ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(if (available) Color(0xFF4CAF50) else Color.Gray, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Duty Status", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            if (available) "ON DUTY" else "OFF DUTY",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (available) Color(0xFF4CAF50) else Color.Gray
                        )
                    }
                }

                Switch(
                    checked = available,
                    onCheckedChange = {
                        available = it
                        onStatusChange(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = RoyalBlue
                    )
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // --- PERFORMANCE STATS ---
        Text(
            "Shift Summary",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1C1E)
        )
        
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EnterpriseStatCard("Assigned", String.format("%02d", assignedCount), Icons.Default.Inventory, Modifier.weight(1f))
            EnterpriseStatCard("Finished", String.format("%02d", finishedCount), Icons.Default.CheckCircle, Modifier.weight(1f))
            EnterpriseStatCard("Fuel (L)", "45", Icons.Default.LocalGasStation, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))

        // --- CURRENT TASK PREVIEW ---
        Text(
            "Active Assignment",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1C1E)
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .background(RoyalBlue.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, tint = RoyalBlue)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Express Delivery Manifest", fontWeight = FontWeight.Bold)
                    Text("Check job list for details", fontSize = 12.sp, color = Color.Gray)
                }
                Text("LIVE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
            }
        }

        Spacer(Modifier.weight(1f))

        // --- PRIMARY ACTION ---
        Button(
            onClick = onViewJobs,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text("Open Delivery Manifest", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun EnterpriseStatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DriverHomeScreenPreview() {
    DriverHomeScreen(
        navController = rememberNavController(),
        onViewJobs = {},
        onStatusChange = {},
        onSettingsClick = {}
    )
}
