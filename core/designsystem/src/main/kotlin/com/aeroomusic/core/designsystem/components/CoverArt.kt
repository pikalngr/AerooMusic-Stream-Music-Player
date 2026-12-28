package com.aeroomusic.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import androidx.compose.foundation.shape.RoundedCornerShape
import com.aeroomusic.core.designsystem.theme.CoverPalette

/**
 * Cover art with a deterministic gradient-and-initials placeholder. The
 * placeholder is always painted underneath, so a slow or failed image load
 * never leaves an empty hole in the layout.
 */
@Composable
fun AeroCoverArt(
    imageUrl: String?,
    title: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    seed: String = title,
    placeholderIcon: ImageVector? = null,
    contentDescription: String? = title,
) {
    val palette = CoverPalette.forText(seed)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(palette.top, palette.mid, palette.bottom)))
            .semantics {
                role = Role.Image
                contentDescription?.let { this.contentDescription = it }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(palette.accent.copy(alpha = 0.45f), Color.Transparent),
                        radius = 700f,
                    ),
                ),
        )
        if (placeholderIcon != null) {
            androidx.compose.material3.Icon(
                imageVector = placeholderIcon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.fillMaxSize(0.4f),
            )
        } else {
            val initials = title.trim().take(2).uppercase().ifEmpty { "♪" }
            Text(
                text = initials,
                color = Color.White.copy(alpha = 0.92f),
                fontFamily = MaterialTheme.typography.displaySmall.fontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                textAlign = TextAlign.Center,
            )
        }
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

internal val DefaultCoverShape = RoundedCornerShape(18.dp)
internal val CoverShapeSmall = RoundedCornerShape(12.dp)
internal val CoverShapeLarge = RoundedCornerShape(32.dp)
internal val TouchMin = 48.dp
