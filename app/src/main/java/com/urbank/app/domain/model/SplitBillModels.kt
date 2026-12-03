package com.urbank.app.domain.model

enum class SplitMode(val displayName: String) {
    EQUAL("Chia đều"),
    CUSTOM("Tùy chỉnh"),
    PERCENTAGE("Theo %"),
}

data class SplitParticipant(
    val id: String,
    val name: String,
    val accountNumber: String? = null,
    val avatarEmoji: String = "👤",
    val amountVnd: Long,
    val isPaid: Boolean = false,
    val isCurrentUser: Boolean = false,
)

data class SplitBillGroup(
    val id: String,
    val title: String,
    val totalAmountVnd: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val splitMode: SplitMode = SplitMode.EQUAL,
    val participants: List<SplitParticipant>,
) {
    val paidCount: Int
        get() = participants.count { it.isPaid }

    val totalSettledVnd: Long
        get() = participants.filter { it.isPaid }.sumOf { it.amountVnd }

    val remainingVnd: Long
        get() = (totalAmountVnd - totalSettledVnd).coerceAtLeast(0L)

    val isFullySettled: Boolean
        get() = participants.isNotEmpty() && participants.all { it.isPaid }
}
