package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.trackable.navigation.ROUT_PROOF
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LiveLocationScreen(navController: NavHostController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {

        Text(
            "Live Navigation",
            fontSize = 20.sp,
            modifier = Modifier.padding(16.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFE0E7FF)),
            contentAlignment = Alignment.Center
        ) {
            Text("Google Maps Integration Here")
        }

        Button(
            onClick = {
                navController.navigate(ROUT_PROOF)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4169E1))
        ) {
            Text("Arrived at Destination")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LiveLocationScreenPreview() {
    // Note: LiveLocationScreen usually needs a NavHostController
    // We can use a mock or just wrap it in a dummy UI for preview
    Box(modifier = Modifier.fillMaxSize()) {
        Text("Live Location Preview - Map Area", modifier = Modifier.align(Alignment.Center))
    }
}
