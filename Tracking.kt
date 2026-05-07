package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun TrackDeliveryScreen(onBack: () -> Unit = {}) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Fleet Monitor", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalBlue) },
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
        ) {
            // Map Placeholder with Enterprise Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFE8EBF2)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Map, null, modifier = Modifier.size(100.dp), tint = Color.LightGray)
                
                // Floating Action Indicator concept
                Card(
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Icon(Icons.Default.MyLocation, null, modifier = Modifier.padding(12.dp), tint = RoyalBlue)
                }
            }

            // Driver/Shipment Info Sheet
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(10.dp)
            ) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFF0F4FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = RoyalBlue)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("John Kamau", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Lead Logistics Associate", fontSize = 12.sp, color = Color.Gray)
                        }
                        IconButton(onClick = {}, modifier = Modifier.background(Color(0xFF4CAF50).copy(alpha = 0.1f), CircleShape)) {
                            Icon(Icons.Default.Call, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(20.dp))
                        }
                    }

                    HorizontalDivider(Modifier.padding(vertical = 20.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))

                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        InfoColumn("Shipment ID", "TRK-00921")
                        InfoColumn("Status", "On Route", isHighlight = true)
                        InfoColumn("ETA", "14:20 PM")
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text("View Full Manifest", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InfoColumn(label: String, value: String, isHighlight: Boolean = false) {
    Column {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(
            value, 
            fontSize = 14.sp, 
            fontWeight = FontWeight.Bold,
            color = if (isHighlight) RoyalBlue else Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrackDeliveryScreenPreview() {
    TrackableTheme {
        TrackDeliveryScreen()
    }
}
