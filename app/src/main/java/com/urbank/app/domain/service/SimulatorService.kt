package com.urbank.app.domain.service

import com.urbank.app.domain.model.Bill
import com.urbank.app.domain.model.BillPaymentResult
import com.urbank.app.domain.model.ExternalBank
import com.urbank.app.domain.model.TransactionResult
import com.urbank.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface SimulatorService {
    suspend fun simulateInterbankTransfer(
        fromAccountId: Long,
        bankCode: String,
        toAccountNo: String,
        amount: Long,
        idempotencyKey: String,
        session: UserSession,
    ): Result<TransactionResult>

    suspend fun payBill(
        billId: Long,
        fromAccountId: Long,
        idempotencyKey: String,
        session: UserSession,
    ): Result<BillPaymentResult>

    fun getSupportedBanks(): Flow<List<ExternalBank>>
    fun getUnpaidBills(userId: Long): Flow<List<Bill>>
    fun getBillsByUserId(userId: Long): Flow<List<Bill>>
}
