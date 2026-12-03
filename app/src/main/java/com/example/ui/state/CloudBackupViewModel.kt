package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.FirestoreBackupRepository
import com.example.data.local.DotMNoteRepository
import com.example.data.local.ExerciseEntity
import com.example.data.local.SupplyEntity
import com.example.data.preferences.UserCustomization
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

sealed interface BackupUiState {
  data object Idle : BackupUiState
  data object Syncing : BackupUiState
  data class Synced(val timestampMillis: Long) : BackupUiState
  data class Restored(val countSummary: String) : BackupUiState
  data class Error(val message: String) : BackupUiState
}

@OptIn(FlowPreview::class)
class CloudBackupViewModel(
  private val backupRepository: FirestoreBackupRepository,
  private val noteRepository: DotMNoteRepository,
  private val prefsRepository: UserPreferencesRepository,
  private val currentUserId: String,
  val userEmail: String,
) : ViewModel() {

  private val _backupState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
  val backupState: StateFlow<BackupUiState> = _backupState.asStateFlow()

  private var skipNextAutoSync = false

  init {
    viewModelScope.launch {
      combine(
        noteRepository.exercises,
        noteRepository.supplies,
        prefsRepository.customizationFlow,
      ) { exercises, supplies, customization ->
        Triple(exercises, supplies, customization)
      }
        .distinctUntilChanged { old, new ->
          old.first == new.first &&
            old.second == new.second &&
            old.third.copy(lastBackupAtMillis = 0L) == new.third.copy(lastBackupAtMillis = 0L)
        }
        .debounce(1800L)
        .collect { (exercises, supplies, customization) ->
          if (skipNextAutoSync) {
            skipNextAutoSync = false
            return@collect
          }
          if (customization.autoBackupEnabled && (exercises.isNotEmpty() || supplies.isNotEmpty())) {
            performBackupInternal(
              exercises = exercises,
              supplies = supplies,
              customization = customization,
              phoneNumber = customization.backupPhoneNumber,
              secretCode = customization.backupSecretCode,
              silent = true,
            )
          }
        }
    }
  }

  fun backupNow(
    exercises: List<ExerciseEntity>,
    supplies: List<SupplyEntity>,
    customization: UserCustomization,
    phoneNumber: String,
    secretCode: String,
  ) {
    viewModelScope.launch {
      prefsRepository.setBackupRecoveryCredentials(phoneNumber, secretCode)
      performBackupInternal(
        exercises = exercises,
        supplies = supplies,
        customization = customization,
        phoneNumber = phoneNumber,
        secretCode = secretCode,
        silent = false,
      )
    }
  }

  private suspend fun performBackupInternal(
    exercises: List<ExerciseEntity>,
    supplies: List<SupplyEntity>,
    customization: UserCustomization,
    phoneNumber: String,
    secretCode: String,
    silent: Boolean,
  ) {
    if (!silent) {
      _backupState.value = BackupUiState.Syncing
    }
    val res =
      backupRepository.saveAutomaticBackup(
        exercises = exercises,
        supplies = supplies,
        customization = customization,
        phoneNumber = phoneNumber,
        secretCode = secretCode,
      )
    res.fold(
      onSuccess = { ts ->
        prefsRepository.setLastBackupAtMillis(ts)
        _backupState.value = BackupUiState.Synced(ts)
      },
      onFailure = { err ->
        _backupState.value = BackupUiState.Error(err.localizedMessage ?: "Cloud backup failed")
      },
    )
  }

  fun restoreOwnGmailBackup() {
    viewModelScope.launch {
      _backupState.value = BackupUiState.Syncing
      val res = backupRepository.restoreOwnLatestBackup()
      res.fold(
        onSuccess = { snapshot ->
          if (snapshot == null) {
            _backupState.value = BackupUiState.Error("No backup found yet for this Gmail account.")
          } else {
            skipNextAutoSync = true
            noteRepository.replaceAllFromCloudBackup(snapshot.exercises, snapshot.supplies)
            if (snapshot.settings.isNotEmpty()) {
              prefsRepository.applyRestoredSettingsMap(snapshot.settings)
            }
            if (snapshot.savedPhoneNumber.isNotBlank()) {
              prefsRepository.setBackupPhoneNumber(snapshot.savedPhoneNumber)
            }
            _backupState.value =
              BackupUiState.Restored("${snapshot.exercises.size} workouts, ${snapshot.supplies.size} supplies")
          }
        },
        onFailure = { err ->
          _backupState.value = BackupUiState.Error(err.localizedMessage ?: "Failed to restore Gmail backup")
        },
      )
    }
  }

  fun restoreWithSecretCode(
    usePhoneChannel: Boolean,
    identifier: String,
    secretCode: String,
  ) {
    if (identifier.isBlank() || secretCode.trim().length < 4) {
      _backupState.value = BackupUiState.Error("Enter phone or Gmail and a secret code (4+ characters).")
      return
    }
    viewModelScope.launch {
      _backupState.value = BackupUiState.Syncing
      val res = backupRepository.restoreFromRecoveryVault(usePhoneChannel, identifier, secretCode)
      res.fold(
        onSuccess = { snapshot ->
          if (snapshot == null) {
            _backupState.value = BackupUiState.Error("No backup matched that phone/Gmail & secret code.")
          } else {
            skipNextAutoSync = true
            noteRepository.replaceAllFromCloudBackup(snapshot.exercises, snapshot.supplies)
            if (snapshot.settings.isNotEmpty()) {
              prefsRepository.applyRestoredSettingsMap(snapshot.settings)
            }
            _backupState.value =
              BackupUiState.Restored("${snapshot.exercises.size} workouts, ${snapshot.supplies.size} supplies")
          }
        },
        onFailure = { err ->
          _backupState.value = BackupUiState.Error(err.localizedMessage ?: "Recovery vault lookup failed")
        },
      )
    }
  }

  fun clearBackupMessage() {
    _backupState.value = BackupUiState.Idle
  }
}
