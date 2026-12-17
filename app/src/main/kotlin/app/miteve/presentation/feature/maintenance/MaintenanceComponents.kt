package app.miteve.presentation.feature.maintenance

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.miteve.core.ui.theme.MaintenanceMutedText
import app.miteve.core.ui.theme.MaintenancePillBackground
import app.miteve.core.ui.theme.MaintenanceTextGray
import app.miteve.core.ui.theme.MaintenanceTrack
import app.miteve.core.ui.theme.PrimaryBlue
import app.miteve.core.ui.theme.PrimaryBlueDark
import app.miteve.R

/** 600px radial glow from the web background: rgba(45,156,219,.07) → transparent. */
@Composable
internal fun MaintenanceGlow(
    diameter: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(diameter)
            .background(
                Brush.radialGradient(
                    colors = listOf(PrimaryBlue.copy(alpha = 0.07f), Color.Transparent),
                ),
            ),
    )
}

/** Letters logo (674x187) with fixed height and ContentScale.Fit. */
@Composable
internal fun MaintenanceLogo(
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.logo_letters),
        contentDescription = "Miteve",
        contentScale = ContentScale.Fit,
        modifier = modifier.height(height),
    )
}

/** Web 80px circle: blue radial .25→.05, .2 border and glow; 40px blue icon. */
@Composable
internal fun MaintenanceIconCircle(
    icon: ImageVector,
    circleSize: Dp,
    iconSize: Dp,
    elevation: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(circleSize)
            .shadow(
                elevation = elevation,
                shape = CircleShape,
                ambientColor = PrimaryBlue.copy(alpha = 0.35f),
                spotColor = PrimaryBlue.copy(alpha = 0.35f),
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.25f),
                        PrimaryBlue.copy(alpha = 0.05f),
                    ),
                ),
                shape = CircleShape,
            )
            .border(1.dp, PrimaryBlue.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** 48x1 blue divider at 70%. */
@Composable
internal fun MaintenanceDivider(
    width: Dp,
    modifier: Modifier = Modifier,
    height: Dp = 1.dp,
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .background(PrimaryBlue.copy(alpha = 0.7f)),
    )
}

/** 192px #2a2a2a track with animated indeterminate #2d9cdb fill. */
@Composable
internal fun MaintenanceProgressBar(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    LinearProgressIndicator(
        modifier = modifier
            .width(width)
            .height(height),
        color = PrimaryBlue,
        trackColor = MaintenanceTrack,
    )
}

/** Status pill: #2a2a2a border, #1a1a1a background, pulsing blue dot, uppercase text. */
@Composable
internal fun MaintenanceStatusPill(
    text: String,
    dotSize: Dp,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    horizontalPadding: Dp,
    verticalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "statusPulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "statusDotAlpha",
    )
    val shape = RoundedCornerShape(50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .background(MaintenancePillBackground, shape)
            .border(1.dp, MaintenanceTrack, shape)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
    ) {
        Box(
            modifier = Modifier
                .size(dotSize)
                .alpha(pulse)
                .background(PrimaryBlue, CircleShape),
        )
        Text(
            text = text.uppercase(),
            color = MaintenanceMutedText,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            letterSpacing = letterSpacing,
        )
    }
}

/**
 * CTA pill with web gradient #2d9cdb → #1a7ab8, 16px download icon and white
 * 14sp semibold text. On TV it grows ~1.3x and adds a white focus ring.
 */
@Composable
internal fun GradientPillButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTv: Boolean = false,
    focusRequester: FocusRequester? = null,
    enabled: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isTv) 12.dp else 8.dp),
        modifier = modifier
            .shadow(
                elevation = if (isTv) 16.dp else 12.dp,
                shape = shape,
                ambientColor = PrimaryBlue.copy(alpha = 0.35f),
                spotColor = PrimaryBlue.copy(alpha = 0.35f),
            )
            .background(Brush.linearGradient(listOf(PrimaryBlue, PrimaryBlueDark)), shape)
            .border(
                width = if (isTv && focused) 3.dp else 0.dp,
                color = if (isTv && focused) Color.White else Color.Transparent,
                shape = shape,
            )
            .then(
                if (focusRequester != null) {
                    Modifier.focusRequester(focusRequester)
                } else {
                    Modifier
                },
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = if (isTv) null else LocalIndication.current,
                enabled = enabled,
                onClick = onClick,
            )
            .defaultMinSize(minHeight = if (isTv) 56.dp else 48.dp)
            .padding(
                horizontal = if (isTv) 32.dp else 24.dp,
                vertical = if (isTv) 16.dp else 12.dp,
            ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(if (isTv) 20.dp else 16.dp),
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = if (isTv) 18.sp else 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** TV secondary TextButton (tv-material3 1.0 has no TextButton): white focus. */
@Composable
internal fun TvTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) Color.White else Color.Transparent,
                shape = shape,
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (focused) Color.White else MaintenanceTextGray,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
