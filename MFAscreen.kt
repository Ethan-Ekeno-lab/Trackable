package com.example.trackable.ui.screens.loadingscreens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit
import androidx.navigation.NavHostController
import com.example.trackable.data.AuthViewModel
import com.example.trackable.navigation.ROUT_HOME

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

@Composable
fun MFAScreen(navController: NavHostController, identifier: String, isEmail: Boolean = false) {

    val context = LocalContext.current
    val activity = context.findActivity()
    val authViewModel = AuthViewModel(navController, context)
    
    var code by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Send OTP when screen loads
    LaunchedEffect(Unit) {
        if (isEmail) {
            authViewModel.sendEmailMfaCode(identifier) {
                // Code sent callback
            }
        } else {
            if (activity == null) return@LaunchedEffect

            try {
                val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                    .setPhoneNumber(identifier)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(activity)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                            // Auto verification
                        }

                        override fun onVerificationFailed(e: FirebaseException) {
                            Toast.makeText(context, "Verification failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        }

                        override fun onCodeSent(
                            verId: String,
                            token: PhoneAuthProvider.ForceResendingToken
                        ) {
                            verificationId = verId
                        }
                    })
                    .build()

                PhoneAuthProvider.verifyPhoneNumber(options)
            } catch (e: Exception) {
                Log.e("MFAScreen", "Firebase Phone Auth failed: ${e.message}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = if (isEmail) "Enter Email Verification Code" else "Enter Phone Verification Code",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF4169E1)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Code sent to $identifier",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("6-digit code") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF4169E1),
                focusedLabelColor = Color(0xFF4169E1),
                cursorColor = Color(0xFF4169E1)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                isLoading = true
                if (isEmail) {
                    authViewModel.verifyEmailMfaCode(identifier, code) {
                        isLoading = false
                        Toast.makeText(context, "Verified!", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUT_HOME) {
                            popUpTo(0)
                        }
                    }
                } else if (verificationId != null) {
                    val credential = PhoneAuthProvider.getCredential(
                        verificationId!!,
                        code
                    )

                    FirebaseAuth.getInstance()
                        .signInWithCredential(credential)
                        .addOnCompleteListener { task ->
                            isLoading = false
                            if (task.isSuccessful) {
                                Toast.makeText(context, "Verified!", Toast.LENGTH_SHORT).show()
                                navController.navigate(ROUT_HOME) {
                                    popUpTo(0) // Clear backstack
                                }
                            } else {
                                Toast.makeText(context, "Invalid code", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4169E1))
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Verify & Continue")
            }
        }
    }
}
