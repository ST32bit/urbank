package com.urbank.app.domain.service

import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.data.repository.AuthRepository
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.SessionState
import com.urbank.app.domain.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionManager {
    val sessionState: StateFlow<SessionState>
    val currentSession: UserSession?
    suspend fun login(username: String, password: CharSequence): Result<UserSession>
    fun startSession(session: UserSession)
    fun touchSession() {}
    fun updateSessionFullName(fullName: String) {}
    fun clearLoginLockout(username: String) {}
    fun isPasswordChangeRequired(userId: Long): Boolean = false
    fun setPasswordChangeRequired(userId: Long, required: Boolean) {}
    fun expireSession()
    fun logout()
    fun reset()
}

class DefaultSessionManager(
    private val userDao: UserDao? = null,
    private val passwordHasher: PasswordHasher = PasswordHasher,
    private val authRepository: AuthRepository? = null,
    private val sessionTimeoutMs: Long = DEFAULT_SESSION_TIMEOUT_MS,
    private val lockoutPrefs: android.content.SharedPreferences? = null,
) : SessionManager {

    companion object {
        const val DEFAULT_SESSION_TIMEOUT_MS: Long = 15 * 60 * 1000L
    }

    constructor(userDao: UserDao, passwordHasher: PasswordHasher = PasswordHasher) : this(
        userDao,
        passwordHasher,
        null,
        DEFAULT_SESSION_TIMEOUT_MS,
        null,
    )

    constructor(authRepository: AuthRepository, passwordHasher: PasswordHasher = PasswordHasher) : this(
        null,
        passwordHasher,
        authRepository,
        DEFAULT_SESSION_TIMEOUT_MS,
        null,
    )

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Unauthenticated)
    override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    @Volatile
    private var lastActivityTimestamp: Long = 0L

    private val failedLoginAttempts = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val loginLockedUntil = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val loginLockStage = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val passwordChangeRequiredMap = java.util.concurrent.ConcurrentHashMap<Long, Boolean>()
    private val maxLoginAttempts = 5

    private fun getFailedAttempts(lockKey: String): Int =
        failedLoginAttempts[lockKey] ?: lockoutPrefs?.getInt("lock_attempts_$lockKey", 0) ?: 0

    private fun setFailedAttempts(lockKey: String, attempts: Int) {
        failedLoginAttempts[lockKey] = attempts
        lockoutPrefs?.edit()?.putInt("lock_attempts_$lockKey", attempts)?.apply()
    }

    private fun removeFailedAttempts(lockKey: String) {
        failedLoginAttempts.remove(lockKey)
        lockoutPrefs?.edit()?.remove("lock_attempts_$lockKey")?.apply()
    }

    private fun getLockedUntil(lockKey: String): Long =
        loginLockedUntil[lockKey] ?: lockoutPrefs?.getLong("lock_until_$lockKey", 0L) ?: 0L

    private fun setLockedUntil(lockKey: String, untilMs: Long) {
        loginLockedUntil[lockKey] = untilMs
        lockoutPrefs?.edit()?.putLong("lock_until_$lockKey", untilMs)?.apply()
    }

    private fun getLockStage(lockKey: String): Int =
        loginLockStage[lockKey] ?: lockoutPrefs?.getInt("lock_stage_$lockKey", 0) ?: 0

    private fun setLockStage(lockKey: String, stage: Int) {
        loginLockStage[lockKey] = stage
        lockoutPrefs?.edit()?.putInt("lock_stage_$lockKey", stage)?.apply()
    }

    override fun clearLoginLockout(username: String) {
        val key = username.trim().lowercase()
        failedLoginAttempts.remove(key)
        loginLockedUntil.remove(key)
        loginLockStage.remove(key)
        lockoutPrefs?.edit()
            ?.remove("lock_attempts_$key")
            ?.remove("lock_until_$key")
            ?.remove("lock_stage_$key")
            ?.apply()
    }

    override fun isPasswordChangeRequired(userId: Long): Boolean =
        passwordChangeRequiredMap[userId]
            ?: lockoutPrefs?.getBoolean("must_change_pw_$userId", false)
            ?: false

    override fun setPasswordChangeRequired(userId: Long, required: Boolean) {
        passwordChangeRequiredMap[userId] = required
        lockoutPrefs?.edit()?.let { editor ->
            if (required) {
                editor.putBoolean("must_change_pw_$userId", true)
            } else {
                editor.remove("must_change_pw_$userId")
            }
            editor.apply()
        }
    }

    override fun touchSession() {
        if (_sessionState.value is SessionState.Authenticated) {
            lastActivityTimestamp = System.currentTimeMillis()
        }
    }

    override val currentSession: UserSession?
        get() = when (val state = _sessionState.value) {
            is SessionState.Authenticated -> {
                val referenceTs = if (lastActivityTimestamp > 0L) lastActivityTimestamp else state.user.loginTimestamp
                if (System.currentTimeMillis() - referenceTs > sessionTimeoutMs) {
                    expireSession()
                    null
                } else {
                    lastActivityTimestamp = System.currentTimeMillis()
                    state.user
                }
            }
            else -> null
        }

    override suspend fun login(username: String, password: CharSequence): Result<UserSession> {
        val trimmedUsername = username.trim()
        if (trimmedUsername.isBlank() || password.isEmpty()) {
            return Result.failure(DomainError.InvalidData("Tên đăng nhập và mật khẩu không được để trống"))
        }

        val lockKey = trimmedUsername.lowercase()
        val nowTs = System.currentTimeMillis()
        val lockedUntil = getLockedUntil(lockKey)

        val (userId, dbUsername, role, fullName, storedHash, isDbLocked) = if (authRepository != null) {
            val user = authRepository.getUserByUsername(trimmedUsername)
                ?: return Result.failure(DomainError.Unauthorized("Sai tên đăng nhập hoặc mật khẩu"))
            val hash = authRepository.getPasswordHashByUsername(trimmedUsername)
                ?: return Result.failure(DomainError.Unauthorized("Sai tên đăng nhập hoặc mật khẩu"))
            UserData(user.id, user.username, user.role, user.fullName, hash, user.isLoginLocked)
        } else if (userDao != null) {
            val entity = userDao.getByUsername(trimmedUsername)
                ?: return Result.failure(DomainError.Unauthorized("Sai tên đăng nhập hoặc mật khẩu"))
            UserData(entity.id, entity.username, entity.role, entity.fullName, entity.passwordHash, entity.isLoginLocked)
        } else {
            return Result.failure(DomainError.SystemError("Hệ thống xác thực tạm thời gián đoạn. Vui lòng thử lại sau."))
        }

        if (nowTs < lockedUntil) {
            val remSeconds = ((lockedUntil - nowTs) / 1000L).coerceAtLeast(1L)
            val waitText = if (remSeconds >= 60L) {
                "${(remSeconds + 59L) / 60L} phút"
            } else {
                "$remSeconds giây"
            }
            val msg = if (role == Role.OFFICER) {
                "Tài khoản Officer đang tạm chờ do nhập sai mật khẩu nhiều lần. Vui lòng thử lại sau $waitText hoặc liên hệ Quản trị viên để cấp lại mật khẩu."
            } else {
                "Tài khoản đã bị tạm khóa do nhập sai mật khẩu. Vui lòng thử lại sau $waitText hoặc liên hệ nhân viên hỗ trợ."
            }
            return Result.failure(DomainError.Unauthorized(msg))
        }

        if (isDbLocked && role != Role.OFFICER) {
            return Result.failure(
                DomainError.Unauthorized("Tài khoản đã bị khóa do nhập sai mật khẩu quá số lần quy định. Vui lòng gửi yêu cầu mở khóa lên nhân viên ngân hàng."),
            )
        }

        val isMatch = passwordHasher.verifyPassword(password.toString(), storedHash)
        if (!isMatch) {
            val attempts = getFailedAttempts(lockKey) + 1
            if (attempts >= maxLoginAttempts) {
                removeFailedAttempts(lockKey)
                val currentStage = getLockStage(lockKey)
                if (role == Role.OFFICER) {
                    val nextMinutes = currentStage + 1
                    setLockStage(lockKey, nextMinutes)
                    setLockedUntil(lockKey, nowTs + nextMinutes * 60_000L)
                    return Result.failure(
                        DomainError.Unauthorized(
                            "Nhập sai mật khẩu 5 lần! Tài khoản Officer tạm chờ $nextMinutes phút trước khi thử lại (nếu quên mật khẩu, vui lòng liên hệ Quản trị viên để cấp lại).",
                        ),
                    )
                }
                return when (currentStage) {
                    0 -> {
                        setLockStage(lockKey, 1)
                        setLockedUntil(lockKey, nowTs + 60_000L)
                        Result.failure(
                            DomainError.Unauthorized("Nhập sai mật khẩu 5 lần! Tài khoản tạm khóa 1 phút."),
                        )
                    }
                    1 -> {
                        setLockStage(lockKey, 2)
                        setLockedUntil(lockKey, nowTs + 5 * 60_000L)
                        Result.failure(
                            DomainError.Unauthorized("Nhập sai liên tiếp 5 lần! Tài khoản tạm khóa 5 phút."),
                        )
                    }
                    else -> {
                        setLockStage(lockKey, 3)
                        if (authRepository != null) {
                            authRepository.setLoginLocked(userId, true)
                        } else if (userDao != null) {
                            userDao.getById(userId)?.let { userDao.update(it.copy(isLoginLocked = true)) }
                        }
                        Result.failure(
                            DomainError.Unauthorized("Tài khoản đã bị khóa vĩnh viễn do nhập sai mật khẩu liên tiếp. Vui lòng gửi yêu cầu lên nhân viên ngân hàng để mở khóa."),
                        )
                    }
                }
            }
            setFailedAttempts(lockKey, attempts)
            val nextLabel = if (role == Role.OFFICER) {
                "tạm chờ ${getLockStage(lockKey) + 1} phút"
            } else {
                when (getLockStage(lockKey)) {
                    0 -> "tạm khóa 1 phút"
                    1 -> "tạm khóa 5 phút"
                    else -> "khóa vĩnh viễn tài khoản"
                }
            }
            return Result.failure(
                DomainError.Unauthorized("Sai mật khẩu (còn ${maxLoginAttempts - attempts} lần thử trước khi $nextLabel)"),
            )
        }

        clearLoginLockout(lockKey)

        if (passwordHasher.needsUpgrade(storedHash)) {
            val upgradedHash = passwordHasher.hashPasswordV1(password.toString())
            if (authRepository != null) {
                authRepository.updatePasswordHash(userId, upgradedHash)
            } else if (userDao != null) {
                val entity = userDao.getByUsername(trimmedUsername)
                if (entity != null) {
                    userDao.update(entity.copy(passwordHash = upgradedHash))
                }
            }
        }

        val session = UserSession(
            userId = userId,
            username = dbUsername,
            role = role,
            fullName = fullName,
            loginTimestamp = System.currentTimeMillis(),
        )
        startSession(session)
        return Result.success(session)
    }

    override fun startSession(session: UserSession) {
        lastActivityTimestamp = System.currentTimeMillis()
        _sessionState.value = SessionState.Authenticated(session)
    }

    override fun updateSessionFullName(fullName: String) {
        val cleaned = fullName.trim()
        if (cleaned.isBlank()) return
        val current = _sessionState.value
        if (current is SessionState.Authenticated) {
            _sessionState.value = SessionState.Authenticated(
                current.user.copy(fullName = cleaned),
            )
        }
    }

    override fun expireSession() {
        lastActivityTimestamp = 0L
        _sessionState.value = SessionState.Expired
    }

    override fun logout() {
        lastActivityTimestamp = 0L
        _sessionState.value = SessionState.LoggedOut
    }

    override fun reset() {
        lastActivityTimestamp = 0L
        _sessionState.value = SessionState.Unauthenticated
    }

    private data class UserData(
        val id: Long,
        val username: String,
        val role: Role,
        val fullName: String,
        val passwordHash: String,
        val isLoginLocked: Boolean = false,
    )
}
