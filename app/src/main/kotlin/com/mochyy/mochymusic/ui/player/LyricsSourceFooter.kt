// LyricsSourceFooter.kt

package com.mochyy.mochymusic.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.component.RemoteFocus

private val LabelColor = Color.White.copy(alpha = 0.55f)

private val ButtonTextStyleCache = com.mochyy.mochymusic.ui.theme.globalTextStyle(
    TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
)
private val ButtonTextStyle: TextStyle get() = ButtonTextStyleCache.current()

// the end of the lyrics page: only the button that lets you pick another source stays.
// the source name, project credits, github links and reading-library credit were removed.
@Composable
internal fun LyricsSourceFooter(
    provider: String,
    onSwitchSource: (() -> Unit)?,
    modifier: Modifier = Modifier,
    rawLyrics: String? = null,
) {
    if (onSwitchSource == null) return
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        SwitchSourceButton(onClick = onSwitchSource)
    }
}

@Composable
private fun SwitchSourceButton(onClick: () -> Unit) {
    FooterButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        background = Color.White.copy(alpha = 0.08f),
    ) {
        FooterIcon(Icons.Rounded.SwapVert, tint = LabelColor)
        Text(text = stringResource(R.string.pc_lyrics_switch), style = ButtonTextStyle.copy(color = LabelColor))
    }
}

/** Shrinks a little while held, so a tap feels like pressing something. */
@Composable
private fun FooterButton(
    onClick: () -> Unit,
    shape: Shape,
    background: Color,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "footerButtonScale",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(background)
            .clickable(interactionSource = interaction, indication = RemoteFocus, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        content()
    }
}

@Composable
private fun FooterIcon(icon: ImageVector, tint: Color) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
}

// kept for the unison lyrics parser and its tests, the footer above no longer shows it
internal data class LyricsCredit(val songUrl: String?, val submitterName: String?, val submitterUrl: String?)

internal fun parseLyricsCredit(raw: String?): LyricsCredit? {
    if (raw.isNullOrBlank()) return null
    val line = raw.lineSequence().firstOrNull { it.trim().startsWith("[unison:") }?.trim() ?: return null
    val inner = line.removePrefix("[unison:").removeSuffix("]")
    val parts = inner.split("|", limit = 3)
    if (parts.size != 3) return null
    val videoId = parts[0].trim().takeIf { it.isNotEmpty() }
    val keyId = parts[1].trim().takeIf { it.isNotEmpty() }
    val displayName = parts[2].trim().takeIf { it.isNotEmpty() }
    if (videoId == null && displayName == null) return null
    return LyricsCredit(
        songUrl = videoId?.let { "https://unison.betterlyrics.org/song/$it" } ?: "https://unison.betterlyrics.org",
        submitterName = displayName,
        submitterUrl = keyId?.let { "https://unison.betterlyrics.org/curator/$it" },
    )
}
