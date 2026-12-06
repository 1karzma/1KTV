package com.onek.tv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.onek.tv.ui.theme.GlassPalette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.onek.tv.ui.overlay.ChannelDrawer
import com.onek.tv.ui.overlay.ChannelInfoPill
import com.onek.tv.ui.player.TVPlayerView

@Composable
fun TvScreen(
    viewModel: TvViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val rootFocusRequester = remember { FocusRequester() }

    // Pressing Back hides the drawer first; pressing Back again when hidden exits the app.
    BackHandler(enabled = uiState.isDrawerVisible) {
        viewModel.hideDrawer()
    }

    // Keep remote focus anchored on the root container whenever the drawer hides.
    LaunchedEffect(uiState.isDrawerVisible, uiState.isInitialized) {
        if (uiState.isInitialized && !uiState.isDrawerVisible) {
            runCatching { rootFocusRequester.requestFocus() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .focusable()
            .clickable(
                enabled = !uiState.isDrawerVisible,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { viewModel.openDrawer() }
            )
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) {
                    return@onPreviewKeyEvent false
                }

                val key = keyEvent.key
                if (!uiState.isDrawerVisible) {
                    when (key) {
                        Key.DirectionCenter,
                        Key.Enter,
                        Key.NumPadEnter,
                        Key.DirectionLeft -> {
                            viewModel.openDrawer()
                            true
                        }

                        Key.ChannelUp,
                        Key.DirectionUp,
                        Key.PageUp -> {
                            viewModel.zapChannel(delta = +1)
                            true
                        }

                        Key.ChannelDown,
                        Key.DirectionDown,
                        Key.PageDown -> {
                            viewModel.zapChannel(delta = -1)
                            true
                        }

                        else -> false
                    }
                } else {
                    when (key) {
                        Key.DirectionUp,
                        Key.DirectionDown,
                        Key.DirectionCenter,
                        Key.Enter,
                        Key.NumPadEnter -> {
                            viewModel.onDrawerInteraction()
                            false
                        }

                        // Keep focus cleanly inside the channel drawer
                        Key.DirectionLeft,
                        Key.DirectionRight -> {
                            viewModel.onDrawerInteraction()
                            true
                        }

                        Key.ChannelUp,
                        Key.PageUp -> {
                            viewModel.zapChannel(delta = +1)
                            true
                        }

                        Key.ChannelDown,
                        Key.PageDown -> {
                            viewModel.zapChannel(delta = -1)
                            true
                        }

                        else -> false
                    }
                }
            }
    ) {
        val activeChannel = uiState.activeChannel

        // 100% full-screen dual-engine video layer
        if (activeChannel != null) {
            TVPlayerView(
                url = activeChannel.url,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Left 30% frosted-glass channel drawer overlay
        AnimatedVisibility(
            visible = uiState.isInitialized && uiState.isDrawerVisible && activeChannel != null,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 220)),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 180)),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            if (activeChannel != null) {
                ChannelDrawer(
                    channels = uiState.channels,
                    activeChannel = activeChannel,
                    activeChannelIndex = uiState.activeChannelIndex,
                    focusRequestTick = uiState.focusRequestTick,
                    onChannelSelected = { channel -> viewModel.selectChannel(channel) },
                    onUserInteraction = { viewModel.onDrawerInteraction() }
                )
            }
        }

        // Top-right floating channel number shortcut badge ("CH 14")
        AnimatedVisibility(
            visible = uiState.numberBuffer.isNotEmpty(),
            enter = fadeIn(animationSpec = tween(durationMillis = 120)),
            exit = fadeOut(animationSpec = tween(durationMillis = 180)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 32.dp, end = 36.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassPalette.PillBackground)
                    .border(
                        border = BorderStroke(1.dp, GlassPalette.PillBorder),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "CH ${uiState.numberBuffer}",
                    color = GlassPalette.TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
        }

        // Bottom-right floating frosted-glass info pill ("02 Nature HD • 12:48 PM")
        AnimatedVisibility(
            visible = uiState.isInitialized && uiState.isInfoPillVisible && activeChannel != null,
            enter = fadeIn(animationSpec = tween(durationMillis = 220)) +
                slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                ),
            exit = fadeOut(animationSpec = tween(durationMillis = 240)) +
                slideOutVertically(
                    targetOffsetY = { it / 3 },
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 36.dp, bottom = 32.dp)
        ) {
            if (activeChannel != null) {
                ChannelInfoPill(channel = activeChannel)
            }
        }
    }
}
