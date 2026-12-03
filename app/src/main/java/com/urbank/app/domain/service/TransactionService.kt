package com.urbank.app.domain.service

import com.urbank.app.domain.model.ReconciliationReport
import com.urbank.app.domain.model.TransactionResult
import com.urbank.app.domain.model.TransferRequest
import com.urbank.app.domain.model.UserSession

interface TransactionService {
    var authenticationPolicy: TransactionAuthenticationPolicy

    suspend fun executeTransfer(
        request: TransferRequest,
        session: UserSession,
    ): Result<TransactionResult>

    suspend fun executeDeposit(
        accountId: Long,
        amount: Long,
        idempotencyKey: String,
        session: UserSession,
    ): Result<TransactionResult>

    suspend fun executeDeposit(
        accountId: Long,
        amount: Long,
        idempotencyKey: String,
        session: UserSession,
        customNote: String?,
    ): Result<TransactionResult> = executeDeposit(accountId, amount, idempotencyKey, session)

    suspend fun executeWithdrawal(
        accountId: Long,
        amount: Long,
        idempotencyKey: String,
        session: UserSession,
    ): Result<TransactionResult>

    suspend fun reconcileLedger(accountId: Long): Result<ReconciliationReport>
}
