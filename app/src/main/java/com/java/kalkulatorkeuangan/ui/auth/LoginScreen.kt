package com.java.kalkulatorkeuangan.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans

@Composable
fun LoginScreen(
    isRegistered: Boolean,
    errorMessage: String?,
    onSubmit: (username: String, password: String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtosColors.Background)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(ArtosColors.PrimaryGreen, ArtosColors.PrimaryGreenDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "A",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isRegistered) "Selamat Datang Kembali" else "Buat Akun Artos",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = ArtosColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isRegistered) {
                "Masuk untuk melanjutkan pencatatan keuangan pribadimu."
            } else {
                "Atur username dan password lokal untuk melindungi data keuanganmu."
            },
            fontFamily = PlusJakartaSans,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = ArtosColors.TextSecondary
        )

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ArtosColors.CardSurface)
                .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "Username",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                placeholder = {
                    Text(
                        text = "Masukkan username",
                        fontFamily = PlusJakartaSans,
                        fontSize = 13.sp,
                        color = ArtosColors.TextMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArtosColors.PrimaryGreen,
                    unfocusedBorderColor = ArtosColors.Border,
                    focusedContainerColor = ArtosColors.Background,
                    unfocusedContainerColor = ArtosColors.Background
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Password",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = ArtosColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = {
                    Text(
                        text = "Masukkan password",
                        fontFamily = PlusJakartaSans,
                        fontSize = 13.sp,
                        color = ArtosColors.TextMuted
                    )
                },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    Text(
                        text = if (showPassword) "Tutup" else "Lihat",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = ArtosColors.PrimaryGreen,
                        modifier = Modifier
                            .clickable { showPassword = !showPassword }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArtosColors.PrimaryGreen,
                    unfocusedBorderColor = ArtosColors.Border,
                    focusedContainerColor = ArtosColors.Background,
                    unfocusedContainerColor = ArtosColors.Background
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = ArtosColors.DangerRed
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { onSubmit(username.trim(), password.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = ArtosColors.PrimaryGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (isRegistered) "Masuk" else "Buat Akun & Masuk",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    }
}
