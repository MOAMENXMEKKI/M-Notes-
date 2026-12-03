package com.example

import com.example.data.cloud.FirestoreBackupRepository
import com.example.data.local.ExerciseEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppRefreshRate
import com.example.data.preferences.NotificationDisplayMode
import com.example.data.preferences.NotificationRingtoneMode
import com.example.data.preferences.TaskIconShape
import com.example.data.preferences.UserCustomization
import com.example.data.preferences.toBackupSettingsMap
import com.example.ui.components.PixarMediaCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MNotesLogicTest {

  @Test
  fun exerciseFormattedTime_handlesAllHoursCorrectly() {
    assertEquals("12:05 AM", ExerciseEntity(name = "Morning", hour = 0, minute = 5, repeatDaysCsv = "0").formattedTime())
    assertEquals("8:00 AM", ExerciseEntity(name = "Chest", hour = 8, minute = 0, repeatDaysCsv = "0").formattedTime())
    assertEquals("12:30 PM", ExerciseEntity(name = "Noon", hour = 12, minute = 30, repeatDaysCsv = "0").formattedTime())
    assertEquals("6:09 PM", ExerciseEntity(name = "Back", hour = 18, minute = 9, repeatDaysCsv = "0").formattedTime())
    assertEquals("11:59 PM", ExerciseEntity(name = "Late", hour = 23, minute = 59, repeatDaysCsv = "0").formattedTime())
  }

  @Test
  fun exerciseRepeatDaysSet_parsesAndFiltersValidDayIndices() {
    val parsed = ExerciseEntity(name = "Legs", hour = 17, minute = 0, repeatDaysCsv = "0, 2, 4, 9, -1, abc, 6").repeatDaysSet()
    assertEquals(setOf(0, 2, 4, 6), parsed)
    assertTrue(ExerciseEntity(name = "Once", hour = 9, minute = 0, repeatDaysCsv = "").repeatDaysSet().isEmpty())
  }

  @Test
  fun normalizePhone_preservesLeadingPlusAndStripsFormatting() {
    assertEquals("+201012345678", FirestoreBackupRepository.normalizePhone("  +20 101-234-5678  "))
    assertEquals("01012345678", FirestoreBackupRepository.normalizePhone("010 1234 5678"))
    assertEquals("", FirestoreBackupRepository.normalizePhone("   "))
  }

  @Test
  fun deriveVaultId_isDeterministicCanonicalAndChannelScoped() {
    val gmailA = FirestoreBackupRepository.deriveVaultId(false, "  Moamen.Gym@GMAIL.com ", "1234")
    val gmailB = FirestoreBackupRepository.deriveVaultId(false, "moamen.gym@gmail.com", " 1234 ")
    assertEquals(64, gmailA.length)
    assertTrue(gmailA.all { it in '0'..'9' || it in 'a'..'f' })
    assertEquals(gmailA, gmailB)

    val phoneA = FirestoreBackupRepository.deriveVaultId(true, "+20 101-234-5678", "secret")
    val phoneB = FirestoreBackupRepository.deriveVaultId(true, "+201012345678", "secret")
    assertEquals(phoneA, phoneB)

    // Different channel or secret code must yield distinct vault IDs
    val wrongCode = FirestoreBackupRepository.deriveVaultId(true, "+201012345678", "secret2")
    assertNotEquals(phoneA, wrongCode)

    val crossChannelA = FirestoreBackupRepository.deriveVaultId(true, "123456", "code")
    val crossChannelB = FirestoreBackupRepository.deriveVaultId(false, "123456", "code")
    assertNotEquals(crossChannelA, crossChannelB)
  }

  @Test
  fun maskIdentifier_hidesSensitivePrefix() {
    assertEquals("***5678", FirestoreBackupRepository.maskIdentifier(true, "+201012345678"))
    assertEquals("m***@gmail.com", FirestoreBackupRepository.maskIdentifier(false, "moamen@gmail.com"))
  }

  @Test
  fun userCustomization_defaultsAndBackupSettingsMapParity() {
    val defaults = UserCustomization()
    assertEquals(AppLanguage.EN, defaults.language)
    assertEquals(AppRefreshRate.HZ_120, defaults.refreshRate)
    assertEquals(TaskIconShape.CIRCLE, defaults.taskIconShape)
    assertEquals(NotificationDisplayMode.FULL_SCREEN, defaults.notificationDisplayMode)
    assertEquals(NotificationRingtoneMode.PULSATING_CHIME, defaults.notificationRingtoneMode)
    assertTrue(defaults.autoBackupEnabled)

    val backupMap = defaults.toBackupSettingsMap()
    assertEquals("HZ_120", backupMap["refreshRate"])
    assertEquals("FULL_SCREEN", backupMap["notificationDisplayMode"])
    assertEquals("PULSATING_CHIME", backupMap["notificationRingtoneMode"])
    assertEquals(true, backupMap["autoBackupEnabled"])
    // Volatile timestamp & local secret must not be serialized in settings sub-map
    assertFalse(backupMap.containsKey("lastBackupAtMillis"))
    assertFalse(backupMap.containsKey("backupSecretCode"))
  }

  @Test
  fun pixarMediaCatalog_isMenOnlyRealPhotosWithUniqueKeys() {
    assertEquals(8, PixarMediaCatalog.folders.size)
    assertEquals(63, PixarMediaCatalog.allPixarImages.size)
    val keys = PixarMediaCatalog.allPixarImages.map { it.key }
    assertEquals(keys.size, keys.toSet().size)

    val forbidden = listOf("girl", "woman", "women", "female", "lady", "bikini", "pixar_cartoon")
    PixarMediaCatalog.allPixarImages.forEach { item ->
      val combined = "${item.key} ${item.titleEn}".lowercase()
      forbidden.forEach { word ->
        assertFalse("Unexpected keyword '$word' in ${item.key}", combined.contains(word))
      }
    }

    assertNotNull(PixarMediaCatalog.findPixar("pixar:real_chest_01"))
    assertNotNull(PixarMediaCatalog.findPixar("pixar:legacy_unknown_key"))
    assertNotNull(PixarMediaCatalog.findFolder("chest"))
  }
}
