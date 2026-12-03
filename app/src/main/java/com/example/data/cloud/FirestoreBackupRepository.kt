package com.example.data.cloud

import android.content.Context
import android.os.Build
import android.util.Log
import com.example.R
import com.example.data.local.ExerciseEntity
import com.example.data.local.SupplyEntity
import com.example.data.preferences.UserCustomization
import com.example.data.preferences.toBackupSettingsMap
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

fun handleFirestoreError(
  exception: Throwable,
  operationType: OperationType,
  path: String?,
): String {
  val causes = generateSequence(exception) { it.cause }
  val rootError =
    causes.firstOrNull { it is FirebaseFirestoreException }
      ?: causes.firstOrNull { it !is CancellationException }
      ?: exception

  val currentUser = Firebase.auth.currentUser

  val providerInfoList =
    currentUser?.providerData?.map { provider ->
      JSONObject().apply {
        put("providerId", provider.providerId)
        put("email", provider.email)
      }
    } ?: emptyList()

  val authInfoJson =
    JSONObject().apply {
      put("userId", currentUser?.uid)
      put("email", currentUser?.email)
      put("emailVerified", currentUser?.isEmailVerified)
      put("tenantId", currentUser?.tenantId)
      put("providerInfo", JSONArray(providerInfoList))
    }

  val errorInfoJson =
    JSONObject().apply {
      put("error", rootError.message ?: rootError.toString())
      put("operationType", operationType.value)
      put("path", path)
      put("authInfo", authInfoJson)
    }

  val jsonString = errorInfoJson.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString")
  return jsonString
}

data class RestoredBackupSnapshot(
  val exercises: List<ExerciseEntity>,
  val supplies: List<SupplyEntity>,
  val settings: Map<String, Any?>,
  val savedPhoneNumber: String = "",
)

class FirestoreBackupRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun normalizePhone(raw: String): String = Companion.normalizePhone(raw)

  fun deriveVaultId(
    usePhoneChannel: Boolean,
    identifier: String,
    secretCode: String,
  ): String = Companion.deriveVaultId(usePhoneChannel, identifier, secretCode)

  private fun maskIdentifier(usePhoneChannel: Boolean, identifier: String): String =
    Companion.maskIdentifier(usePhoneChannel, identifier)

  companion object {
    fun normalizePhone(raw: String): String {
      val trimmed = raw.trim()
      if (trimmed.isEmpty()) return ""
      val hasPlus = trimmed.startsWith("+")
      val digits = trimmed.filter { it.isDigit() }
      return if (hasPlus && digits.isNotEmpty()) "+$digits" else digits
    }

    fun deriveVaultId(
      usePhoneChannel: Boolean,
      identifier: String,
      secretCode: String,
    ): String {
      val channel = if (usePhoneChannel) "phone" else "gmail"
      val cleanId =
        if (usePhoneChannel) normalizePhone(identifier)
        else identifier.trim().lowercase()
      val payload = "mnotes:v1:$channel:$cleanId:${secretCode.trim()}"
      val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
      return digest.joinToString("") { "%02x".format(it) }
    }

    fun maskIdentifier(usePhoneChannel: Boolean, identifier: String): String {
      val clean = identifier.trim()
      return if (usePhoneChannel) {
        val digits = clean.filter { it.isDigit() }
        if (digits.length >= 4) "***${digits.takeLast(4)}" else "Phone"
      } else {
        val at = clean.indexOf('@')
        if (at > 1) "${clean.first()}***${clean.substring(at)}" else "Gmail"
      }
    }
  }

  suspend fun saveAutomaticBackup(
    exercises: List<ExerciseEntity>,
    supplies: List<SupplyEntity>,
    customization: UserCustomization,
    phoneNumber: String,
    secretCode: String,
  ): Result<Long> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/backups/latest"
    return try {
      val uid = requireUserId()
      val email = (auth.currentUser?.email ?: "").take(160)
      val cleanPhone = normalizePhone(phoneNumber).take(32)
      val deviceLabel = ("${Build.MANUFACTURER} ${Build.MODEL}").trim().ifEmpty { "M Notes Android" }.take(80)
      val boundedExercises = exercises.take(150).map { it.toBackupMap() }
      val boundedSupplies = supplies.take(150).map { it.toBackupMap() }
      val settingsMap = customization.toBackupSettingsMap()

      val backupRef = db.collection("users").document(uid).collection("backups").document("latest")
      path = backupRef.path
      val existingSnapshot = backupRef.get().await()

      if (!existingSnapshot.exists()) {
        val createPayload =
          mapOf(
            "userId" to uid,
            "email" to email,
            "phoneNumber" to cleanPhone,
            "deviceLabel" to deviceLabel,
            "exerciseCount" to boundedExercises.size,
            "supplyCount" to boundedSupplies.size,
            "exercises" to boundedExercises,
            "supplies" to boundedSupplies,
            "settings" to settingsMap,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        backupRef.set(createPayload).await()
      } else {
        val updatePayload =
          mapOf(
            "email" to email,
            "phoneNumber" to cleanPhone,
            "deviceLabel" to deviceLabel,
            "exerciseCount" to boundedExercises.size,
            "supplyCount" to boundedSupplies.size,
            "exercises" to boundedExercises,
            "supplies" to boundedSupplies,
            "settings" to settingsMap,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        backupRef.update(updatePayload).await()
      }

      // Sync SHA-256 keyed recovery vaults when user configured a secret code (>= 4 chars)
      val cleanCode = secretCode.trim()
      if (cleanCode.length >= 4) {
        if (email.isNotBlank()) {
          val gmailVaultId = deriveVaultId(usePhoneChannel = false, identifier = email, secretCode = cleanCode)
          upsertRecoveryVault(
            vaultId = gmailVaultId,
            ownerUid = uid,
            recoveryType = "GMAIL",
            maskedHint = maskIdentifier(usePhoneChannel = false, identifier = email),
            exercises = boundedExercises,
            supplies = boundedSupplies,
            settings = settingsMap,
          )
        }
        if (cleanPhone.length >= 5) {
          val phoneVaultId = deriveVaultId(usePhoneChannel = true, identifier = cleanPhone, secretCode = cleanCode)
          upsertRecoveryVault(
            vaultId = phoneVaultId,
            ownerUid = uid,
            recoveryType = "PHONE",
            maskedHint = maskIdentifier(usePhoneChannel = true, identifier = cleanPhone),
            exercises = boundedExercises,
            supplies = boundedSupplies,
            settings = settingsMap,
          )
        }
      }

      Result.success(System.currentTimeMillis())
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  private suspend fun upsertRecoveryVault(
    vaultId: String,
    ownerUid: String,
    recoveryType: String,
    maskedHint: String,
    exercises: List<Map<String, Any>>,
    supplies: List<Map<String, Any>>,
    settings: Map<String, Any>,
  ) {
    val vaultRef = db.collection("recovery_vaults").document(vaultId)
    val snap = runCatching { vaultRef.get().await() }.getOrNull()
    if (snap == null || !snap.exists()) {
      vaultRef.set(
        mapOf(
          "ownerUid" to ownerUid,
          "recoveryType" to recoveryType,
          "maskedHint" to maskedHint,
          "exercises" to exercises,
          "supplies" to supplies,
          "settings" to settings,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
    } else if (snap.getString("ownerUid") == ownerUid) {
      vaultRef.update(
        mapOf(
          "recoveryType" to recoveryType,
          "maskedHint" to maskedHint,
          "exercises" to exercises,
          "supplies" to supplies,
          "settings" to settings,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
    }
  }

  suspend fun restoreOwnLatestBackup(): Result<RestoredBackupSnapshot?> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/backups/latest"
    return try {
      val uid = requireUserId()
      val ref = db.collection("users").document(uid).collection("backups").document("latest")
      path = ref.path
      val snapshot = ref.get().await()
      if (!snapshot.exists()) {
        Result.success(null)
      } else {
        Result.success(parseSnapshot(snapshot))
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, path)
      Result.failure(e)
    }
  }

  suspend fun restoreFromRecoveryVault(
    usePhoneChannel: Boolean,
    identifier: String,
    secretCode: String,
  ): Result<RestoredBackupSnapshot?> {
    var path = "recovery_vaults"
    return try {
      requireUserId()
      val vaultId = deriveVaultId(usePhoneChannel, identifier, secretCode)
      val ref = db.collection("recovery_vaults").document(vaultId)
      path = ref.path
      val snapshot = ref.get().await()
      if (!snapshot.exists()) {
        Result.success(null)
      } else {
        Result.success(parseSnapshot(snapshot))
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, path)
      Result.failure(e)
    }
  }

  @Suppress("UNCHECKED_CAST")
  private fun parseSnapshot(doc: DocumentSnapshot): RestoredBackupSnapshot {
    val rawExercises = (doc.get("exercises") as? List<*>)?.mapNotNull { it as? Map<String, Any?> }.orEmpty()
    val rawSupplies = (doc.get("supplies") as? List<*>)?.mapNotNull { it as? Map<String, Any?> }.orEmpty()
    val rawSettings = (doc.get("settings") as? Map<String, Any?>).orEmpty()
    val savedPhone = doc.getString("phoneNumber") ?: ""

    val exercises =
      rawExercises.mapIndexed { idx, map ->
        ExerciseEntity(
          name = (map["name"] as? String) ?: "Workout",
          hour = ((map["hour"] as? Number)?.toInt() ?: 8).coerceIn(0, 23),
          minute = ((map["minute"] as? Number)?.toInt() ?: 0).coerceIn(0, 59),
          repeatDaysCsv = (map["repeatDaysCsv"] as? String) ?: "0,1,2,3,4",
          imagePath = (map["imagePath"] as? String)?.takeIf { it.isNotBlank() },
          isDone = (map["isDone"] as? Boolean) ?: false,
          sortOrder = (map["sortOrder"] as? Number)?.toInt() ?: idx,
        )
      }

    val supplies =
      rawSupplies.mapIndexed { idx, map ->
        SupplyEntity(
          name = (map["name"] as? String) ?: "Supply",
          note = (map["note"] as? String) ?: "",
          imagePath = (map["imagePath"] as? String)?.takeIf { it.isNotBlank() },
          isArrived = (map["isArrived"] as? Boolean) ?: false,
          sortOrder = (map["sortOrder"] as? Number)?.toInt() ?: idx,
        )
      }

    return RestoredBackupSnapshot(
      exercises = exercises,
      supplies = supplies,
      settings = rawSettings,
      savedPhoneNumber = savedPhone,
    )
  }

  private fun ExerciseEntity.toBackupMap(): Map<String, Any> =
    mapOf(
      "name" to name.take(120),
      "hour" to hour,
      "minute" to minute,
      "repeatDaysCsv" to repeatDaysCsv.take(24),
      "imagePath" to (imagePath ?: "").take(250),
      "isDone" to isDone,
      "sortOrder" to sortOrder,
    )

  private fun SupplyEntity.toBackupMap(): Map<String, Any> =
    mapOf(
      "name" to name.take(120),
      "note" to note.take(200),
      "imagePath" to (imagePath ?: "").take(250),
      "isArrived" to isArrived,
      "sortOrder" to sortOrder,
    )
}
