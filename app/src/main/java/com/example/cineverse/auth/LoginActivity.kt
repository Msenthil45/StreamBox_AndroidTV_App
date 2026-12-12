package com.example.cineverse.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cineverse.MainActivity
import com.example.cineverse.data.util.UserSessionManager
import com.example.cineverse.ui.theme.CINEVERSETheme

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = UserSessionManager(this)

        if (sessionManager.isLoggedIn) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContent {
            CINEVERSETheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F171E) // Amazon Prime dark blue background
                ) {
                    LoginScreen(
                        onLoginSuccess = { username ->
                            sessionManager.isLoggedIn = true
                            sessionManager.username = username
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    var step by remember { mutableStateOf(1) } // 1: Phone, 2: OTP, 3: Username
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("Prime Member") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.width(400.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "prime video",
                color = Color(0xFF00A8E1), // Amazon Prime blue
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))

            when (step) {
                1 -> {
                    Text(text = "Sign in to your account", color = Color.White, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Mobile number or Email") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00A8E1),
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = Color(0xFF00A8E1),
                            unfocusedLabelColor = Color.LightGray
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (phone.isNotBlank()) {
                                step = 2
                                errorMessage = null
                            } else {
                                errorMessage = "Please enter your mobile number or email"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1))
                    ) {
                        Text("Continue (Send OTP)", color = Color.White)
                    }
                }
                2 -> {
                    Text(text = "Verification OTP Sent to $phone", color = Color.White, fontSize = 16.sp)
                    Text(text = "(Hint: Enter 1234)", color = Color.LightGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { otp = it },
                        label = { Text("Enter 4-digit OTP") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (otp.isNotBlank()) {
                                step = 3
                                errorMessage = null
                            } else {
                                errorMessage = "Please enter OTP"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1))
                    ) {
                        Text("Verify OTP", color = Color.White)
                    }
                }
                3 -> {
                    Text(text = "Welcome! Choose your Profile Name", color = Color.White, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username / Profile Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (username.isNotBlank()) {
                                onLoginSuccess(username)
                            } else {
                                errorMessage = "Please enter a profile name"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1))
                    ) {
                        Text("Start Watching", color = Color.White)
                    }
                }
            }

            errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = error, color = Color.Red, fontSize = 14.sp)
            }
        }
    }
}
