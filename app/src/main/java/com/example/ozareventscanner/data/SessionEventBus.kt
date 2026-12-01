package com.example.ozareventscanner.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class SessionEvent(val mensaje: String) {
    class SessionExpired(mensaje: String) : SessionEvent(mensaje)
    class EventFinished(mensaje: String) : SessionEvent(mensaje)
}

object SessionEventBus {
    private val _events = MutableSharedFlow<SessionEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SessionEvent> = _events.asSharedFlow()

    fun emit(event: SessionEvent) {
        _events.tryEmit(event)
    }
}
