package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.PlayerAvatarColors
import com.example.ui.theme.tabular

val AvailableCategoryIcons: List<Pair<String, ImageVector>> = listOf(
    "home" to Icons.Rounded.Home,
    "restaurant" to Icons.Rounded.Restaurant,
    "movie" to Icons.Rounded.Movie,
    "sports_cricket" to Icons.Rounded.SportsCricket,
    "groups" to Icons.Rounded.Groups,
    "celebration" to Icons.Rounded.Celebration,
    "public" to Icons.Rounded.Public,
    "auto_awesome" to Icons.Rounded.AutoAwesome,
    "star" to Icons.Rounded.Star,
    "music_note" to Icons.Rounded.MusicNote,
    "school" to Icons.Rounded.School,
    "flight" to Icons.Rounded.Flight
)

fun categoryIconForKey(key: String): ImageVector {
    return AvailableCategoryIcons.firstOrNull { it.first == key }?.second ?: Icons.Rounded.AutoAwesome
}

fun avatarColorFor(colorIndex: Int): Color {
    val safeIndex = ((colorIndex % PlayerAvatarColors.size) + PlayerAvatarColors.size) % PlayerAvatarColors.size
    return PlayerAvatarColors[safeIndex]
}

@Composable
fun StageCard(
    modifier: Modifier = Modifier,
    borderColor: Color = JawabBaaziTokens.palette.cardBorder,
    borderWidth: Dp = 1.dp,
    containerColor: Color = JawabBaaziTokens.palette.cardSurface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun PlayerAvatarBadge(
    name: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    highlighted: Boolean = false
) {
    val bgColor = avatarColorFor(colorIndex)
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val ringColor = if (highlighted) JawabBaaziTokens.palette.gold else Color.Transparent

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (highlighted) Modifier.border(2.dp, ringColor, CircleShape) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = Color(0xFF0A1128),
            maxLines = 1
        )
    }
}

@Composable
fun BroadcastPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StudioActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = JawabBaaziTokens.palette.textPrimary,
    containerColor: Color = JawabBaaziTokens.palette.cardSurface,
    borderColor: Color = JawabBaaziTokens.palette.cardBorder
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
