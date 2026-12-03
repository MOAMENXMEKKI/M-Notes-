package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.NavigationSoundPlayer
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.UserCustomization
import com.example.ui.state.BackupUiState
import com.example.ui.theme.LocalPulseExtended
import java.util.Date

@Composable
fun SettingsCloudBackupSection(
  customization: UserCustomization,
  userEmail: String,
  backupState: BackupUiState,
  onAutoBackupChange: (Boolean) -> Unit,
  onSaveAndBackupNow: (phoneNumber: String, secretCode: String) -> Unit,
  onRestoreOwnGmailBackup: () -> Unit,
  onRestoreWithSecretCode: (usePhoneChannel: Boolean, identifier: String, secretCode: String) -> Unit,
  onSignOut: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val isAr = customization.language == AppLanguage.AR

  var phoneInput by remember { mutableStateOf(customization.backupPhoneNumber) }
  var secretCodeInput by remember { mutableStateOf(customization.backupSecretCode) }

  LaunchedEffect(customization.backupPhoneNumber, customization.backupSecretCode) {
    if (phoneInput.isBlank() && customization.backupPhoneNumber.isNotBlank()) {
      phoneInput = customization.backupPhoneNumber
    }
    if (secretCodeInput.isBlank() && customization.backupSecretCode.isNotBlank()) {
      secretCodeInput = customization.backupSecretCode
    }
  }

  var showRecoveryForm by remember { mutableStateOf(false) }
  var recoverViaPhone by remember { mutableStateOf(true) }
  var recoverIdentifier by remember { mutableStateOf("") }
  var recoverSecretCode by remember { mutableStateOf("") }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, extended.subtleBorder, extended.cardShape),
    shape = extended.cardShape,
    color = colors.surface,
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header + Sign Out
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(colors.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CloudDone,
              contentDescription = null,
              tint = colors.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          Column {
            Text(
              text = if (isAr) "النسخ الاحتياطي التلقائي والاستعادة" else "Automatic Cloud Backup & Restore",
              style = MaterialTheme.typography.titleMedium,
              color = colors.onSurface,
            )
            Text(
              text = userEmail.ifBlank { if (isAr) "حساب Google متصل" else "Google account connected" },
              style = MaterialTheme.typography.labelSmall,
              color = colors.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(
          modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.error.copy(alpha = 0.14f))
            .clickable(onClick = onSignOut)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("cloud_sign_out_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = if (isAr) "تسجيل الخروج" else "Sign out",
            tint = colors.error,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = if (isAr) "خروج" else "Sign Out",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.error,
          )
        }
      }

      // Status / Last Backup Pill
      val statusText =
        when (backupState) {
          BackupUiState.Syncing ->
            if (isAr) "جاري المزامنة مع السحابة..." else "Syncing with cloud..."
          is BackupUiState.Synced -> {
            val formatted = DateFormat.format("MMM d · h:mm a", Date(backupState.timestampMillis)).toString()
            if (isAr) "تم النسخ الاحتياطي تلقائياً ($formatted)" else "Backed up automatically ($formatted)"
          }
          is BackupUiState.Restored ->
            if (isAr) "تمت الاستعادة بنجاح: ${backupState.countSummary}" else "Restored: ${backupState.countSummary}"
          is BackupUiState.Error -> backupState.message
          BackupUiState.Idle -> {
            if (customization.lastBackupAtMillis > 0L) {
              val formatted = DateFormat.format("MMM d · h:mm a", Date(customization.lastBackupAtMillis)).toString()
              if (isAr) "آخر نسخة احتياطية: $formatted" else "Last cloud backup: $formatted"
            } else {
              if (isAr) "المزامنة التلقائية جاهزة عند التعديل" else "Auto-backup watches changes continuously"
            }
          }
        }
      val isError = backupState is BackupUiState.Error

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(if (isError) colors.error.copy(alpha = 0.14f) else colors.primary.copy(alpha = 0.12f))
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (backupState is BackupUiState.Syncing) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            color = colors.primary,
            strokeWidth = 2.dp,
          )
        }
        Text(
          text = statusText,
          style = MaterialTheme.typography.bodySmall,
          color = if (isError) colors.error else colors.onSurface,
        )
      }

      // Auto-Backup Switch
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clip(extended.tileShape)
          .background(colors.surfaceVariant)
          .clickable {
            val next = !customization.autoBackupEnabled
            NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
            onAutoBackupChange(next)
          }
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .testTag("toggle_auto_backup"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isAr) "نسخ احتياطي تلقائي" else "Automatic Cloud Backup",
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
          )
          Text(
            text = if (isAr) "حفظ التمارين والإعدادات والنغمات تلقائياً" else "Auto-save exercises, ringtones & preferences",
            style = MaterialTheme.typography.bodySmall,
            color = extended.mutedText,
          )
        }
        Switch(
          checked = customization.autoBackupEnabled,
          onCheckedChange = onAutoBackupChange,
          colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
        )
      }

      // Phone Number + Secret Code Vault Protection Inputs
      Text(
        text =
          if (isAr) "ربط رقم الهاتف والكود السري للاستعادة من أي جهاز أو إيميل:"
          else "Link Phone Number & Secret Code for cross-device / cross-account restore:",
        style = MaterialTheme.typography.labelMedium,
        color = colors.onSurface,
      )

      OutlinedTextField(
        value = phoneInput,
        onValueChange = { phoneInput = it },
        label = { Text(if (isAr) "رقم الهاتف (اختياري للاستعادة)" else "Phone number (for recovery)") },
        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("backup_phone_input"),
      )

      OutlinedTextField(
        value = secretCodeInput,
        onValueChange = { secretCodeInput = it },
        label = { Text(if (isAr) "الكود السري (4 أحرف/أرقام فأكثر)" else "Secret recovery code (4+ chars)") },
        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp)) },
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("backup_secret_code_input"),
      )

      // Save & Backup Now + Restore Own Gmail
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(extended.tileShape)
            .background(colors.primary)
            .clickable { onSaveAndBackupNow(phoneInput, secretCodeInput) }
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("save_and_backup_now_button"),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Backup,
            contentDescription = null,
            tint = colors.onPrimary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isAr) "نسخ احتياطي الآن" else "Backup Now",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(extended.tileShape)
            .background(colors.primary.copy(alpha = 0.16f))
            .border(1.dp, colors.primary, extended.tileShape)
            .clickable(onClick = onRestoreOwnGmailBackup)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("restore_gmail_backup_button"),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.CloudDownload,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isAr) "استعادة Gmail" else "Restore Gmail",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Cross-device / Phone or Gmail + Secret Code Restore Toggle & Panel
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 44.dp)
          .clip(extended.tileShape)
          .background(colors.surfaceVariant)
          .clickable { showRecoveryForm = !showRecoveryForm }
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .testTag("toggle_code_restore_panel"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text =
            if (isAr) "استعادة برقم الهاتف أو Gmail + الكود السري"
            else "Restore via Phone Number or Gmail + Secret Code",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = colors.primary,
        )
      }

      if (showRecoveryForm) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(extended.tileShape)
            .background(colors.surfaceVariant.copy(alpha = 0.65f))
            .border(1.dp, colors.primary.copy(alpha = 0.35f), extended.tileShape)
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              true to (if (isAr) "برقم الهاتف" else "Phone Number"),
              false to (if (isAr) "بريد Gmail" else "Gmail Address"),
            ).forEach { (usePhone, label) ->
              val selected = recoverViaPhone == usePhone
              Box(
                modifier = Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 42.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (selected) colors.primary else colors.surface)
                  .clickable { recoverViaPhone = usePhone }
                  .testTag("recover_channel_${if (usePhone) "phone" else "gmail"}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (selected) colors.onPrimary else colors.onSurface,
                )
              }
            }
          }

          OutlinedTextField(
            value = recoverIdentifier,
            onValueChange = { recoverIdentifier = it },
            label = {
              Text(
                if (recoverViaPhone) {
                  if (isAr) "أدخل رقم الهاتف المحفوظ" else "Enter saved phone number"
                } else {
                  if (isAr) "أدخل حساب Gmail المحفوظ" else "Enter saved Gmail address"
                }
              )
            },
            keyboardOptions =
              KeyboardOptions(
                keyboardType = if (recoverViaPhone) KeyboardType.Phone else KeyboardType.Email
              ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("recover_identifier_input"),
          )

          OutlinedTextField(
            value = recoverSecretCode,
            onValueChange = { recoverSecretCode = it },
            label = { Text(if (isAr) "أدخل الكود السري" else "Enter secret code") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("recover_secret_code_input"),
          )

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 46.dp)
              .clip(extended.tileShape)
              .background(colors.primary)
              .clickable {
                onRestoreWithSecretCode(recoverViaPhone, recoverIdentifier, recoverSecretCode)
              }
              .padding(vertical = 10.dp)
              .testTag("confirm_code_restore_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (isAr) "استعادة النسخة الاحتياطية الآن" else "Restore Backup Now",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = colors.onPrimary,
            )
          }
        }
      }
    }
  }
}
