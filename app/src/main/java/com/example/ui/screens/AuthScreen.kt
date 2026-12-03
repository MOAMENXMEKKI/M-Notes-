package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.data.preferences.AppLanguage
import com.example.ui.localization.AppStrings
import com.example.ui.theme.LocalPulseExtended

@Composable
fun AuthScreen(
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: (AppLanguage) -> Unit,
  onAuthSuccess: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val isAr = language == AppLanguage.AR
  var errorMessage by remember { mutableStateOf<String?>(null) }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = colors.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier
          .widthIn(max = 500.dp)
          .fillMaxWidth()
          .border(1.5.dp, colors.primary.copy(alpha = 0.4f), extended.cardShape),
        shape = extended.cardShape,
        color = colors.surface,
        tonalElevation = 4.dp,
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          // Quick EN / AR toggle
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            Row(
              modifier = Modifier
                .clip(CircleShape)
                .background(colors.surfaceVariant)
                .clickable {
                  onToggleLanguage(if (language == AppLanguage.EN) AppLanguage.AR else AppLanguage.EN)
                }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Text(
                text = if (isAr) "EN" else "عربي",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
              )
            }
          }

          Image(
            painter = painterResource(id = R.drawable.img_real_chest_01),
            contentDescription = strings.appTitle,
            modifier = Modifier
              .size(104.dp)
              .clip(CircleShape)
              .border(2.5.dp, colors.primary, CircleShape),
            contentScale = ContentScale.Crop,
          )

          Text(
            text = strings.appTitle,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurface,
          )

          Text(
            text =
              if (isAr) {
                "نسخ احتياطي تلقائي عبر Gmail، استعادة برقم الهاتف أو الكود السري، وتنبيهات ملء الشاشة للرجال فقط."
              } else {
                "Automatic Gmail cloud backups, restore by Phone or Secret Code, full-screen workout alerts & real men-only training photos."
              },
            style = MaterialTheme.typography.bodyMedium,
            color = extended.mutedText,
            textAlign = TextAlign.Center,
          )

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            AuthFeatureRow(
              icon = Icons.Rounded.CloudDone,
              text =
                if (isAr) "نسخ احتياطي سحابي تلقائي لحسابك وإعداداتك"
                else "Automatic backup of workouts, ringtones & settings",
            )
            AuthFeatureRow(
              icon = Icons.Rounded.Key,
              text =
                if (isAr) "استعادة برقم الهاتف أو Gmail + الكود السري"
                else "Restore using Phone Number or Gmail + Secret Code",
            )
            AuthFeatureRow(
              icon = Icons.Rounded.NotificationsActive,
              text =
                if (isAr) "نغمات رنين + إشعارات ملء الشاشة أو أي موقع"
                else "Custom ringtones + Full-Screen or Positioned pulsating alerts",
            )
          }

          if (errorMessage != null) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(extended.tileShape)
                .background(colors.error.copy(alpha = 0.14f))
                .padding(12.dp),
            ) {
              Text(
                text = errorMessage ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          GoogleSignInButton(
            label = if (isAr) "تسجيل الدخول عبر Google" else "Sign in with Google",
            onAuthSuccess = {
              errorMessage = null
              onAuthSuccess()
            },
            onAuthError = { msg ->
              errorMessage = msg
            },
          )
        }
      }
    }
  }
}

@Composable
private fun AuthFeatureRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
) {
  val colors = MaterialTheme.colorScheme
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(LocalPulseExtended.current.tileShape)
      .background(colors.surfaceVariant)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = colors.primary,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall,
      color = colors.onSurface,
    )
  }
}
