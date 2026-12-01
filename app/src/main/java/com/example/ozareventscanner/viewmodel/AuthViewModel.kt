package com.example.ozareventscanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ozareventscanner.OzarApplication
import com.example.ozareventscanner.data.BeneficioEntity
import com.example.ozareventscanner.data.EscaneoEntity
import com.example.ozareventscanner.data.ParticipanteEntity
import com.example.ozareventscanner.network.EventoStaffDto
import com.example.ozareventscanner.network.RetrofitClient
import com.example.ozareventscanner.network.SessionAuthEvent
import com.example.ozareventscanner.network.SessionEventBus
import com.example.ozareventscanner.network.StaffDataDto
import com.example.ozareventscanner.network.StaffLoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// ─────────────────────────────────────────────────────────────────────────────
// UI State del Login de Staff
// ─────────────────────────────────────────────────────────────────────────────
sealed class LoginUiState {
    object Idle : LoginUiState()
    object Cargando : LoginUiState()
    data class ErrorCredenciales(val mensaje: String) : LoginUiState()
    data class Autenticado(val staff: StaffDataDto) : LoginUiState()
}

/**
 * ViewModel de autenticación de Staff para Ozar Events Scanner.
 *
 * Implementa el Endpoint Móvil #1: POST /api/v1/scanner/auth (DNI + PIN de 8 dígitos).
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = (application as OzarApplication).sessionManager
    private val apiService     = RetrofitClient.apiService

    private val _loginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState: StateFlow<LoginUiState> = _loginState

    private val _staffActual = MutableStateFlow<StaffDataDto?>(null)
    val staffActual: StateFlow<StaffDataDto?> = _staffActual

    init {
        verificarSesionExistente()
        observarEventosDeSesion()
    }

    private fun observarEventosDeSesion() {
        viewModelScope.launch {
            SessionEventBus.events.collect { event ->
                if (_staffActual.value?.staffId == MODEL_STAFF_ID) {
                    return@collect
                }
                if (_staffActual.value != null || sessionManager.estaAutenticado()) {
                    cerrarSesionConMensaje(event.mensaje)
                }
            }
        }
    }

    fun registrarActividad() {
        sessionManager.registrarActividad()
    }

    fun verificarInactividad(): Boolean {
        if (sessionManager.haExpiradoPorInactividad()) {
            cerrarSesionConMensaje("Tu sesión se cerró por 15 minutos de inactividad. Inicia sesión nuevamente.")
            return true
        }
        return false
    }

    /** Verifica si ya hay un token y datos de staff guardados localmente. */
    fun verificarSesionExistente() {
        if (sessionManager.estaAutenticado()) {
            if (sessionManager.haExpiradoPorInactividad()) {
                cerrarSesionConMensaje("Tu sesión se cerró por 15 minutos de inactividad. Inicia sesión nuevamente.")
                return
            }
            val staff = sessionManager.obtenerStaff()
            if (staff != null) {
                sessionManager.registrarActividad()
                _staffActual.value = staff
                _loginState.value  = LoginUiState.Autenticado(staff)
            }
        }
    }

    /**
     * Autentica al operador del staff validando el documento y el código generado (PIN de 8 dígitos).
     */
    fun iniciarSesion(dni: String, pin: String) {
        val dniLimpio = dni.trim()
        val pinLimpio = pin.trim()

        // Validaciones estrictas de formato de Documento y Código Generado (PIN)
        if (dniLimpio.isBlank()) {
            _loginState.value = LoginUiState.ErrorCredenciales("Por favor ingresa tu documento de identidad.")
            return
        }

        if (dniLimpio.length < 6) {
            _loginState.value = LoginUiState.ErrorCredenciales("El documento de identidad debe tener al menos 6 caracteres.")
            return
        }

        if (pinLimpio.isBlank()) {
            _loginState.value = LoginUiState.ErrorCredenciales("Por favor ingresa tu código generado (PIN de acceso).")
            return
        }

        if (pinLimpio.length != 8 || !pinLimpio.all { it.isDigit() }) {
            _loginState.value = LoginUiState.ErrorCredenciales("El código generado (PIN) debe tener exactamente 8 dígitos numéricos.")
            return
        }

        // Usuario modelo local para revisar el flujo completo de la app
        if (dniLimpio == MODEL_USER_DNI && pinLimpio == MODEL_USER_PIN) {
            iniciarSesionUsuarioModelo()
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginUiState.Cargando
            try {
                val response = apiService.loginStaff(
                    StaffLoginRequest(
                        documentoIdentidad = dniLimpio,
                        pinAcceso          = pinLimpio
                    )
                )

                // Guardar la sesión persistente con JWT
                sessionManager.guardarSesion(response.token, response.staff)
                _staffActual.value = response.staff
                _loginState.value  = LoginUiState.Autenticado(response.staff)

            } catch (e: HttpException) {
                val serverMsg = try {
                    val body = e.response()?.errorBody()?.string()
                    if (!body.isNullOrBlank()) {
                        org.json.JSONObject(body).optString("message").takeIf { it.isNotBlank() }
                    } else null
                } catch (_: Exception) {
                    null
                }

                val errorMsg = when (e.code()) {
                    401 -> serverMsg ?: "Credenciales no válidas o no autorizadas"
                    403 -> serverMsg ?: "Acceso denegado. El staff se encuentra inactivo para este evento."
                    404 -> serverMsg ?: "Operador no encontrado en el sistema."
                    else -> serverMsg ?: "Error del servidor (${e.code()}). Intenta nuevamente."
                }
                _loginState.value = LoginUiState.ErrorCredenciales(errorMsg)

            } catch (e: IOException) {
                _loginState.value = LoginUiState.ErrorCredenciales(
                    "No se pudo conectar con el servidor. Verifica tu conexión a internet e intenta nuevamente."
                )

            } catch (e: Exception) {
                _loginState.value = LoginUiState.ErrorCredenciales("Error inesperado: ${e.localizedMessage}")
            }
        }
    }

    /** Cierra la sesión activa del Staff. */
    fun cerrarSesion() {
        sessionManager.cerrarSesion()
        _staffActual.value = null
        _loginState.value  = LoginUiState.Idle
    }

    /** Cierra la sesión activa preservando los escaneos pendientes en Room y muestra el motivo en Login. */
    fun cerrarSesionConMensaje(mensaje: String) {
        sessionManager.cerrarSesion()
        _staffActual.value = null
        _loginState.value  = LoginUiState.ErrorCredenciales(mensaje)
    }

    /**
     * Inicia sesión con el usuario modelo de la app (DNI 12345678 / PIN 87654321)
     * para recorrer todas las pantallas y modales del flujo sin alterar el backend.
     */
    private fun iniciarSesionUsuarioModelo() {
        viewModelScope.launch {
            _loginState.value = LoginUiState.Cargando
            val eventoId = "EVT-025"
            val eventoNombre = "Zendov Tech Summit 2025"
            val staff = StaffDataDto(
                staffId = MODEL_STAFF_ID,
                nombreCompleto = "Luis Mendoza",
                documentoIdentidad = MODEL_USER_DNI,
                rol = "Coordinador de accesos",
                cargo = "Coordinador de accesos",
                evento = EventoStaffDto(
                    eventoId = eventoId,
                    nombre = eventoNombre,
                    slug = "zendov-summit-2025",
                    tenantId = "tenant_zendov_2025"
                )
            )

            val dao = getApplication<OzarApplication>().database.participante()
            if (dao.obtenerBeneficiosActivos().isEmpty()) {
                dao.insertarBeneficios(
                    listOf(
                        BeneficioEntity("ben-01", "Kit de bienvenida", 1, true, eventoId, eventoNombre, "Bolso + credencial"),
                        BeneficioEntity("ben-02", "Almuerzo ejecutivo", 2, true, eventoId, eventoNombre, "Salón principal · 13:00"),
                        BeneficioEntity("ben-03", "Acceso conferencia", 3, true, eventoId, eventoNombre, "Auditorio A"),
                        BeneficioEntity("ben-04", "Merch oficial", 4, true, eventoId, eventoNombre, "Acceso exclusivo")
                    )
                )
                dao.insertarParticipantes(
                    listOf(
                        ParticipanteEntity("550e8400-e29b-41d4-a716-446655440001", "María Camila Pérez", "V-18.542.901", "maria.perez@zendov.com", eventoId),
                        ParticipanteEntity("550e8400-e29b-41d4-a716-446655440002", "Andrés Rodríguez", "V-28.491.023", "andres.rodriguez@zendov.com", eventoId)
                    )
                )
            }

            sessionManager.guardarSesion("modelo-local-token", staff)
            _staffActual.value = staff
            _loginState.value = LoginUiState.Autenticado(staff)
        }
    }

    /** Limpia mensajes de error al editar los campos. */
    fun limpiarError() {
        if (_loginState.value is LoginUiState.ErrorCredenciales) {
            _loginState.value = LoginUiState.Idle
        }
    }

    companion object {
        const val MODEL_USER_DNI = "12345678"
        const val MODEL_USER_PIN = "87654321"
        const val MODEL_STAFF_ID = "staff-modelo-zendov"
    }
}
