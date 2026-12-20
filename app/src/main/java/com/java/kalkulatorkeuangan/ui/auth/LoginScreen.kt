package com.java.kalkulatorkeuangan.ui.auth

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.R
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans

@Composable
fun LoginScreen(
    isRegistered: Boolean,
    errorMessage: String?,
    onSubmit: (username: String, password: String) -> Unit
) {
    val s = artosStrings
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
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF306D29), Color(0xFF1F4B1A))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.artos_logo_foreground),
                contentDescription = "Artos",
                modifier = Modifier.size(44.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isRegistered) s.welcomeBack else s.createArtosAccount,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = ArtosColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isRegistered) s.loginSubtitle else s.registerSubtitle,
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
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArtosColors.PrimaryGreen,
                    unfocusedBorderColor = ArtosColors.Border,
                    focusedContainerColor = ArtosColors.Background,
                    unfocusedContainerColor = ArtosColors.Background,
                    focusedTextColor = ArtosColors.TextPrimary,
                    unfocusedTextColor = ArtosColors.TextPrimary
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
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    Text(
                        text = if (showPassword) s.hidePass else s.showPass,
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
                    unfocusedContainerColor = ArtosColors.Background,
                    focusedTextColor = ArtosColors.TextPrimary,
                    unfocusedTextColor = ArtosColors.TextPrimary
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
                    text = if (isRegistered) s.loginBtn else s.registerBtn,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    }
}
