package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

import com.example.trackable.data.Job

@Composable
fun JobListScreen(
    jobs: List<Job>,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            "Assigned Deliveries",
            fontSize = 20.sp,
            color = Color(0xFF4169E1),
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        if (jobs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No deliveries assigned", color = Color.Gray)
            }
        }

        jobs.forEach { job ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onSelect(job.id) },
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Job #${job.id.takeLast(4)}", fontWeight = FontWeight.Bold)
                        Text(job.destination, fontSize = 14.sp)
                        Text(job.status, fontSize = 12.sp, color = if(job.status == "Delivered") Color(0xFF4CAF50) else Color.Gray)
                    }

                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = when(job.status) {
                                    "Delivered" -> Color(0xFF4CAF50)
                                    "In Transit" -> Color(0xFF2196F3)
                                    else -> Color(0xFFFF9800)
                                }, 
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun JobListScreenPreview() {
    JobListScreen(jobs = emptyList(), onSelect = {})
}
