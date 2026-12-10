package com.example.fokus_cuy.feature.home.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fokus_cuy.core.designsystem.component.FokusTopBar
import com.example.fokus_cuy.core.designsystem.modifier.entrance
import com.example.fokus_cuy.core.designsystem.theme.Dimens
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Umber

/**
 * Header Halaman Home: menggunakan FokusTopBar seragam diikuti sapaan dinamis.
 */
@Composable
fun HomeHeader(
    greetingTitle: String,
    streakDays: Int,
    userName: String = "Sobat Fokus",
    onLogoClick: () -> Unit = {},
    onAvatarClick: () -> Unit = {},
    onStreakClick: () -> Unit = {},
    onCompassClick: () -> Unit = {},
    onSpeakerClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .entrance(0)
    ) {
        FokusTopBar(
            userName = userName,
            streakDays = streakDays,
            onLogoClick = onLogoClick,
            onAvatarClick = onAvatarClick,
            onStreakClick = onStreakClick,
            onCompassClick = onCompassClick,
            onSpeakerClick = onSpeakerClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenHorizontalPadding)
                .padding(top = 4.dp, bottom = 10.dp)
        ) {
            Text(
                text = greetingTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Espresso,
                letterSpacing = (-0.3).sp,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Yuk, cicil langkah kecilmu hari ini agar target tercapai tanpa beban.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Umber,
                lineHeight = 19.sp,
                letterSpacing = 0.1.sp
            )
        }
    }
}
