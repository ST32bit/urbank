package com.urbank.app.data.repository

import com.urbank.app.data.local.dao.AccountDao
import com.urbank.app.domain.model.Account
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAccountsByUserId(userId: Long): Flow<List<Account>>
    fun observeAccounts(userId: Long): Flow<List<Account>> = observeAccountsByUserId(userId)
    fun observeAllAccounts(): Flow<List<Account>>

    suspend fun getAccountById(id: Long): Account?
    suspend fun getAccount(id: Long): Account? = getAccountById(id)
    suspend fun getAccountByNumber(accountNumber: String): Account?
    suspend fun getAccountsByUserIdSync(userId: Long): List<Account>
    suspend fun getAllAccountsSync(): List<Account>

    suspend fun createAccount(account: Account): Long
    suspend fun updateAccount(account: Account): Int
    suspend fun count(): Int

    suspend fun getAccounts(): List<com.urbank.app.data.model.Account>
    suspend fun getAccount(id: String): com.urbank.app.data.model.Account
}

fun AccountRepository(
    accountDao: AccountDao,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
): AccountRepository = DefaultAccountRepository(accountDao, ioDispatcher)
