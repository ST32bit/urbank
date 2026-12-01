package com.mebanking.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.mebanking.app.data.local.AppDatabase
import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.local.entity.UserEntity
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.Transaction
import com.mebanking.app.domain.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CloudSyncStatus(
    val isFirebaseConfigured: Boolean = false,
    val isAuthenticated: Boolean = false,
    val lastSyncedAt: String? = null,
    val lastError: String? = null,
)

/**
 * Cloud Database & Backend Sync Engine using Google Firebase (Auth + Cloud Firestore + Storage).
 *
 * - Offline-First architecture: Room SQLite remains the local source of truth so all transactions
 *   work instantaneously offline and pass automated tests without network dependency.
 * - Whenever `google-services.json` is configured in `app/`, this service automatically mirrors
 *   users, accounts, transactions, savings/term deposits, cards, and eKYC snapshots to Cloud Firestore
 *   & Firebase Storage, and pulls remote updates (e.g., Officer rate edits / KYC updates) into Room.
 */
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

    /**
     * Authenticates the user with Firebase Auth (creating the cloud auth account if first login).
     */
    suspend fun ensureSignedIn(email: String, password: String): Boolean {
        val firebaseAuth = auth() ?: return false
        return runCatching {
            val cleanEmail = email.ifBlank { "user@mebanking.vn" }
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

    /**
     * Pushes a user profile (including eKYC verification state) to Cloud Firestore.
     */
    fun pushUserAsync(user: User) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to user.id,
                    "username" to user.username,
                    "fullName" to user.fullName,
                    "email" to user.email,
                    "phone" to user.phone,
                    "role" to user.role.name,
                    "kycVerified" to user.kycVerified,
                    "updatedAt" to System.currentTimeMillis(),
                )
                db.collection("users").document(user.id.toString())
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    fun pushUserEntityAsync(user: UserEntity) {
        pushUserAsync(user.toDomainModel())
    }

    /**
     * Pushes updated account balance/interest rate/status to Cloud Firestore.
     */
    fun pushAccountAsync(account: Account) {
        val db = firestore() ?: return
        scope.launch {
            runCatching {
                val payload = mapOf(
                    "id" to account.id,
                    "userId" to account.userId,
                    "accountNumber" to account.accountNumber,
                    "accountType" to account.accountType.name,
                    "balance" to account.balance,
                    "currency" to account.currency,
                    "interestRate" to account.interestRate,
                    "monthlyPayment" to account.monthlyPayment,
                    "status" to account.status,
                    "updatedAt" to System.currentTimeMillis(),
                )
                db.collection("accounts").document(account.id.toString())
                    .set(payload, SetOptions.merge())
                    .await()
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    /**
     * Pushes a newly executed financial transaction and refreshes affected account balances on Firestore.
     */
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
                                "currency" to acc.currency,
                                "interestRate" to acc.interestRate,
                                "monthlyPayment" to acc.monthlyPayment,
                                "status" to acc.status,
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

    /**
     * Stores an eKYC facial thumbnail directly in Cloud Firestore (`ekyc_snapshots/{userId}`)
     * so it works on the free Firebase Spark plan without requiring Blaze Storage billing,
     * and optionally mirrors the full JPEG to Firebase Storage if enabled.
     */
    fun uploadEkycSnapshotAsync(userId: Long, jpegBytes: ByteArray) {
        val db = firestore()
        val storageRef = storage()?.reference
        if (db == null && storageRef == null) return
        scope.launch {
            runCatching {
                val thumbBase64 = createCompactBase64Thumbnail(jpegBytes)
                val now = System.currentTimeMillis()
                val downloadUrl = if (storageRef != null) {
                    runCatching {
                        val fileRef = storageRef.child("ekyc/$userId/face_latest.jpg")
                        fileRef.putBytes(jpegBytes).await()
                        fileRef.downloadUrl.await().toString()
                    }.getOrNull()
                } else {
                    null
                }
                if (db != null) {
                    val snapshotDoc = mutableMapOf<String, Any>(
                        "userId" to userId,
                        "imageBase64" to thumbBase64,
                        "dataUri" to "data:image/jpeg;base64,$thumbBase64",
                        "updatedAt" to now,
                    )
                    if (downloadUrl != null) snapshotDoc["storageUrl"] = downloadUrl
                    db.collection("ekyc_snapshots").document(userId.toString())
                        .set(snapshotDoc, SetOptions.merge())
                        .await()

                    val meta = mutableMapOf<String, Any>(
                        "kycVerified" to true,
                        "ekycVerifiedAt" to now,
                        "hasEkycPhoto" to true,
                    )
                    if (downloadUrl != null) meta["ekycPhotoUrl"] = downloadUrl
                    db.collection("users").document(userId.toString())
                        .set(meta, SetOptions.merge())
                        .await()
                }
                markSynced()
            }.onFailure { recordError(it) }
        }
    }

    private fun createCompactBase64Thumbnail(jpegBytes: ByteArray): String {
        val decoded = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
            ?: return Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        val maxDim = 180
        val w = decoded.width
        val h = decoded.height
        val scaled = if (w > maxDim || h > maxDim) {
            val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
            Bitmap.createScaledBitmap(
                decoded,
                (w * ratio).toInt().coerceAtLeast(1),
                (h * ratio).toInt().coerceAtLeast(1),
                true,
            )
        } else {
            decoded
        }
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 70, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Pushes current local Room user, accounts, and recent transactions to Cloud Firestore
     * on login so newly created cloud databases are immediately populated.
     */
    suspend fun syncRoomToCloud(database: AppDatabase, userId: Long) {
        val db = firestore() ?: return
        runCatching {
            val userDao = database.userDao()
            val accountDao = database.accountDao()
            val txDao = database.transactionDao()
            val currentUser = userDao.getById(userId) ?: return
            val now = System.currentTimeMillis()

            val usersToSync = if (currentUser.role == Role.OFFICER) {
                userDao.getAll().first()
            } else {
                listOf(currentUser)
            }
            for (u in usersToSync) {
                val uPayload = mapOf(
                    "id" to u.id,
                    "username" to u.username,
                    "fullName" to u.fullName,
                    "email" to u.email,
                    "phone" to u.phone,
                    "role" to u.role.name,
                    "kycVerified" to u.kycVerified,
                    "updatedAt" to now,
                )
                db.collection("users").document(u.id.toString())
                    .set(uPayload, SetOptions.merge())
                    .await()
            }

            val accountsToSync = if (currentUser.role == Role.OFFICER) {
                accountDao.getAll().first()
            } else {
                accountDao.getAccountsByUserIdSync(userId)
            }
            for (acc in accountsToSync) {
                val accPayload = mapOf(
                    "id" to acc.id,
                    "userId" to acc.userId,
                    "accountNumber" to acc.accountNumber,
                    "accountType" to acc.accountType.name,
                    "balance" to acc.balance,
                    "currency" to acc.currency,
                    "interestRate" to acc.interestRate,
                    "monthlyPayment" to acc.monthlyPayment,
                    "status" to acc.status,
                    "updatedAt" to now,
                )
                db.collection("accounts").document(acc.id.toString())
                    .set(accPayload, SetOptions.merge())
                    .await()
            }

            val recentTxs = txDao.getTransactionsForUser(userId).first().take(20)
            for (tx in recentTxs) {
                val txPayload = mapOf(
                    "id" to tx.id,
                    "fromAccountId" to tx.fromAccountId,
                    "toAccountId" to tx.toAccountId,
                    "toAccountNo" to tx.toAccountNo,
                    "externalBankId" to tx.externalBankId,
                    "type" to tx.type.name,
                    "amount" to tx.amount,
                    "status" to tx.status.name,
                    "note" to tx.note,
                    "timestamp" to tx.timestamp,
                )
                db.collection("transactions").document(tx.id.toString())
                    .set(txPayload, SetOptions.merge())
                    .await()
            }
            markSynced()
        }.onFailure { recordError(it) }
    }

    /**
     * Pulls latest account interest rates, statuses, new accounts & KYC status from Cloud Firestore into local Room DB.
     */
    suspend fun syncFromCloudToRoom(database: AppDatabase, userId: Long) {
        val db = firestore() ?: return
        runCatching {
            val userDao = database.userDao()
            val remoteUser = db.collection("users").document(userId.toString()).get().await()
            if (remoteUser.exists()) {
                val localUser = userDao.getById(userId)
                val remoteKyc = remoteUser.getBoolean("kycVerified")
                if (localUser != null && remoteKyc == true && !localUser.kycVerified) {
                    userDao.update(localUser.copy(kycVerified = true))
                }
            }

            val remoteAccounts = db.collection("accounts")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            val accountDao = database.accountDao()
            for (doc in remoteAccounts.documents) {
                val accId = doc.getLong("id") ?: continue
                val remoteRate = doc.getDouble("interestRate")
                val remoteStatus = doc.getString("status")
                val remoteNumber = doc.getString("accountNumber")
                val remoteTypeStr = doc.getString("accountType")
                val remoteBalance = doc.getLong("balance")
                val localAcc = accountDao.getById(accId)
                if (localAcc == null && !remoteNumber.isNullOrBlank()) {
                    val existingByNo = accountDao.getByAccountNumber(remoteNumber)
                    if (existingByNo == null) {
                        val accType = runCatching {
                            AccountType.valueOf(remoteTypeStr ?: "CHECKING")
                        }.getOrDefault(AccountType.CHECKING)
                        accountDao.insert(
                            AccountEntity(
                                userId = userId,
                                accountNumber = remoteNumber,
                                accountType = accType,
                                balance = remoteBalance ?: 0L,
                                currency = doc.getString("currency") ?: "VND",
                                interestRate = remoteRate ?: 0.0,
                                monthlyPayment = doc.getLong("monthlyPayment") ?: 0L,
                                status = remoteStatus ?: "ACTIVE",
                            ),
                        )
                    }
                } else if (localAcc != null) {
                    val updatedRate = remoteRate ?: localAcc.interestRate
                    val updatedStatus = remoteStatus ?: localAcc.status
                    if (updatedRate != localAcc.interestRate || updatedStatus != localAcc.status) {
                        accountDao.update(
                            localAcc.copy(
                                interestRate = updatedRate,
                                status = updatedStatus,
                            ),
                        )
                    }
                }
            }
            markSynced()
        }.onFailure { recordError(it) }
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
