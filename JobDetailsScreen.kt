package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.trackable.data.Job
import com.example.trackable.data.LogisticsViewModel
import com.example.trackable.ui.theme.RoyalBlue

@Composable
fun JobDetailScreen(
    jobId: String,
    onNavigate: () -> Unit,
    onDeliver: () -> Unit
) {
    val context = LocalContext.current
    val logisticsViewModel = remember { LogisticsViewModel(context) }
    var job by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(jobId) {
        val listener = logisticsViewModel.observeJob(jobId) {
            job = it
        }
        onDispose {
            logisticsViewModel.removeJobObserver(jobId, listener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            "Job Details",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = RoyalBlue
        )

        Spacer(Modifier.height(16.dp))

        if (job == null) {
            CircularProgressIndicator(color = RoyalBlue)
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Reference: #${job!!.id.takeLast(6)}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    
                    DetailItem("Pickup", job!!.origin)
                    DetailItem("Delivery", job!!.destination)
                    DetailItem("Customer", job!!.customerName.ifEmpty { "N/A" })
                    DetailItem("Status", job!!.status)
                }
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = onNavigate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Start Navigation", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(12.dp))

            if (job!!.status != "Delivered") {
                OutlinedButton(
                    onClick = onDeliver,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Mark as Delivered", color = RoyalBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun JobDetailScreenPreview() {
    JobDetailScreen(
        jobId = "JOB-123",
        onNavigate = {},
        onDeliver = {}
    )
}
