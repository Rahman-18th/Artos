package com.java.kalkulatorkeuangan.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.R
import com.java.kalkulatorkeuangan.ui.i18n.artosStrings
import com.java.kalkulatorkeuangan.ui.theme.ArtosColors
import com.java.kalkulatorkeuangan.ui.theme.PlusJakartaSans

enum class ArtosTab {
    HOME, PENGELUARAN, BUDGET, RIWAYAT
}

@Composable
fun ArtosBottomBar(
    activeTab: ArtosTab,
    onSelectHome: () -> Unit,
    onSelectPengeluaran: () -> Unit,
    onSelectBudget: () -> Unit,
    onSelectRiwayat: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = artosStrings
    val isDark = ArtosColors.IsDark
    val fabGradient = if (isDark) {
        listOf(Color(0xFF56CC4B), Color(0xFF2B7A23))
    } else {
        listOf(Color(0xFF398231), Color(0xFF25591F))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(94.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            color = ArtosColors.CardSurface,
            shadowElevation = if (isDark) 14.dp else 10.dp,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = ArtosColors.Border,
                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BottomNavItem(
                    label = s.navHome,
                    iconRes = if (activeTab == ArtosTab.HOME) R.drawable.ic_home_active else R.drawable.ic_home_inactive,
                    active = activeTab == ArtosTab.HOME,
                    onClick = onSelectHome,
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = s.navExpense,
                    iconRes = if (activeTab == ArtosTab.PENGELUARAN) R.drawable.ic_expenditure_active else R.drawable.ic_expenditure_inactive,
                    active = activeTab == ArtosTab.PENGELUARAN,
                    onClick = onSelectPengeluaran,
                    modifier = Modifier.weight(1.15f)
                )
                Spacer(modifier = Modifier.width(72.dp))
                BottomNavItem(
                    label = s.navBudget,
                    iconRes = if (activeTab == ArtosTab.BUDGET) R.drawable.ic_budget_active else R.drawable.ic_budget_inactive,
                    active = activeTab == ArtosTab.BUDGET,
                    onClick = onSelectBudget,
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = s.navHistory,
                    iconRes = if (activeTab == ArtosTab.RIWAYAT) R.drawable.ic_history_active else R.drawable.ic_history_inactive,
                    active = activeTab == ArtosTab.RIWAYAT,
                    onClick = onSelectRiwayat,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 2.dp)
                .size(64.dp)
                .artosScaleClick(pressedScale = 0.90f, onClick = onAddClick)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.linearGradient(fabGradient))
                .border(2.5.dp, ArtosColors.CardSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_input),
                contentDescription = s.addTransactionTitle,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    @DrawableRes iconRes: Int,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetTint = if (active) ArtosColors.PrimaryGreen else ArtosColors.NavInactive
    val animatedTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = tween(durationMillis = 200),
        label = "navTint"
    )
    val animatedPillBg by animateColorAsState(
        targetValue = if (active) ArtosColors.SoftGreen else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "navPillBg"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (active) 1.10f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "navIconScale"
    )

    Column(
        modifier = modifier
            .artosScaleClick(pressedScale = 0.92f, onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(animatedPillBg)
                .then(
                    if (active) {
                        Modifier.border(
                            width = 1.dp,
                            color = ArtosColors.PrimaryGreen.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(50)
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                colorFilter = ColorFilter.tint(animatedTint),
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            color = animatedTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
