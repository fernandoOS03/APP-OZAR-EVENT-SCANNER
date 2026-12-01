package com.example.ozareventscanner.network

import com.example.ozareventscanner.data.SessionEvent
import com.example.ozareventscanner.data.SessionEventBus
import com.example.ozareventscanner.data.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor de OkHttp que inyecta automáticamente la cabecera
 * "Authorization: Bearer <token>" y notifica expiración de sesión (401)
 * o cierre de evento (403 EVENT_FINISHED).
 */
class AuthInterceptor(private val sessionManagerProvider: () -> SessionManager?) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Si la petición ya tiene Authorization o es el endpoint de login, no alteramos
        if (originalRequest.header("Authorization") != null ||
            originalRequest.url.encodedPath.contains("api/v1/scanner/auth")) {
            return chain.proceed(originalRequest)
        }

        val token = sessionManagerProvider()?.obtenerToken()
        val requestBuilder = originalRequest.newBuilder()

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        if (response.code == 401) {
            SessionEventBus.emit(
                SessionEvent.SessionExpired("Tu sesión ha expirado. Inicia sesión nuevamente para continuar.")
            )
        } else if (response.code == 403) {
            val bodyPreview = try {
                response.peekBody(1024).string()
            } catch (_: Exception) {
                ""
            }
            if (bodyPreview.contains("EVENT_FINISHED")) {
                SessionEventBus.emit(
                    SessionEvent.EventFinished("El evento ya ha finalizado. Tus credenciales han sido deshabilitadas.")
                )
            }
        }

        return response
    }
}
