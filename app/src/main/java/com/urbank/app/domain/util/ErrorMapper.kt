package com.urbank.app.domain.util

import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.toDomainError

object ErrorMapper {
    /**
     * Sanitizes [throwable] into a safe [DomainError].
     * Rethrows [kotlinx.coroutines.CancellationException] immediately.
     */
    fun toDomainError(throwable: Throwable): DomainError = throwable.toDomainError()
}
