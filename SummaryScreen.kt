package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trackable.ui.theme.Background
import com.example.trackable.ui.theme.RoyalBlue
import com.example.trackable.ui.theme.TrackableTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliverySummaryScreen(
    pickup: String = "Nairobi Inland Container Depot",
    destination: String = "Westlands Business Park",
    onConfirm: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Logistics Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                "Review Dispatch Details",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Gray
            )
            
            Spacer(Modifier.height(16.dp))

            // Main Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    DetailRow("Pickup", pickup)
                    HorizontalDivider(Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
                    DetailRow("Destination", destination)
                    HorizontalDivider(Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
                    DetailRow("Estimated Cost", "KES 1,250.00", isPrice = true)
                    HorizontalDivider(Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
                    DetailRow("Expected Arrival", "1h 25m")
                }
            }

            Spacer(Modifier.height(24.dp))

            // Logistics Insights Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Route optimization has been applied for faster delivery.",
                        fontSize = 12.sp,
                        color = RoyalBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // Action Buttons
            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Icon(Icons.Default.Description, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Confirm & Dispatch Fleet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
            ) {
                Text("Edit Request", color = Color.Gray)
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, isPrice: Boolean = false) {
    Column {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Spacer(Modifier.height(4.dp))
        Text(
            value, 
            fontSize = 15.sp, 
            fontWeight = FontWeight.SemiBold,
            color = if (isPrice) Color(0xFF2E7D32) else Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DeliverySummaryScreenPreview() {
    TrackableTheme {
        DeliverySummaryScreen()
    }
}
