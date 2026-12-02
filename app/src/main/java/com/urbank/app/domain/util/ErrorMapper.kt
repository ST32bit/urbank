package com.urbank.app.domain.util

import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.toDomainError

object ErrorMapper {
    fun toDomainError(throwable: Throwable): DomainError = throwable.toDomainError()
}
