package com.urbank.app.domain.model

sealed interface AuthenticationDecision {
    data object Approved : AuthenticationDecision
    data class Rejected(val reason: String) : AuthenticationDecision
    data object Cancelled : AuthenticationDecision
    data object TimedOut : AuthenticationDecision
    data object Unavailable : AuthenticationDecision
    data object PendingPolicy : AuthenticationDecision
}
