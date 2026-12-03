package com.urbank.app.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.urbank.app.data.local.AppDatabase
import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.local.entity.BankCardEntity
import com.urbank.app.data.local.entity.CounterWithdrawalEntity
import com.urbank.app.data.local.entity.LimitChangeRequestEntity
import com.urbank.app.data.local.entity.LoginAuditLogEntity
import com.urbank.app.data.local.entity.NotificationEntity
import com.urbank.app.data.local.entity.OfficerSupportRequestEntity
import com.urbank.app.data.local.entity.SecurityProfileEntity
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.local.entity.TrustedDeviceEntity
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.Transaction
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CloudSyncStatus(
    val isFirebaseConfigured: Boolean = false,
    val isAuthenticated: Boolean = false,
    val lastSyncedAt: String? = null,
    val lastError: String? = null,
)

class FirebaseCloudSyncService(
    private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _status = MutableStateFlow(
        CloudSyncStatus(isFirebaseConfigured = isFirebaseInitialized()),
    )
    val status: StateFlow<CloudSyncStatus> = _status.asStateFlow()

    fun isFirebaseInitialized(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    }.getOrDefault(false)

    private fun auth(): FirebaseAuth? = if (isFirebaseInitialized()) {
        runCatching { FirebaseAuth.getInstance() }.getOrNull()
    } else {
        null
    }

    private fun firestore(): FirebaseFirestore? = if (isFirebaseInitialized()) {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    } else {
        null
    }

    private fun storage(): FirebaseStorage? = if (isFirebaseInitialized()) {
        runCatching { FirebaseStorage.getInstance() }.getOrNull()
    } else {
        null
    }

    suspend fun ensureSignedIn(email: String, password: String): Boolean {
        val firebaseAuth = auth() ?: return false
        return runCatching {
            val cleanEmail = email.ifBlank { "user@urbanking.vn" }
            if (firebaseAuth.currentUser?.email == cleanEmail) {
                _status.value = _status.value.copy(
                    isFirebaseConfigured = true,
                    isAuthenticated = true,
                    lastError = null,
                )
                return true
            }
            try {
                firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).await()
            } catch (_: Exception) {
                firebaseAuth.createUserWithEmailAndPassword(cleanEmail, password).await()
            }
            _status.value = _status.value.copy(
                isFirebaseConfigured = true,
                isAuthenticated = firebaseAuth.currentUser != null,
                lastError = null,
            )
            true
        }.getOrElse { err ->
            _status.value = _status.value.copy(
                isFirebaseConfigured = true,
                lastError = err.message,
            )
            false
        }
    }

    fun signOut() {
        runCatching { auth()?.signOut() }
        _status.value = _status.value.copy(isAuthenticated = false)
    }

    fun pushUserAsync(
        user: User,
        passwordHash: String? = null,
        isLoginLocked: Boolean? = null,
    ) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mutableMapOf<String, Any?>(
                    "id" to user.id,
                    "username" to user.username,
                    "fullName" to user.fullName,
                    "email" to user.email,
                    "phone" to user.phone,
                    "cccd" to user.cccd,
                    "dateOfBirth" to user.dateOfBirth,
                    "role" to user.role.name,
                    "kycVerified" to user.kycVerified,
                    "updatedAt" to System.currentTimeMillis(),
                )
                if (!passwordHash.isNullOrBlank()) {
                    payload["passwordHash"] = passwordHash
                }
                if (isLoginLocked != null) {
                    payload["isLoginLocked"] = isLoginLocked
                }
                db.collection("users").document(user.id.toString())
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushAccountAsync(
        account: Account,
        officerAdjustedAt: Long? = null,
    ) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mutableMapOf<String, Any?>(
                    "id" to account.id,
                    "userId" to account.userId,
                    "accountNumber" to account.accountNumber,
                    "accountType" to account.accountType.name,
                    "balance" to account.balance,
                    "status" to account.status,
                    "interestRate" to account.interestRate,
                    "loanAmount" to account.loanAmount,
                    "monthlyPayment" to account.monthlyPayment,
                    "payCycle" to account.payCycle,
                    "updatedAt" to System.currentTimeMillis(),
                )
                if (officerAdjustedAt != null) {
                    payload["officerAdjustedAt"] = officerAdjustedAt
                }
                db.collection("accounts").document(account.id.toString())
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushGlobalSavingRateAsync(ratePercent: Double) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                db.collection("config").document("bankRates")
                    .set(
                        mapOf(
                            "savingInterestRate" to ratePercent,
                            "updatedAt" to System.currentTimeMillis(),
                        ),
                        SetOptions.merge(),
                    )
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushTransactionAsync(transaction: Transaction, affectedAccounts: List<Account> = emptyList()) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to transaction.id,
                    "fromAccountId" to transaction.fromAccountId,
                    "toAccountId" to transaction.toAccountId,
                    "toAccountNo" to transaction.toAccountNo,
                    "externalBankId" to transaction.externalBankId,
                    "type" to transaction.type.name,
                    "amount" to transaction.amount,
                    "status" to transaction.status.name,
                    "note" to transaction.note,
                    "timestamp" to transaction.timestamp,
                )
                db.collection("transactions").document(transaction.id.toString())
                    .set(payload, SetOptions.merge())
                    .await()
                affectedAccounts.forEach { acc ->
                    db.collection("accounts").document(acc.id.toString())
                        .set(
                            mapOf(
                                "id" to acc.id,
                                "userId" to acc.userId,
                                "accountNumber" to acc.accountNumber,
                                "accountType" to acc.accountType.name,
                                "balance" to acc.balance,
                                "status" to acc.status,
                                "interestRate" to acc.interestRate,
                                "loanAmount" to acc.loanAmount,
                                "monthlyPayment" to acc.monthlyPayment,
                                "payCycle" to acc.payCycle,
                                "updatedAt" to System.currentTimeMillis(),
                            ),
                            SetOptions.merge(),
                        )
                        .await()
                }
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun uploadEkycSnapshotAsync(userId: Long, jpegBytes: ByteArray) {
        val storageRef = storage()?.reference
        val db = firestore()
        if (storageRef == null && db == null) return
        scope.launch {
            runCatching {
                var downloadUrl: String? = null
                if (storageRef != null) {
                    val fileRef = storageRef.child("ekyc/$userId/face_latest.jpg")
                    fileRef.putBytes(jpegBytes).await()
                    downloadUrl = runCatching { fileRef.downloadUrl.await().toString() }.getOrNull()
                }
                if (db != null) {
                    val meta = mutableMapOf<String, Any>(
                        "kycVerified" to true,
                        "ekycVerifiedAt" to System.currentTimeMillis(),
                    )
                    if (downloadUrl != null) {
                        meta["ekycPhotoUrl"] = downloadUrl
                        meta["faceUrl"] = downloadUrl
                    }
                    db.collection("users").document(userId.toString())
                        .set(meta, SetOptions.merge())
                        .await()
                }
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun uploadAvatarAsync(userId: Long, jpegBytes: ByteArray) {
        val storageRef = storage()?.reference
        val db = firestore()
        if (storageRef == null && db == null) return
        scope.launch {
            runCatching {
                var downloadUrl: String? = null
                if (storageRef != null) {
                    val fileRef = storageRef.child("avatars/$userId/avatar_latest.jpg")
                    fileRef.putBytes(jpegBytes).await()
                    downloadUrl = runCatching { fileRef.downloadUrl.await().toString() }.getOrNull()
                }
                if (db != null && downloadUrl != null) {
                    db.collection("users").document(userId.toString())
                        .set(
                            mapOf(
                                "avatarUrl" to downloadUrl,
                                "updatedAt" to System.currentTimeMillis(),
                            ),
                            SetOptions.merge(),
                        )
                        .await()
                }
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    suspend fun syncFromCloudToRoom(database: AppDatabase, userId: Long) {
        val db = firestore() ?: return
        runCatching {
            val rateDoc = runCatching {
                db.collection("config").document("bankRates").get().await()
            }.getOrNull()
            val globalRate = rateDoc?.getDouble("savingInterestRate")
            if (globalRate != null && globalRate in 0.0..20.0) {
                context.getSharedPreferences("urbank_bank_config", Context.MODE_PRIVATE)
                    .edit()
                    .putString("global_saving_rate", globalRate.toString())
                    .apply()
            }

            val remoteUserDoc = runCatching {
                db.collection("users").document(userId.toString()).get().await()
            }.getOrNull()
            val remoteKyc = remoteUserDoc?.getBoolean("kycVerified")
            if (remoteKyc != null) {
                val userDao = database.userDao()
                val localUser = userDao.getById(userId)
                if (localUser != null && localUser.kycVerified != remoteKyc) {
                    userDao.update(localUser.copy(kycVerified = remoteKyc))
                }
            }

            val prefs = context.getSharedPreferences("urbank_bank_config", Context.MODE_PRIVATE)
            val remoteAccounts = db.collection("accounts")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            val accountDao = database.accountDao()
            for (doc in remoteAccounts.documents) {
                val accId = doc.getLong("id") ?: continue
                val remoteRate = doc.getDouble("interestRate")
                val remoteStatus = doc.getString("status")
                val remoteBalance = doc.getLong("balance")
                val remoteLoanAmount = doc.getLong("loanAmount")
                val remoteMonthlyPayment = doc.getLong("monthlyPayment")
                val remoteUpdatedAt = doc.getLong("updatedAt") ?: 0L
                val remoteOfficerAdjustedAt = doc.getLong("officerAdjustedAt") ?: 0L
                val lastAppliedAdjKey = "applied_adj_$accId"
                val lastSyncedAccKey = "synced_acc_ts_$accId"
                val lastAppliedAdj = prefs.getLong(lastAppliedAdjKey, 0L)
                val lastSyncedAccTs = prefs.getLong(lastSyncedAccKey, 0L)

                val localAcc = accountDao.getById(accId) ?: continue
                var updated = localAcc
                if (remoteRate != null && remoteRate != updated.interestRate) {
                    updated = updated.copy(interestRate = remoteRate)
                }
                if (remoteStatus != null && remoteStatus in setOf("ACTIVE", "LOCKED") && remoteStatus != updated.status) {
                    updated = updated.copy(status = remoteStatus)
                }
                if (remoteMonthlyPayment != null && remoteMonthlyPayment != updated.monthlyPayment) {
                    updated = updated.copy(monthlyPayment = remoteMonthlyPayment)
                }
                if ((remoteOfficerAdjustedAt > lastAppliedAdj || remoteUpdatedAt > lastSyncedAccTs) &&
                    remoteBalance != null &&
                    remoteBalance >= 0L
                ) {
                    updated = updated.copy(
                        balance = remoteBalance,
                        loanAmount = remoteLoanAmount ?: updated.loanAmount,
                    )
                    prefs.edit().apply {
                        if (remoteOfficerAdjustedAt > lastAppliedAdj) putLong(lastAppliedAdjKey, remoteOfficerAdjustedAt)
                        if (remoteUpdatedAt > lastSyncedAccTs) putLong(lastSyncedAccKey, remoteUpdatedAt)
                    }.apply()
                }
                if (updated != localAcc) {
                    accountDao.update(updated)
                }
            }
            pullExtendedCloudData(db, database, userId)
            markSynced()
        }.onFailure { recordError(it) }
    }

    private fun normalizeUrBankEmail(
        remoteEmail: String?,
        username: String,
        fallbackEmail: String,
    ): String {
        val raw = remoteEmail?.trim().orEmpty()
        if (raw.isBlank()) return fallbackEmail
        val lower = raw.lowercase(Locale.ROOT)
        if (lower.endsWith("@mebanking.vn") || lower.endsWith("@mebank.vn") || lower.endsWith("@mebank.com")) {
            return when {
                username.equals("customer1", ignoreCase = true) -> "quan.pham@urbanking.vn"
                username.equals("officer1", ignoreCase = true) -> "canbo.tran@urbanking.vn"
                else -> {
                    val localPart = raw.substringBefore("@").ifBlank { username.ifBlank { "user" } }
                    "$localPart@urbanking.vn"
                }
            }
        }
        return raw
    }

    suspend fun pullUserByUsernameFromCloud(database: AppDatabase, username: String): User? {
        val db = firestore() ?: return null
        return runCatching {
            val snap = db.collection("users")
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()
            val doc = snap.documents.firstOrNull() ?: return@runCatching null
            val uid = doc.getLong("id") ?: return@runCatching null
            val roleStr = doc.getString("role") ?: "CUSTOMER"
            val existingLocal = database.userDao().getById(uid)
            val resolvedUsername = doc.getString("username") ?: username
            val remoteEmail = doc.getString("email")
            val resolvedEmail = normalizeUrBankEmail(
                remoteEmail = remoteEmail,
                username = resolvedUsername,
                fallbackEmail = existingLocal?.email ?: "$resolvedUsername@urbanking.vn",
            )
            val entity = UserEntity(
                id = uid,
                username = resolvedUsername,
                passwordHash = doc.getString("passwordHash") ?: "",
                fullName = doc.getString("fullName") ?: username,
                email = resolvedEmail,
                phone = doc.getString("phone") ?: "0900000000",
                cccd = doc.getString("cccd")?.takeIf { it.isNotBlank() } ?: existingLocal?.cccd.orEmpty(),
                dateOfBirth = doc.getString("dateOfBirth")?.takeIf { it.isNotBlank() } ?: existingLocal?.dateOfBirth.orEmpty(),
                isLoginLocked = doc.getBoolean("isLoginLocked") ?: existingLocal?.isLoginLocked ?: false,
                role = Role.entries.firstOrNull { it.name == roleStr } ?: Role.CUSTOMER,
                kycVerified = doc.getBoolean("kycVerified") ?: false,
                faceImagePath = doc.getString("faceUrl") ?: doc.getString("faceImagePath"),
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
            )
            if (entity.passwordHash.isNotBlank()) {
                database.userDao().upsert(entity)
            }
            if (remoteEmail != resolvedEmail) {
                runCatching {
                    db.collection("users").document(uid.toString())
                        .set(
                            mapOf(
                                "email" to resolvedEmail,
                                "updatedAt" to System.currentTimeMillis(),
                            ),
                            SetOptions.merge(),
                        )
                        .await()
                }
            }
            entity.toDomainModel()
        }.getOrNull()
    }

    private suspend fun pullExtendedCloudData(
        db: FirebaseFirestore,
        database: AppDatabase,
        userId: Long,
    ) {
        val accountDao = database.accountDao()
        val userDao = database.userDao()
        val securityDao = database.securityDao()
        val txDao = database.transactionDao()
        val cardDao = database.bankCardDao()
        val notifDao = database.notificationDao()

        runCatching {
            val uDoc = db.collection("users").document(userId.toString()).get().await()
            if (uDoc.exists()) {
                val local = userDao.getById(userId)
                if (local != null) {
                    val remoteEmail = uDoc.getString("email")
                    val resolvedEmail = normalizeUrBankEmail(
                        remoteEmail = remoteEmail,
                        username = local.username,
                        fallbackEmail = local.email,
                    )
                    val synced = local.copy(
                        fullName = uDoc.getString("fullName")?.takeIf { it.isNotBlank() } ?: local.fullName,
                        email = resolvedEmail,
                        phone = uDoc.getString("phone")?.takeIf { it.isNotBlank() } ?: local.phone,
                        cccd = uDoc.getString("cccd")?.takeIf { it.isNotBlank() } ?: local.cccd,
                        dateOfBirth = uDoc.getString("dateOfBirth")?.takeIf { it.isNotBlank() } ?: local.dateOfBirth,
                        kycVerified = uDoc.getBoolean("kycVerified") ?: local.kycVerified,
                        faceImagePath = uDoc.getString("faceUrl") ?: local.faceImagePath,
                    )
                    if (synced != local) userDao.update(synced)
                    if (remoteEmail != resolvedEmail) {
                        runCatching {
                            db.collection("users").document(userId.toString())
                                .set(
                                    mapOf(
                                        "email" to resolvedEmail,
                                        "updatedAt" to System.currentTimeMillis(),
                                    ),
                                    SetOptions.merge(),
                                )
                                .await()
                        }
                    }
                }
            }
        }

        val userAccountIds = mutableSetOf<Long>()
        runCatching {
            val accSnap = db.collection("accounts").whereEqualTo("userId", userId).get().await()
            for (doc in accSnap.documents) {
                val accId = doc.getLong("id") ?: continue
                userAccountIds.add(accId)
                if (accountDao.getById(accId) == null) {
                    val accType = AccountType.entries.firstOrNull {
                        it.name == (doc.getString("accountType") ?: "CHECKING")
                    } ?: AccountType.CHECKING
                    val entity = AccountEntity(
                        id = accId,
                        userId = userId,
                        accountNumber = doc.getString("accountNumber") ?: continue,
                        accountType = accType,
                        balance = (doc.getLong("balance") ?: 0L).coerceAtLeast(0L),
                        currency = doc.getString("currency") ?: "VND",
                        interestRate = doc.getDouble("interestRate") ?: 0.0,
                        status = doc.getString("status") ?: "ACTIVE",
                        loanAmount = doc.getLong("loanAmount"),
                        monthlyPayment = doc.getLong("monthlyPayment"),
                        payCycle = doc.getString("payCycle"),
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                    )
                    accountDao.upsert(entity)
                }
            }
        }
        accountDao.getAccountsByUserIdSync(userId).forEach { userAccountIds.add(it.id) }

        if (userAccountIds.isNotEmpty()) {
            runCatching {
                val txSnap = db.collection("transactions").get().await()
                val imported = txSnap.documents.mapNotNull { doc ->
                    val txId = doc.getLong("id") ?: return@mapNotNull null
                    val fromId = doc.getLong("fromAccountId")
                    val toId = doc.getLong("toAccountId")
                    if (fromId !in userAccountIds && toId !in userAccountIds) return@mapNotNull null
                    val amount = doc.getLong("amount") ?: return@mapNotNull null
                    if (amount <= 0L) return@mapNotNull null
                    val type = TransactionType.entries.firstOrNull {
                        it.name == (doc.getString("type") ?: "")
                    } ?: TransactionType.INTERNAL_TRANSFER
                    val status = TransactionStatus.entries.firstOrNull {
                        it.name == (doc.getString("status") ?: "")
                    } ?: TransactionStatus.SUCCESS
                    TransactionEntity(
                        id = txId,
                        fromAccountId = fromId,
                        toAccountId = toId,
                        externalBankId = doc.getLong("externalBankId"),
                        toAccountNo = doc.getString("toAccountNo"),
                        amount = amount,
                        type = type,
                        status = status,
                        note = doc.getString("note"),
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                        idempotencyKey = doc.getString("idempotencyKey"),
                    )
                }
                if (imported.isNotEmpty()) {
                    txDao.insertAll(imported)
                }
            }
        }

        runCatching {
            val prefs = context.getSharedPreferences("urbank_bank_config", Context.MODE_PRIVATE)
            val secDoc = db.collection("security_profiles").document(userId.toString()).get().await()
            if (secDoc.exists()) {
                val remoteUpdatedAt = secDoc.getLong("updatedAt") ?: 0L
                val lastSecSyncKey = "synced_sec_ts_$userId"
                val lastSecSync = prefs.getLong(lastSecSyncKey, 0L)
                val existing = securityDao.getProfile(userId)
                if (existing == null || remoteUpdatedAt >= lastSecSync) {
                    val restored = SecurityProfileEntity(
                        userId = userId,
                        perTransactionLimit = secDoc.getLong("perTransactionLimit")
                            ?: existing?.perTransactionLimit ?: 100_000_000L,
                        dailyTransferLimit = secDoc.getLong("dailyTransferLimit")
                            ?: existing?.dailyTransferLimit ?: 300_000_000L,
                        dailyBillLimit = secDoc.getLong("dailyBillLimit")
                            ?: existing?.dailyBillLimit ?: 50_000_000L,
                        dailySpentToday = secDoc.getLong("dailySpentToday")
                            ?: existing?.dailySpentToday ?: 0L,
                        prevPerTransactionLimit = secDoc.getLong("prevPerTransactionLimit")
                            ?: existing?.prevPerTransactionLimit,
                        prevDailyTransferLimit = secDoc.getLong("prevDailyTransferLimit")
                            ?: existing?.prevDailyTransferLimit,
                        prevDailyBillLimit = secDoc.getLong("prevDailyBillLimit")
                            ?: existing?.prevDailyBillLimit,
                        biometricLoginEnabled = secDoc.getBoolean("biometricLoginEnabled")
                            ?: existing?.biometricLoginEnabled ?: false,
                        biometricTransactionEnabled = secDoc.getBoolean("biometricTransactionEnabled")
                            ?: existing?.biometricTransactionEnabled ?: false,
                        smartOtpEnabled = secDoc.getBoolean("smartOtpEnabled")
                            ?: existing?.smartOtpEnabled ?: true,
                        smartOtpPinLength = (secDoc.getLong("smartOtpPinLength")?.toInt())
                            ?: existing?.smartOtpPinLength ?: 6,
                        smartOtpPinHash = secDoc.getString("smartOtpPinHash")
                            ?: existing?.smartOtpPinHash,
                        accountAlias = secDoc.getString("accountAlias")
                            ?: existing?.accountAlias,
                        isEmergencyLocked = secDoc.getBoolean("isEmergencyLocked")
                            ?: existing?.isEmergencyLocked ?: false,
                        privacyShieldEnabled = secDoc.getBoolean("privacyShieldEnabled")
                            ?: existing?.privacyShieldEnabled ?: false,
                        monthlyBudgetVnd = secDoc.getLong("monthlyBudgetVnd")
                            ?: existing?.monthlyBudgetVnd ?: 20_000_000L,
                        lastLockActionAtMillis = secDoc.getLong("lastLockActionAtMillis")
                            ?: existing?.lastLockActionAtMillis ?: 0L,
                    )
                    securityDao.upsertProfile(restored)
                    if (remoteUpdatedAt > 0L) {
                        prefs.edit().putLong(lastSecSyncKey, remoteUpdatedAt).apply()
                    }
                }
            }
        }

        runCatching {
            val cardsSnap = db.collection("bank_cards").whereEqualTo("userId", userId).get().await()
            for (doc in cardsSnap.documents) {
                val cardId = doc.getLong("id") ?: continue
                cardDao.insert(
                    BankCardEntity(
                        id = cardId,
                        userId = userId,
                        accountId = doc.getLong("accountId") ?: 1L,
                        cardNumber = doc.getString("cardNumber") ?: continue,
                        cardHolderName = doc.getString("cardHolderName") ?: "URBANK CUSTOMER",
                        expiryDate = doc.getString("expiryDate") ?: "12/29",
                        cvv = doc.getString("cvv") ?: "888",
                        cardType = doc.getString("cardType") ?: "NAPAS_DEBIT",
                        isLocked = doc.getBoolean("isLocked") ?: false,
                        isOnlinePaymentEnabled = doc.getBoolean("isOnlinePaymentEnabled") ?: true,
                        isInternationalPaymentEnabled = doc.getBoolean("isInternationalPaymentEnabled") ?: true,
                        dailyLimit = doc.getLong("dailyLimit") ?: 50_000_000L,
                        startGradientHex = doc.getLong("startGradientHex") ?: 0xFF0F172AL,
                        endGradientHex = doc.getLong("endGradientHex") ?: 0xFF1E3A8AL,
                    ),
                )
            }
        }

        runCatching {
            val devSnap = db.collection("trusted_devices").whereEqualTo("userId", userId).get().await()
            if (!devSnap.isEmpty) {
                for (doc in devSnap.documents) {
                    val id = doc.getString("id") ?: doc.id
                    val location = doc.getString("location")?.takeIf { it.isNotBlank() } ?: "Thiết bị hiện tại"
                    securityDao.upsertTrustedDevice(
                        TrustedDeviceEntity(
                            id = id,
                            userId = userId,
                            deviceName = location,
                            osVersion = "",
                            ipAddress = "",
                            location = location,
                            lastActive = doc.getLong("lastActive") ?: System.currentTimeMillis(),
                            isCurrentDevice = doc.getBoolean("isCurrentDevice") ?: false,
                        ),
                    )
                }
            }
        }

        runCatching {
            val logSnap = db.collection("login_audit_logs").whereEqualTo("userId", userId).get().await()
            if (!logSnap.isEmpty) {
                for (doc in logSnap.documents) {
                    val id = doc.getString("id") ?: doc.id
                    val location = doc.getString("location")?.takeIf { it.isNotBlank() } ?: "Thiết bị hiện tại"
                    securityDao.insertLoginAuditLog(
                        LoginAuditLogEntity(
                            id = id,
                            userId = userId,
                            deviceName = location,
                            timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                            location = location,
                            ipAddress = "",
                            isSuccess = doc.getBoolean("isSuccess") ?: true,
                            failureReason = doc.getString("failureReason"),
                        ),
                    )
                }
            }
        }

        runCatching {
            val localUser = userDao.getById(userId)
            val isOfficer = localUser?.role == Role.OFFICER
            val reqQuery = if (isOfficer) {
                db.collection("limit_change_requests")
            } else {
                db.collection("limit_change_requests").whereEqualTo("userId", userId)
            }
            val reqSnap = reqQuery.get().await()
            for (doc in reqSnap.documents) {
                val id = doc.getString("id") ?: doc.id
                securityDao.upsertLimitRequest(
                    LimitChangeRequestEntity(
                        id = id,
                        userId = doc.getLong("userId") ?: continue,
                        username = doc.getString("username") ?: "",
                        fullName = doc.getString("fullName") ?: "",
                        requestedPerTxLimit = doc.getLong("requestedPerTxLimit") ?: 100_000_000L,
                        requestedDailyTransferLimit = doc.getLong("requestedDailyTransferLimit") ?: 300_000_000L,
                        requestedDailyBillLimit = doc.getLong("requestedDailyBillLimit") ?: 50_000_000L,
                        status = doc.getString("status") ?: "PENDING",
                        reviewerNote = doc.getString("reviewerNote"),
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                        reviewedAt = doc.getLong("reviewedAt"),
                    ),
                )
            }

            val cwQuery = if (isOfficer) {
                db.collection("counter_withdrawals")
            } else {
                db.collection("counter_withdrawals").whereEqualTo("userId", userId)
            }
            val cwSnap = cwQuery.get().await()
            for (doc in cwSnap.documents) {
                val ticketCode = doc.getString("ticketCode") ?: doc.id
                securityDao.upsertCounterWithdrawal(
                    CounterWithdrawalEntity(
                        ticketCode = ticketCode,
                        userId = doc.getLong("userId") ?: continue,
                        accountId = doc.getLong("accountId") ?: 1L,
                        accountNumber = doc.getString("accountNumber") ?: "",
                        customerName = doc.getString("customerName") ?: "",
                        branchName = doc.getString("branchName") ?: "UrBank Center",
                        amount = doc.getLong("amount") ?: 0L,
                        status = doc.getString("status") ?: "PENDING",
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                        dispensedAt = doc.getLong("dispensedAt"),
                    ),
                )
            }

            val supQuery = if (isOfficer) {
                db.collection("officer_support_requests")
            } else {
                db.collection("officer_support_requests").whereEqualTo("userId", userId)
            }
            val supSnap = supQuery.get().await()
            for (doc in supSnap.documents) {
                val supId = doc.getString("id") ?: doc.id
                securityDao.upsertSupportRequest(
                    OfficerSupportRequestEntity(
                        id = supId,
                        userId = doc.getLong("userId") ?: 0L,
                        username = doc.getString("username") ?: "",
                        fullName = doc.getString("fullName") ?: "",
                        requestType = doc.getString("requestType") ?: "GENERAL_SUPPORT",
                        message = doc.getString("message") ?: "",
                        status = doc.getString("status") ?: "PENDING",
                        officerReply = doc.getString("officerReply"),
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                        reviewedAt = doc.getLong("reviewedAt"),
                    ),
                )
            }
        }

        runCatching {
            val nSnap = db.collection("notifications").whereEqualTo("userId", userId).get().await()
            val list = nSnap.documents.mapNotNull { doc ->
                val nid = doc.getLong("id") ?: return@mapNotNull null
                NotificationEntity(
                    id = nid,
                    userId = userId,
                    title = doc.getString("title") ?: return@mapNotNull null,
                    message = doc.getString("message") ?: "",
                    type = doc.getString("type") ?: "SYSTEM",
                    amountChange = doc.getLong("amountChange"),
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                    isRead = doc.getBoolean("isRead") ?: false,
                )
            }
            if (list.isNotEmpty()) {
                notifDao.insertAllIfAbsent(list)
            }
        }
    }

    fun pushSecurityProfileAsync(profile: SecurityProfileEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "userId" to profile.userId,
                    "perTransactionLimit" to profile.perTransactionLimit,
                    "dailyTransferLimit" to profile.dailyTransferLimit,
                    "dailyBillLimit" to profile.dailyBillLimit,
                    "dailySpentToday" to profile.dailySpentToday,
                    "prevPerTransactionLimit" to profile.prevPerTransactionLimit,
                    "prevDailyTransferLimit" to profile.prevDailyTransferLimit,
                    "prevDailyBillLimit" to profile.prevDailyBillLimit,
                    "biometricLoginEnabled" to profile.biometricLoginEnabled,
                    "biometricTransactionEnabled" to profile.biometricTransactionEnabled,
                    "smartOtpEnabled" to profile.smartOtpEnabled,
                    "smartOtpPinLength" to profile.smartOtpPinLength,
                    "smartOtpPinHash" to profile.smartOtpPinHash,
                    "accountAlias" to profile.accountAlias,
                    "isEmergencyLocked" to profile.isEmergencyLocked,
                    "privacyShieldEnabled" to profile.privacyShieldEnabled,
                    "monthlyBudgetVnd" to profile.monthlyBudgetVnd,
                    "lastLockActionAtMillis" to profile.lastLockActionAtMillis,
                    "updatedAt" to System.currentTimeMillis(),
                )
                db.collection("security_profiles").document(profile.userId.toString())
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushTrustedDeviceAsync(device: TrustedDeviceEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to device.id,
                    "userId" to device.userId,
                    "location" to device.location,
                    "lastActive" to device.lastActive,
                    "isCurrentDevice" to device.isCurrentDevice,
                )
                db.collection("trusted_devices").document("${device.userId}_${device.id}")
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun deleteTrustedDeviceAsync(userId: Long, deviceId: String) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                db.collection("trusted_devices").document("${userId}_$deviceId").delete().await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushLoginAuditLogAsync(log: LoginAuditLogEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to log.id,
                    "userId" to log.userId,
                    "location" to log.location,
                    "timestamp" to log.timestamp,
                    "isSuccess" to log.isSuccess,
                    "failureReason" to log.failureReason,
                )
                db.collection("login_audit_logs").document("${log.userId}_${log.id}")
                    .set(payload, SetOptions.merge())
                    .await()
            }.onFailure { recordError(it) }
        }
    }

    fun pushLimitChangeRequestAsync(request: LimitChangeRequestEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to request.id,
                    "userId" to request.userId,
                    "username" to request.username,
                    "fullName" to request.fullName,
                    "requestedPerTxLimit" to request.requestedPerTxLimit,
                    "requestedDailyTransferLimit" to request.requestedDailyTransferLimit,
                    "requestedDailyBillLimit" to request.requestedDailyBillLimit,
                    "status" to request.status,
                    "reviewerNote" to request.reviewerNote,
                    "createdAt" to request.createdAt,
                    "reviewedAt" to request.reviewedAt,
                )
                db.collection("limit_change_requests").document(request.id)
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushCounterWithdrawalAsync(ticket: CounterWithdrawalEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "ticketCode" to ticket.ticketCode,
                    "userId" to ticket.userId,
                    "accountId" to ticket.accountId,
                    "accountNumber" to ticket.accountNumber,
                    "customerName" to ticket.customerName,
                    "branchName" to ticket.branchName,
                    "amount" to ticket.amount,
                    "status" to ticket.status,
                    "createdAt" to ticket.createdAt,
                    "dispensedAt" to ticket.dispensedAt,
                )
                db.collection("counter_withdrawals").document(ticket.ticketCode)
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushSupportRequestAsync(request: OfficerSupportRequestEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to request.id,
                    "userId" to request.userId,
                    "username" to request.username,
                    "fullName" to request.fullName,
                    "requestType" to request.requestType,
                    "message" to request.message,
                    "status" to request.status,
                    "officerReply" to request.officerReply,
                    "createdAt" to request.createdAt,
                    "reviewedAt" to request.reviewedAt,
                )
                db.collection("officer_support_requests").document(request.id)
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushCardAsync(card: BankCardEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to card.id,
                    "userId" to card.userId,
                    "accountId" to card.accountId,
                    "cardNumber" to card.cardNumber,
                    "cardHolderName" to card.cardHolderName,
                    "expiryDate" to card.expiryDate,
                    "cvv" to card.cvv,
                    "cardType" to card.cardType,
                    "isLocked" to card.isLocked,
                    "isOnlinePaymentEnabled" to card.isOnlinePaymentEnabled,
                    "isInternationalPaymentEnabled" to card.isInternationalPaymentEnabled,
                    "dailyLimit" to card.dailyLimit,
                    "startGradientHex" to card.startGradientHex,
                    "endGradientHex" to card.endGradientHex,
                )
                db.collection("bank_cards").document(card.id.toString())
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushNotificationAsync(notification: NotificationEntity) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to notification.id,
                    "userId" to notification.userId,
                    "title" to notification.title,
                    "message" to notification.message,
                    "type" to notification.type,
                    "amountChange" to notification.amountChange,
                    "timestamp" to notification.timestamp,
                    "isRead" to notification.isRead,
                )
                db.collection("notifications").document("${notification.userId}_${notification.id}")
                    .set(payload, SetOptions.merge())
                    .await()
            }.onFailure { recordError(it) }
        }
    }

    private fun markSynced() {
        val stamp = SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault()).format(Date())
        _status.value = _status.value.copy(
            isFirebaseConfigured = true,
            lastSyncedAt = stamp,
            lastError = null,
        )
    }

    private fun recordError(t: Throwable) {
        _status.value = _status.value.copy(
            lastError = t.message,
        )
    }
}
