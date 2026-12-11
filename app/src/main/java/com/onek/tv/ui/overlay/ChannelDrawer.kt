package com.onek.tv.ui.overlay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.foundation.PivotOffsets
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.itemsIndexed
import androidx.tv.foundation.lazy.list.rememberTvLazyListState
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.onek.tv.data.Channel
import com.onek.tv.data.ChannelIconType
import com.onek.tv.ui.theme.GlassPalette
import kotlinx.coroutines.delay

@Composable
fun ChannelDrawer(
    channels: List<Channel>,
    activeChannel: Channel,
    activeChannelIndex: Int,
    focusRequestTick: Int,
    onChannelSelected: (Channel) -> Unit,
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberTvLazyListState(initialFirstVisibleItemIndex = activeChannelIndex)
    val itemFocusRequesters = remember(channels.size) {
        List(channels.size) { FocusRequester() }
    }

    // Scroll to and focus the currently playing channel whenever the drawer opens or active channel changes
    LaunchedEffect(activeChannelIndex, focusRequestTick, channels.size) {
        if (channels.isNotEmpty() && activeChannelIndex in channels.indices) {
            listState.scrollToItem(activeChannelIndex)
            // Yield a brief frame so TvLazyColumn attaches the target item before requesting focus
            delay(40L)
            runCatching {
                itemFocusRequesters[activeChannelIndex].requestFocus()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth(0.30f)
            .fillMaxHeight()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GlassPalette.DrawerTop,
                        GlassPalette.DrawerBottom
                    )
                )
            )
    ) {
        // Subtle top frosted-glass sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x16FFFFFF),
                            Color.Transparent
                        )
                    )
                )
        )

        // Hairline luminous glass divider along the right edge
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(1.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            GlassPalette.DrawerEdgeHighlight,
                            GlassPalette.DrawerEdgeHighlight,
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(top = 32.dp, bottom = 28.dp, start = 20.dp, end = 20.dp)
        ) {
            // Minimalist header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.LiveRed)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "1K TV",
                    color = GlassPalette.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${channels.size} CH",
                    color = GlassPalette.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Vertical channel guide powered by TvLazyColumn
            TvLazyColumn(
                state = listState,
                pivotOffsets = PivotOffsets(parentFraction = 0.35f, childFraction = 0.5f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                itemsIndexed(
                    items = channels,
                    key = { _, channel -> channel.number }
                ) { index, channel ->
                    val isPlaying = channel.number == activeChannel.number
                    ChannelRowItem(
                        channel = channel,
                        isPlaying = isPlaying,
                        focusRequester = itemFocusRequesters[index],
                        onClick = { onChannelSelected(channel) },
                        onFocused = onUserInteraction
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelRowItem(
    channel: Channel,
    isPlaying: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    onFocused: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val pillShape = RoundedCornerShape(50)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused && !isFocused) {
                    onFocused()
                }
                isFocused = focusState.isFocused
            },
        shape = ClickableSurfaceDefaults.shape(
            shape = pillShape,
            focusedShape = pillShape,
            pressedShape = pillShape
        ),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (isPlaying) GlassPalette.ItemActiveContainer else GlassPalette.ItemIdleContainer,
            contentColor = GlassPalette.TextPrimary,
            focusedContainerColor = GlassPalette.ItemFocusedContainer,
            focusedContentColor = Color.White,
            pressedContainerColor = Color(0x38FFFFFF),
            pressedContentColor = Color.White
        ),
        border = ClickableSurfaceDefaults.border(
            border = if (isPlaying) {
                Border(
                    border = BorderStroke(1.dp, Color(0x2BFFFFFF)),
                    shape = pillShape
                )
            } else {
                Border.None
            },
            focusedBorder = Border(
                border = BorderStroke(1.5.dp, GlassPalette.ItemFocusedBorder),
                shape = pillShape
            ),
            pressedBorder = Border(
                border = BorderStroke(1.5.dp, Color.White),
                shape = pillShape
            )
        ),
        glow = ClickableSurfaceDefaults.glow(
            glow = Glow.None,
            focusedGlow = Glow(
                elevationColor = GlassPalette.ItemFocusedGlow,
                elevation = 14.dp
            )
        ),
        scale = ClickableSurfaceDefaults.scale(
            scale = 1f,
            focusedScale = 1.03f,
            pressedScale = 0.99f
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            Icon(
                imageVector = channel.iconType.toVectorIcon(),
                contentDescription = channel.name,
                tint = if (isFocused || isPlaying) Color.White else Color(0xCCFFFFFF),
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = channel.formattedNumber,
                color = if (isFocused || isPlaying) Color.White else GlassPalette.TextSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = channel.name,
                color = if (isFocused || isPlaying) Color.White else GlassPalette.TextPrimary,
                fontSize = 15.sp,
                fontWeight = if (isFocused || isPlaying) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (isPlaying) {
                Spacer(modifier = Modifier.width(8.dp))
                LiveBadge()
            }
        }
    }
}

@Composable
private fun LiveBadge() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(GlassPalette.LiveBadgeBackground)
            .border(
                width = 1.dp,
                color = GlassPalette.LiveBadgeBorder,
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(GlassPalette.LiveRed)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "LIVE",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp
        )
    }
}

private fun ChannelIconType.toVectorIcon(): ImageVector = when (this) {
    ChannelIconType.NEWS -> Icons.Rounded.Newspaper
    ChannelIconType.NATURE -> Icons.Rounded.Forest
    ChannelIconType.MUSIC -> Icons.Rounded.MusicNote
    ChannelIconType.WORLD -> Icons.Rounded.Public
    ChannelIconType.MOVIES -> Icons.Rounded.Movie
    ChannelIconType.SPORTS -> Icons.Rounded.SportsSoccer
    ChannelIconType.TECH -> Icons.Rounded.Memory
    ChannelIconType.LIVE -> Icons.Rounded.LiveTv
}
