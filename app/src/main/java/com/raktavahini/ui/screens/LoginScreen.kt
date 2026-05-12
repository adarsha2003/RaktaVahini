package com.raktavahini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raktavahini.ui.components.AppBackground
import com.raktavahini.ui.components.PremiumCard
import com.raktavahini.ui.theme.*
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.clickable
import com.raktavahini.ui.viewmodels.MainViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock

import androidx.compose.ui.unit.sp
import com.raktavahini.ui.theme.*
import com.raktavahini.ui.components.*

@Composable
fun LoginScreen(
    viewModel: MainViewModel, 
    onNavigateToSignup: () -> Unit, 
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var phoneOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }


    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Section
            Surface(
                color = BloodRed.copy(alpha = 0.05f),
                shape = CircleShape,
                modifier = Modifier.size(120.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BloodRed.copy(alpha = 0.1f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = BloodRed,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "RaktaVahini",
                style = MaterialTheme.typography.displaySmall,
                color = Black,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
            Text(
                text = "EVERY DROP COUNTS",
                style = MaterialTheme.typography.labelLarge,
                color = BloodRed,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(48.dp))

            PremiumCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = 0.dp,
                containerColor = Color.White.copy(alpha = 0.9f)
            ) {
                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
                Text(
                    text = "Sign in to continue saving lives",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = phoneOrEmail,
                    onValueChange = { phoneOrEmail = it; showError = false },
                    label = { Text("Phone or Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRed,
                        focusedLabelColor = BloodRed,
                        unfocusedBorderColor = LightGray
                    ),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = BloodRed.copy(alpha = 0.4f)) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; showError = false },
                    label = { Text("Password") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null, tint = Color.Gray)
                        }
                    },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = BloodRed.copy(alpha = 0.4f)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRed,
                        focusedLabelColor = BloodRed,
                        unfocusedBorderColor = LightGray
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onNavigateToForgotPassword) {
                        Text("Forgot Password?", style = MaterialTheme.typography.labelMedium, color = BloodRed, fontWeight = FontWeight.Bold)
                    }
                }

                if (showError) {
                    Surface(
                        color = IneligibleRed,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            color = BloodRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (phoneOrEmail.isNotBlank() && password.isNotBlank()) {
                            isLoading = true
                            showError = false
                            viewModel.login(
                                phoneOrEmail.trim(), 
                                password.trim(), 
                                onSuccess = {
                                    isLoading = false
                                    onLoginSuccess()
                                }, 
                                onError = { 
                                    isLoading = false
                                    errorMessage = it
                                    showError = true 
                                }
                            )
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = BloodRed),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Sign In", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("New to RaktaVahini? ", color = DarkGray, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Register Now",
                    color = BloodRed,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable { onNavigateToSignup() }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
