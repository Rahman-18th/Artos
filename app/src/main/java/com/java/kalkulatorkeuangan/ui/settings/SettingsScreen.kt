package com.java.kalkulatorkeuangan.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.R
import com.java.kalkulatorkeuangan.core.AppPreferences
import com.java.kalkulatorkeuangan.core.ArtosModels
import com.java.kalkulatorkeuangan.ui.components.ArtosEntrance
import com.java.kalkulatorkeuangan.ui.components.UserAvatar
import com.java.kalkulatorkeuangan.ui.components.artosScaleClick
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans
import com.java.kalkulatorkeuangan.ui.theme.artosTextFieldColors

@Composable
fun SettingsScreen(
    profile: ArtosModels.UserProfile,
    currentThemeMode: String,
    currentLanguageCode: String,
    onBack: () -> Unit,
    onPickAvatar: (Uri) -> Unit,
    onSaveProfile: (fullName: String, occupation: String, email: String, phone: String, bio: String) -> Unit,
    onChangeThemeMode: (String) -> Unit,
    onChangeLanguage: (String) -> Unit,
    onConfirmLogout: () -> Unit
) {
    val s = artosStrings

    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var occupation by remember(profile.occupation) { mutableStateOf(profile.occupation) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onPickAvatar(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtosColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .artosScaleClick(onClick = onBack)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ArtosColors.CardSurface)
                    .border(1.dp, ArtosColors.Border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "←",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ArtosColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = s.settingsTitle,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = ArtosColors.TextPrimary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Profile & Avatar Section
            item {
                ArtosEntrance(delayMillis = 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            iconRes = R.drawable.ic_vec_person,
                            title = s.profileSectionTitle
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.artosScaleClick {
                                    imagePickerLauncher.launch("image/*")
                                }
                            ) {
                                UserAvatar(
                                    avatarPath = profile.avatarPath,
                                    displayName = fullName.ifBlank { profile.username },
                                    size = 72.dp
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(ArtosColors.PrimaryGreen)
                                        .border(2.dp, ArtosColors.CardSurface, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_vec_camera),
                                        contentDescription = s.changePhotoBtn,
                                        tint = ArtosColors.OnPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fullName.ifBlank { profile.username.ifBlank { "User" } },
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = ArtosColors.TextPrimary
                                )
                                if (profile.username.isNotBlank()) {
                                    Text(
                                        text = "@${profile.username}",
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = ArtosColors.TextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .artosScaleClick { imagePickerLauncher.launch("image/*") }
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ArtosColors.SoftGreen)
                                        .border(1.dp, ArtosColors.PrimaryGreen.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = s.changePhotoBtn,
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = ArtosColors.PrimaryGreen
                                    )
                                }
                            }
                        }

                        ProfileField(
                            label = s.fullNameLabel,
                            value = fullName,
                            onValueChange = { fullName = it }
                        )
                        ProfileField(
                            label = s.occupationLabel,
                            value = occupation,
                            onValueChange = { occupation = it }
                        )
                        ProfileField(
                            label = s.emailLabel,
                            value = email,
                            keyboardType = KeyboardType.Email,
                            onValueChange = { email = it }
                        )
                        ProfileField(
                            label = s.phoneLabel,
                            value = phone,
                            keyboardType = KeyboardType.Phone,
                            onValueChange = { phone = it }
                        )
                        ProfileField(
                            label = s.bioLabel,
                            value = bio,
                            singleLine = false,
                            onValueChange = { bio = it }
                        )

                        Button(
                            onClick = {
                                onSaveProfile(
                                    fullName.trim(),
                                    occupation.trim(),
                                    email.trim(),
                                    phone.trim(),
                                    bio.trim()
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArtosColors.PrimaryGreen,
                                contentColor = ArtosColors.OnPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = s.saveProfileBtn,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                color = ArtosColors.OnPrimary
                            )
                        }
                    }
                }
            }

            // 2. Appearance / Dark Mode Section
            item {
                ArtosEntrance(delayMillis = 50) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            iconRes = R.drawable.ic_vec_theme,
                            title = s.appearanceSectionTitle
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeOptionChip(
                                label = "☀️ ${s.themeLight}",
                                active = currentThemeMode == AppPreferences.THEME_LIGHT,
                                onClick = { onChangeThemeMode(AppPreferences.THEME_LIGHT) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeOptionChip(
                                label = "🌙 ${s.themeDark}",
                                active = currentThemeMode == AppPreferences.THEME_DARK,
                                onClick = { onChangeThemeMode(AppPreferences.THEME_DARK) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeOptionChip(
                                label = "⚙️ ${s.themeSystem}",
                                active = currentThemeMode == AppPreferences.THEME_SYSTEM,
                                onClick = { onChangeThemeMode(AppPreferences.THEME_SYSTEM) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Language Section (ID / EN / JV with Official Flags & Javanese Gunungan Emblem)
            item {
                ArtosEntrance(delayMillis = 100) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            iconRes = R.drawable.ic_vec_language,
                            title = s.languageSectionTitle
                        )

                        LanguageOptionRow(
                            logoRes = R.drawable.ic_flag_indonesia,
                            title = "Bahasa Indonesia",
                            subtitle = "Default · Merah Putih",
                            selected = currentLanguageCode == AppPreferences.LANG_ID,
                            onClick = { onChangeLanguage(AppPreferences.LANG_ID) }
                        )
                        LanguageOptionRow(
                            logoRes = R.drawable.ic_flag_uk,
                            title = "English",
                            subtitle = "United Kingdom · International",
                            selected = currentLanguageCode == AppPreferences.LANG_EN,
                            onClick = { onChangeLanguage(AppPreferences.LANG_EN) }
                        )
                        LanguageOptionRow(
                            logoRes = R.drawable.ic_logo_jawa,
                            title = "Basa Jawa",
                            subtitle = "Gunungan Kraton · Jawa Ngoko / Alus",
                            selected = currentLanguageCode == AppPreferences.LANG_JV,
                            onClick = { onChangeLanguage(AppPreferences.LANG_JV) }
                        )
                    }
                }
            }

            // 4. Account & Logout Section
            item {
                ArtosEntrance(delayMillis = 150) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArtosColors.CardSurface)
                            .border(1.dp, ArtosColors.Border, RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            iconRes = R.drawable.ic_vec_logout,
                            title = s.accountSectionTitle
                        )

                        OutlinedButton(
                            onClick = { showLogoutDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtosColors.DangerRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_vec_logout),
                                contentDescription = s.logoutTitle,
                                tint = ArtosColors.DangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.logoutTitle,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = ArtosColors.CardSurface,
            title = {
                Text(
                    text = s.logoutTitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = ArtosColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = s.logoutConfirmMsg,
                    fontFamily = PlusJakartaSans,
                    color = ArtosColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    }
                ) {
                    Text(
                        text = s.logoutTitle,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        color = ArtosColors.DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = s.cancel,
                        fontFamily = PlusJakartaSans,
                        color = ArtosColors.PrimaryGreen
                    )
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(
    iconRes: Int,
    title: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ArtosColors.SoftGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = ArtosColors.PrimaryGreen,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = ArtosColors.TextPrimary
        )
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = PlusJakartaSans, fontSize = 12.sp) },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = artosTextFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ThemeOptionChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (active) ArtosColors.PrimaryGreen else ArtosColors.Background,
        animationSpec = tween(200),
        label = "themeChipBg"
    )
    val borderCol by animateColorAsState(
        targetValue = if (active) ArtosColors.PrimaryGreen else ArtosColors.Border,
        animationSpec = tween(200),
        label = "themeChipBorder"
    )

    Box(
        modifier = modifier
            .artosScaleClick(onClick = onClick)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
            .padding(vertical = 11.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
            color = if (active) ArtosColors.OnPrimary else ArtosColors.TextPrimary
        )
    }
}

@Composable
private fun LanguageOptionRow(
    @DrawableRes logoRes: Int,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val rowBg by animateColorAsState(
        targetValue = if (selected) ArtosColors.SoftGreen else ArtosColors.Background,
        animationSpec = tween(200),
        label = "langRowBg"
    )
    val rowBorder by animateColorAsState(
        targetValue = if (selected) ArtosColors.PrimaryGreen else ArtosColors.Border,
        animationSpec = tween(200),
        label = "langRowBorder"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "langLogoScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .artosScaleClick(pressedScale = 0.97f, onClick = onClick)
            .clip(RoundedCornerShape(14.dp))
            .background(rowBg)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = rowBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = logoRes),
                contentDescription = title,
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                    }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = ArtosColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    color = if (selected) ArtosColors.TextSecondary else ArtosColors.TextMuted
                )
            }
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(ArtosColors.PrimaryGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = ArtosColors.OnPrimary
                )
            }
        }
    }
}
