package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun LiveBlurPreviewCard(
  enabled: Boolean,
  blurRadius: Int,
  saturation: Int,
  modifier: Modifier = Modifier,
) {
  val animatedBlurDp by
    animateFloatAsState(
      targetValue = if (enabled) (blurRadius * 0.14f).coerceIn(0f, 36f) else 0f,
      animationSpec = spring(),
      label = "preview_blur",
    )
  val animatedSaturation by
    animateFloatAsState(
      targetValue = if (enabled) (saturation / 100f).coerceIn(0f, 2f) else 1f,
      animationSpec = spring(),
      label = "preview_saturation",
    )

  val colorMatrix = ColorMatrix().apply { setToSaturation(animatedSaturation) }
  val widgetShape = RoundedCornerShape(24.dp)

  Surface(
    modifier = modifier.fillMaxWidth().testTag("live_preview_card"),
    shape = MaterialTheme.shapes.large,
    tonalElevation = 4.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(216.dp)) {
      // Unblurred wallpaper background
      Image(
        painter = painterResource(id = R.drawable.img_wallpaper_preview),
        contentDescription = stringResource(R.string.cd_wallpaper_preview),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      // Top HUD label
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color.Black.copy(alpha = 0.45f),
          shape = CircleShape,
        ) {
          Text(
            text = stringResource(R.string.preview_title),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }

        AnimatedVisibility(
          visible = !enabled,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.92f),
            shape = CircleShape,
          ) {
            Text(
              text = stringResource(R.string.preview_bypass_badge),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      // Simulated One UI frosted glass widget card centered at bottom
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
            .height(128.dp)
            .clip(widgetShape)
            .border(
              width = 1.dp,
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color.White.copy(alpha = if (enabled) 0.48f else 0.22f),
                      Color.White.copy(alpha = if (enabled) 0.14f else 0.08f),
                    )
                ),
              shape = widgetShape,
            ),
      ) {
        // Blurred + saturated backdrop copy inside the widget bounds
        val backdropModifier =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && animatedBlurDp > 0.5f) {
            Modifier.fillMaxSize()
              .blur(radius = animatedBlurDp.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
          } else {
            Modifier.fillMaxSize()
          }

        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_preview),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          colorFilter = ColorFilter.colorMatrix(colorMatrix),
          modifier = backdropModifier,
        )

        // Translucent frost tint overlay
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                if (enabled) {
                  Color(0xFF0F172A).copy(alpha = 0.28f)
                } else {
                  Color(0xFF0F172A).copy(alpha = 0.72f)
                }
              )
        )

        // Simulated One UI clock + weather widget content
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.Center) {
            Text(
              text = "10:43",
              style = MaterialTheme.typography.displaySmall,
              color = Color.White,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${blurRadius}px  •  ${saturation}%",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.85f),
            )
          }

          Column(horizontalAlignment = Alignment.End) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = Color(0xFFFDE047),
                modifier = Modifier.size(22.dp),
              )
              Text(
                text = stringResource(R.string.preview_widget_temp),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
            Text(
              text = stringResource(R.string.preview_widget_city),
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.9f),
            )
            Text(
              text = stringResource(R.string.preview_widget_condition),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.72f),
            )
          }
        }
      }
    }
  }
}
