package com.example.ozareventscanner.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class SessionAuthEvent(val mensaje: String) {
    class SessionExpired(mensaje: String) : SessionAuthEvent(mensaje)
    class EventFinished(mensaje: String) : SessionAuthEvent(mensaje)
}

object SessionEventBus {
    private val _events = MutableSharedFlow<SessionAuthEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SessionAuthEvent> = _events.asSharedFlow()

    fun emit(event: SessionAuthEvent) {
        _events.tryEmit(event)
    }
}
