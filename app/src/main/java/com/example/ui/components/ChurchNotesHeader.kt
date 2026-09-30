package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BibleBlackBackground
import com.example.ui.theme.BibleLeatherBorder
import com.example.ui.theme.BibleLeatherCard
import com.example.ui.theme.BibleLeatherSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.GoldFoilBright
import com.example.ui.theme.GoldFoilDark
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.OfflineAmber
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmBibleTextMuted
import com.example.ui.theme.WarmBibleTextSecondary
import com.example.ui.theme.WarmBibleWhite

@Composable
fun ChurchNotesHeader(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BibleBlackBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Style 1 (Modern Sacred Minimalist): Cross symbol badge, Bold Title, Subtitle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // Gold Cross Symbol Badge on Black Leather
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(BibleLeatherCard, BibleLeatherSurface)
                        )
                    )
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(GoldFoilBright, GoldFoil, GoldFoilDark)),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                SacredCrossIcon(size = 24.dp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Church Notes",
                        color = WarmBibleWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Gold cross icon next to the Church Notes header title
                    SacredCrossIcon(
                        size = 14.dp,
                        tint = GoldFoil
                    )
                }

                Text(
                    text = "AI Sermon Transcriber & Reflection",
                    color = GoldFoilBright.copy(alpha = 0.85f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp
                )
            }
        }

        // Online / Offline Status Badge (Gold Foil Bordered)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(BibleLeatherCard)
                .border(1.dp, GoldBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) SacredEmerald else OfflineAmber)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isOnline) "Online" else "Offline",
                    color = if (isOnline) SacredEmerald else OfflineAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
