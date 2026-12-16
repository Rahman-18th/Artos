package com.java.kalkulatorkeuangan.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.kalkulatorkeuangan.R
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(92.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            color = Color.White,
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = ArtosColors.Border,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BottomNavItem(
                    label = "Beranda",
                    iconRes = if (activeTab == ArtosTab.HOME) R.drawable.ic_home_active else R.drawable.ic_home_inactive,
                    active = activeTab == ArtosTab.HOME,
                    onClick = onSelectHome,
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Pengeluaran",
                    iconRes = if (activeTab == ArtosTab.PENGELUARAN) R.drawable.ic_expenditure_active else R.drawable.ic_expenditure_inactive,
                    active = activeTab == ArtosTab.PENGELUARAN,
                    onClick = onSelectPengeluaran,
                    modifier = Modifier.weight(1.15f)
                )
                Spacer(modifier = Modifier.width(74.dp))
                BottomNavItem(
                    label = "Budget",
                    iconRes = if (activeTab == ArtosTab.BUDGET) R.drawable.ic_budget_active else R.drawable.ic_budget_inactive,
                    active = activeTab == ArtosTab.BUDGET,
                    onClick = onSelectBudget,
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Riwayat",
                    iconRes = if (activeTab == ArtosTab.RIWAYAT) R.drawable.ic_history_active else R.drawable.ic_history_inactive,
                    active = activeTab == ArtosTab.RIWAYAT,
                    onClick = onSelectRiwayat,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Floating center '+' button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 2.dp)
                .size(64.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(ArtosColors.PrimaryGreen)
                .clickable(onClick = onAddClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_input),
                contentDescription = "Tambah Transaksi",
                modifier = Modifier.size(30.dp)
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
    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 10.sp,
            color = if (active) ArtosColors.PrimaryGreen else ArtosColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
