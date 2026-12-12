package com.example.cineverse.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
                    color = Color(0xFF0F171E) // Prime Blue-Black background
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
    val context = LocalContext.current
    var step by remember { mutableStateOf(1) } // 1: Phone/Email, 2: OTP, 3: Username
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("StreamBox User") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.width(420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Red and Blue Streaming Branding Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "STREAM",
                    color = Color(0xFFE50914), // Streaming Red
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "BOX",
                    color = Color(0xFF00A8E1), // Prime Blue
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "TV Streaming & VOD",
                color = Color.LightGray,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(28.dp))

            when (step) {
                1 -> {
                    Text(text = "Sign in with Mobile or Email", color = Color.White, fontSize = 18.sp)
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
                                successMessage = "OTP sent successfully to $phone! (Test OTP: 1234)"
                                Toast.makeText(context, "OTP Sent: 1234", Toast.LENGTH_LONG).show()
                            } else {
                                errorMessage = "Please enter your mobile number or email"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1))
                    ) {
                        Text("Continue (Send OTP)", color = Color.White, fontSize = 16.sp)
                    }
                }
                2 -> {
                    Text(text = "Enter Verification OTP", color = Color.White, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    successMessage?.let {
                        Text(text = it, color = Color(0xFF00A8E1), fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { otp = it },
                        label = { Text("Enter 4-digit OTP (e.g. 1234)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE50914),
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                step = 1
                                otp = ""
                            },
                            modifier = Modifier.weight(1.0f)
                        ) {
                            Text("Back", color = Color.White)
                        }
                        Button(
                            onClick = {
                                if (otp == "1234" || otp.length == 4) {
                                    step = 3
                                    errorMessage = null
                                    successMessage = null
                                    Toast.makeText(context, "OTP Verified Successfully!", Toast.LENGTH_SHORT).show()
                                } else {
                                    errorMessage = "Invalid OTP. Please enter 1234"
                                }
                            },
                            modifier = Modifier.weight(1.0f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914))
                        ) {
                            Text("Verify OTP", color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
                3 -> {
                    Text(text = "Setup Your Profile Name", color = Color.White, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username / Profile Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00A8E1),
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (username.isNotBlank()) {
                                Toast.makeText(context, "Welcome $username!", Toast.LENGTH_SHORT).show()
                                onLoginSuccess(username)
                            } else {
                                errorMessage = "Please enter a profile name"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1))
                    ) {
                        Text("Start Watching", color = Color.White, fontSize = 16.sp)
                    }
                }
            }

            errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = error, color = Color(0xFFE50914), fontSize = 14.sp)
            }
        }
    }
}
