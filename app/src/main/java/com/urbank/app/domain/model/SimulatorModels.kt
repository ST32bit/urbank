package com.urbank.app.domain.model

sealed interface SimulatorState {
    data object Created : SimulatorState
    data object PendingPayment : SimulatorState
    data object Paid : SimulatorState
    data object Completed : SimulatorState
    data class Failed(val reason: String) : SimulatorState
}

data class BillPaymentResult(
    val billId: Long,
    val transactionId: Long,
    val amount: Long,
    val paidAt: Long,
    val status: SimulatorState,
    val lifecycleHistory: List<SimulatorState> = listOf(
        SimulatorState.Created,
        SimulatorState.PendingPayment,
        SimulatorState.Paid,
        SimulatorState.Completed,
    ),
)
