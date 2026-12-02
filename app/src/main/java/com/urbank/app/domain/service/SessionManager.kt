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
    fun updateSessionFullName(fullName: String) {}
    fun clearLoginLockout(username: String) {}
    fun expireSession()
    fun logout()
    fun reset()
}

class DefaultSessionManager(
    private val userDao: UserDao? = null,
    private val passwordHasher: PasswordHasher = PasswordHasher,
    private val authRepository: AuthRepository? = null,
    private val sessionTimeoutMs: Long = DEFAULT_SESSION_TIMEOUT_MS,
) : SessionManager {

    companion object {
        const val DEFAULT_SESSION_TIMEOUT_MS: Long = 15 * 60 * 1000L // 15 minutes
    }

    constructor(userDao: UserDao, passwordHasher: PasswordHasher = PasswordHasher) : this(
        userDao,
        passwordHasher,
        null,
        DEFAULT_SESSION_TIMEOUT_MS,
    )

    constructor(authRepository: AuthRepository, passwordHasher: PasswordHasher = PasswordHasher) : this(
        null,
        passwordHasher,
        authRepository,
        DEFAULT_SESSION_TIMEOUT_MS,
    )

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Unauthenticated)
    override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val failedLoginAttempts = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val loginLockedUntil = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val loginLockStage = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val maxLoginAttempts = 5

    override fun clearLoginLockout(username: String) {
        val key = username.trim().lowercase()
        failedLoginAttempts.remove(key)
        loginLockedUntil.remove(key)
        loginLockStage.remove(key)
    }

    override val currentSession: UserSession?
        get() = when (val state = _sessionState.value) {
            is SessionState.Authenticated -> {
                if (System.currentTimeMillis() - state.user.loginTimestamp > sessionTimeoutMs) {
                    expireSession()
                    null
                } else {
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
        val lockedUntil = loginLockedUntil[lockKey] ?: 0L
        if (nowTs < lockedUntil) {
            val remSeconds = ((lockedUntil - nowTs) / 1000L).coerceAtLeast(1L)
            val waitText = if (remSeconds >= 60L) {
                "${(remSeconds + 59L) / 60L} phút"
            } else {
                "$remSeconds giây"
            }
            return Result.failure(
                DomainError.Unauthorized("Tài khoản đã bị tạm khóa do nhập sai mật khẩu. Vui lòng thử lại sau $waitText hoặc liên hệ Officer."),
            )
        }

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
            return Result.failure(DomainError.SystemError("No repository or DAO configured for SessionManager"))
        }

        if (isDbLocked) {
            return Result.failure(
                DomainError.Unauthorized("Tài khoản đã bị khóa do nhập sai mật khẩu quá số lần quy định. Vui lòng gửi yêu cầu mở khóa lên Officer."),
            )
        }

        val isMatch = passwordHasher.verifyPassword(password.toString(), storedHash)
        if (!isMatch) {
            val attempts = (failedLoginAttempts[lockKey] ?: 0) + 1
            if (attempts >= maxLoginAttempts) {
                failedLoginAttempts.remove(lockKey)
                val currentStage = loginLockStage[lockKey] ?: 0
                return when (currentStage) {
                    0 -> {
                        loginLockStage[lockKey] = 1
                        loginLockedUntil[lockKey] = nowTs + 60_000L
                        Result.failure(
                            DomainError.Unauthorized("Nhập sai mật khẩu 5 lần! Tài khoản tạm khóa 1 phút."),
                        )
                    }
                    1 -> {
                        loginLockStage[lockKey] = 2
                        loginLockedUntil[lockKey] = nowTs + 5 * 60_000L
                        Result.failure(
                            DomainError.Unauthorized("Nhập sai liên tiếp 5 lần! Tài khoản tạm khóa 5 phút."),
                        )
                    }
                    else -> {
                        loginLockStage[lockKey] = 3
                        if (authRepository != null) {
                            authRepository.setLoginLocked(userId, true)
                        } else if (userDao != null) {
                            userDao.getById(userId)?.let { userDao.update(it.copy(isLoginLocked = true)) }
                        }
                        Result.failure(
                            DomainError.Unauthorized("Tài khoản đã bị khóa vĩnh viễn do nhập sai mật khẩu liên tiếp. Vui lòng gửi yêu cầu lên Officer để mở khóa."),
                        )
                    }
                }
            }
            failedLoginAttempts[lockKey] = attempts
            val nextLabel = when (loginLockStage[lockKey] ?: 0) {
                0 -> "tạm khóa 1 phút"
                1 -> "tạm khóa 5 phút"
                else -> "khóa vĩnh viễn tài khoản"
            }
            return Result.failure(
                DomainError.Unauthorized("Sai mật khẩu (còn ${maxLoginAttempts - attempts} lần thử trước khi $nextLabel)"),
            )
        }

        failedLoginAttempts.remove(lockKey)
        loginLockedUntil.remove(lockKey)
        loginLockStage.remove(lockKey)

        // Automatic upgrade-on-login for legacy hashes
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
        _sessionState.value = SessionState.Expired
    }

    override fun logout() {
        _sessionState.value = SessionState.LoggedOut
    }

    override fun reset() {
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
