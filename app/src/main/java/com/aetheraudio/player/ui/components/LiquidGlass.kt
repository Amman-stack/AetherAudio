package com.aetheraudio.player.ui.components

import android.content.ContentUris
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.aetheraudio.player.R
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.GlassBorderColor
import com.aetheraudio.player.ui.theme.GlassBorderSubtle
import com.aetheraudio.player.ui.theme.GlassCardBackground
import com.aetheraudio.player.ui.theme.GlassPillBackground

fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(18.dp),
    backgroundColor: Color = GlassCardBackground,
    borderColor: Color = GlassBorderColor,
    borderWidth: Dp = 0.8.dp
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.06f),
                Color.Transparent
            )
        ),
        shape = shape
    )
    .background(backgroundColor, shape)
    .border(
        width = borderWidth,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.20f),
                borderColor.copy(alpha = 0.08f)
            )
        ),
        shape = shape
    )

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    backgroundColor: Color = GlassCardBackground,
    borderColor: Color = GlassBorderColor,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassPressScale"
    )

    val clickableModifier = if (onClick != null) {
        modifier
            .scale(scale)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    } else {
        modifier.clip(shape)
    }

    Box(
        modifier = clickableModifier
            .background(backgroundColor, shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.07f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.10f)
                    )
                ),
                shape = shape
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        borderColor.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
    ) {
        content()
    }
}

@Composable
fun GlassPill(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = AmberGold,
    backgroundColor: Color = GlassPillBackground,
    borderColor: Color = GlassBorderSubtle
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor, CircleShape)
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        borderColor
                    )
                ),
                shape = CircleShape
            )
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun AmbientGlow(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = 0.36f),
                    color.copy(alpha = 0.14f),
                    Color.Transparent
                )
            )
        )
    )
}

@Composable
fun AlbumArtwork(
    albumId: Long?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    onDominantColorExtracted: ((Color) -> Unit)? = null
) {
    val context = LocalContext.current
    val artUri = remember(albumId) {
        if (albumId != null && albumId > 0L) {
            ContentUris.withAppendedId(
                Uri.parse("content://media/external/audio/albumart"),
                albumId
            )
        } else {
            null
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = R.drawable.album_art_placeholder),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (artUri != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(artUri)
                    .allowHardware(false)
                    .crossfade(true)
                    .listener(
                        onSuccess = { _, result ->
                            if (onDominantColorExtracted != null) {
                                val bmp: Bitmap? = (result.drawable as? BitmapDrawable)?.bitmap
                                if (bmp != null) {
                                    Palette.from(bmp).generate { palette ->
                                        val swatch = palette?.vibrantSwatch
                                            ?: palette?.lightVibrantSwatch
                                            ?: palette?.dominantSwatch
                                        if (swatch != null) {
                                            onDominantColorExtracted(Color(swatch.rgb))
                                        }
                                    }
                                }
                            }
                        }
                    )
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
