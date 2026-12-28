package com.aeroomusic.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.R
import com.aeroomusic.core.designsystem.theme.AeroBrand

/** App mark: teal glass tile with the white A, mint orbit ring and play badge. */
@Composable
fun AeroLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    @Suppress("UNUSED_PARAMETER") discColor: Color = AeroBrand.Deep,
    @Suppress("UNUSED_PARAMETER") strokeColor: Color = AeroBrand.White,
    @Suppress("UNUSED_PARAMETER") accent: Color = AeroBrand.Blush,
) {
    Image(
        painter = painterResource(id = R.drawable.aero_logo),
        contentDescription = "AerooMusic logo",
        modifier = modifier.size(size),
        contentScale = ContentScale.Crop,
    )
}

@Composable
fun AeroLogo(
    modifier: Modifier = Modifier,
    markSize: Dp = 40.dp,
    tint: Color = AeroBrand.White,
    @Suppress("UNUSED_PARAMETER") accent: Color = AeroBrand.Blush,
    showWordmark: Boolean = true,
    @Suppress("UNUSED_PARAMETER") discColor: Color = AeroBrand.Deep,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AeroLogoMark(size = markSize)
        if (showWordmark) {
            Text(
                text = "AerooMusic",
                color = tint,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
