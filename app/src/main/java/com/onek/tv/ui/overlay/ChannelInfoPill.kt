package com.onek.tv.ui.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.onek.tv.data.Channel
import com.onek.tv.ui.theme.GlassPalette
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ChannelInfoPill(
    channel: Channel,
    modifier: Modifier = Modifier
) {
    val timeFormatter = remember {
        DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    }
    var formattedTime by remember { mutableStateOf(LocalTime.now().format(timeFormatter)) }

    LaunchedEffect(Unit) {
        while (true) {
            formattedTime = LocalTime.now().format(timeFormatter)
            delay(1_000L)
        }
    }

    val pillShape = RoundedCornerShape(50)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(pillShape)
            .background(GlassPalette.PillBackground)
            .border(
                width = 1.dp,
                color = GlassPalette.PillBorder,
                shape = pillShape
            )
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(GlassPalette.LiveRed)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = channel.formattedNumber,
            color = GlassPalette.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = channel.name,
            color = GlassPalette.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "•",
            color = GlassPalette.TextMuted,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = formattedTime,
            color = GlassPalette.TextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
