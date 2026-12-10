package com.example.fokus_cuy.core.designsystem.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fokus_cuy.core.designsystem.icon.CompassIcon
import com.example.fokus_cuy.core.designsystem.icon.FlameIcon
import com.example.fokus_cuy.core.designsystem.icon.FokusLogoIcon
import com.example.fokus_cuy.core.designsystem.modifier.innerHighlight
import com.example.fokus_cuy.core.designsystem.theme.Custard
import com.example.fokus_cuy.core.designsystem.theme.Dimens
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.InkBg
import com.example.fokus_cuy.core.designsystem.theme.InkBorder
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder

/**
 * Top Bar tunggal yang konsisten di seluruh 4 halaman utama (Hari Ini, Matriks, Fokus, Statistik).
 * Menjamin posisi logo, avatar profil/login, streak, panduan kompas, dan kontrol suara selalu sejajar.
 */
@Composable
fun FokusTopBar(
    userName: String,
    streakDays: Int,
    onLogoClick: () -> Unit = {},
    onAvatarClick: () -> Unit = {},
    onStreakClick: () -> Unit = {},
    onCompassClick: () -> Unit = {},
    onSpeakerClick: () -> Unit = {},
    soundEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val flicker by rememberInfiniteTransition(label = "topBarFlame").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "topBarFlameScale"
    )

    val initial = userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = Dimens.ScreenHorizontalPadding,
                vertical = Dimens.ScreenVerticalPadding
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo Brand Capsule (#1E1B18 dengan border #FFAA00/40)
        PressableSurface(
            onClick = onLogoClick,
            color = InkBg,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, InkBorder),
            pressedScale = 0.96f
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .innerHighlight(alpha = 0.12f)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                FokusLogoIcon(size = 20.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FOKUS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.3.sp
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "CUY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Sunburst,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Right Action Pills (Avatar, Streak, Compass, Speaker)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Avatar Inisial User (Membuka Profil / Login)
            PressableSurface(
                onClick = onAvatarClick,
                color = Sunburst,
                shape = CircleShape,
                border = BorderStroke(1.dp, YellowBorder),
                pressedScale = 0.9f,
                modifier = Modifier.size(34.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Espresso
                    )
                }
            }

            // Lencana Streak
            PressableSurface(
                onClick = onStreakClick,
                color = Custard,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFFF5E1A4)),
                pressedScale = 0.94f
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .innerHighlight(alpha = 0.8f)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = flicker
                            scaleY = flicker
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                    ) {
                        FlameIcon(size = 15.dp, color = Marigold)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$streakDays Hari",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso,
                        letterSpacing = 0.1.sp
                    )
                }
            }

            IconCircleButton(onClick = onCompassClick) {
                CompassIcon(size = 18.dp, color = Marigold)
            }
        }
    }
}
