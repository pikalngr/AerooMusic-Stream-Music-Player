package com.aeroomusic.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aeroomusic.core.designsystem.theme.AeroBrand
import java.io.File

@Composable
fun AeroSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = "See all",
    onAction: (() -> Unit)? = null,
    tint: Color = AeroBrand.White,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = tint,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onAction)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                )
            }
        }
    }
}

/** Small glass pill with a dot in the provider's colour. */
@Composable
fun ProviderBadge(
    providerName: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    onLight: Boolean = false,
) {
    val content = if (onLight) AeroBrand.Ink else AeroBrand.White
    val bg = if (onLight) AeroBrand.CardMuted else Color.White.copy(alpha = 0.16f)
    val borderColor = if (onLight) AeroBrand.CardMuted else Color.White.copy(alpha = 0.24f)
    Row(
        modifier = modifier
            .heightIn(min = 28.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = providerName,
            style = MaterialTheme.typography.labelSmall,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AeroTag(
    text: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White.copy(alpha = 0.18f),
    contentColor: Color = AeroBrand.White,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(13.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = contentColor, maxLines = 1)
    }
}

/** Circular avatar: profile photo when set, otherwise initials on a soft accent fill. */
@Composable
fun AeroAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 40.dp,
    containerColor: Color = Color.White.copy(alpha = 0.2f),
    contentColor: Color = AeroBrand.White,
    imagePath: String? = null,
) {
    val avatarFile = imagePath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().split(" ").take(2).joinToString("") { it.take(1).uppercase() }.ifEmpty { "A" },
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
        if (avatarFile != null) {
            AsyncImage(
                model = avatarFile,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun DotSeparator(modifier: Modifier = Modifier, color: Color = AeroBrand.OnDarkMuted) {
    Text(text = "•", color = color.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall, modifier = modifier)
}

@Composable
fun HSpacer(width: androidx.compose.ui.unit.Dp) {
    Spacer(Modifier.width(width))
}
