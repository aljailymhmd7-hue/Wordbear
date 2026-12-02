package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BearStage
import com.example.ui.components.HoneyDottedDivider
import com.example.ui.components.Soft3DCard
import com.example.ui.components.Soft3DPrimaryButton
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearOrange
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.utils.DeviceCompatibilityManager
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplashScreen(
  bearStage: BearStage,
  wordsCount: Int,
  onContinue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "splashPulse")
  val scale by infinite.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "bearBounce",
  )

  // Smooth auto-enter into Home Hub after 1.6s, or instant tap via Play button
  LaunchedEffect(Unit) {
    delay(1600)
    onContinue()
  }

  val context = LocalContext.current
  val overscan = remember(context) { DeviceCompatibilityManager.getScreenBucket(context).tvOverscanDp.dp }

  Box(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(24.dp + overscan),
    contentAlignment = Alignment.Center,
  ) {
    Soft3DCard(
      modifier = Modifier.widthIn(max = 460.dp),
      containerColor = Cream.copy(alpha = 0.94f),
      borderColor = ChocolateBrown,
      borderWidth = 3.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = BearOrange,
          shadowElevation = 4.dp,
          modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
        ) {
          Text(
            text = "WordBear Premium • No Ads",
            style = MaterialTheme.typography.labelLarge,
            color = Cream,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
          )
        }

        Box(
          modifier = Modifier
            .size(164.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(Cream)
            .border(4.dp, ChocolateBrown, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = bearStage.drawableRes),
            contentDescription = "Bebe the WordBear Mascot",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Text(
          text = "WordBear",
          style = MaterialTheme.typography.displayLarge,
          color = ChocolateBrown,
          fontWeight = FontWeight.Black,
          fontSize = 42.sp,
          textAlign = TextAlign.Center,
        )

        Text(
          text = "5 Games in 1 • 500 Levels • $wordsCount Words • Ages 3–8",
          fontFamily = Baloo2FontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          color = DarkText,
          textAlign = TextAlign.Center,
        )

        HoneyDottedDivider()

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("🍯 Honey Jar", "🐝 Daily Streak", "🛡️ Kids Safe").forEach { badge ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Cream,
              modifier = Modifier.border(2.dp, HoneyYellow, RoundedCornerShape(16.dp)),
            ) {
              Text(
                text = badge,
                style = MaterialTheme.typography.labelLarge,
                color = DarkText,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Soft3DPrimaryButton(
          onClick = onContinue,
          containerColor = ForestGrass,
          shadowLipColor = ChocolateBrown,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("splash_play_button"),
        ) {
          Text(
            text = "Play Now! 🍯",
            style = MaterialTheme.typography.headlineSmall,
            color = Cream,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }
    }
  }
}
