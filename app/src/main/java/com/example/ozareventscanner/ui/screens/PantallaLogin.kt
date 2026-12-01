package com.example.ozareventscanner.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ozareventscanner.ui.components.ZendovBrand
import com.example.ozareventscanner.ui.components.ZendovIcons
import com.example.ozareventscanner.ui.theme.*
import com.example.ozareventscanner.viewmodel.AuthViewModel
import com.example.ozareventscanner.viewmodel.LoginUiState

/**
 * Pantalla de Acceso — Zendov Scanner.
 * Implementación 1:1 del diseño oficial en Figma Make.
 */
@Composable
fun PantallaLogin(
    viewModel: AuthViewModel,
    onLoginExitoso: () -> Unit
) {
    var mostrarBottomSheet by remember { mutableStateOf(false) }
    val loginState by viewModel.loginState.collectAsState()

    LaunchedEffect(loginState) {
        if (loginState is LoginUiState.Autenticado) {
            onLoginExitoso()
        } else if (loginState is LoginUiState.ErrorCredenciales) {
            mostrarBottomSheet = true
        }
    }

    if (mostrarBottomSheet) {
        BackHandler {
            viewModel.limpiarError()
            mostrarBottomSheet = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
    ) {
        // Trama arquitectónica ultra-sutil de fondo
        FondoEditorialGrid()

        // Pantalla de Bienvenida
        PantallaBienvenidaZendov(
            onComenzar = {
                viewModel.limpiarError()
                mostrarBottomSheet = true
            }
        )

        // Al pulsar "Comenzar", emerge la hoja de inicio de sesión
        AnimatedVisibility(
            visible = mostrarBottomSheet,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(320, easing = FastOutSlowInEasing)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(220, easing = FastOutSlowInEasing)
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.24f))
                    .clickable {
                        viewModel.limpiarError()
                        mostrarBottomSheet = false
                    }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.84f)
                        .align(Alignment.BottomCenter)
                        .clickable(enabled = false) {},
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GrayLight2)
                ) {
                    PantallaFormularioZendov(
                        viewModel = viewModel,
                        loginState = loginState,
                        onRegresar = {
                            viewModel.limpiarError()
                            mostrarBottomSheet = false
                        }
                    )
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Pantalla 1: Bienvenida Editorial Minimalista
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun PantallaBienvenidaZendov(
    onComenzar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Barra Superior: Identidad Zendov limpia
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                com.example.ozareventscanner.ui.components.ZendovBrandMark(size = 30.dp)
                Text(
                    text = "zendov",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorForeground,
                    letterSpacing = (-0.04).sp
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = GreenLight3,
                border = androidx.compose.foundation.BorderStroke(1.dp, GreenLight2)
            ) {
                Text(
                    text = "SCANNER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.4.sp,
                    color = GreenDark2,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        // Centro: Hero Editorial
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Text(
                text = "Todo listo para",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = ColorForeground,
                lineHeight = 42.sp,
                letterSpacing = (-0.04).sp
            )
            Text(
                text = "recibirlos.",
                fontSize = 42.sp,
                fontWeight = FontWeight.Normal,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Serif,
                color = GreenDark2,
                lineHeight = 44.sp,
                letterSpacing = (-0.03).sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Control de asistencia y entrega de beneficios en estación, con respaldo local automático.",
                fontSize = 14.sp,
                color = ColorForegroundMuted,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Bento compacto de capacidades reales
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, GrayLight2)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Modo offline",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorForeground
                        )
                        Text(
                            text = "Escanea sin conexión",
                            fontSize = 12.sp,
                            color = ColorForegroundMuted
                        )
                    }

                    VerticalDivider(thickness = 1.dp, color = GrayLight2)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Sincronización",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorForeground
                        )
                        Text(
                            text = "Respaldo por evento",
                            fontSize = 12.sp,
                            color = ColorForegroundMuted
                        )
                    }
                }
            }
        }

        // Parte Inferior: CTA Principal y Versión
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Button(
                onClick = onComenzar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenDark2,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comenzar",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = "Zendov Scanner · v1.0.0",
                fontSize = 11.sp,
                color = GrayBase,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            )
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Formulario Comenzar (Figma Make Sheet)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun PantallaFormularioZendov(
    viewModel: AuthViewModel,
    loginState: LoginUiState,
    onRegresar: () -> Unit
) {
    var dni by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var mostrarPin by remember { mutableStateOf(false) }

    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Barra Superior del Sheet: Botón "< Regresar" (1:1 Figma Make)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onRegresar() }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = ZendovIcons.ArrowLeft,
                    contentDescription = "Regresar",
                    tint = ColorForegroundMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Regresar",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorForegroundMuted
                )
            }
        }

        // Títulos del Formulario: Centrados según Figma
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Comenzar",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ColorForeground,
                textAlign = TextAlign.Center,
                letterSpacing = (-0.04).sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ingresa tus credenciales de staff",
                fontSize = 14.sp,
                color = ColorForegroundMuted,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Campo: Documento de identidad (sin leadingIcon)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Documento de identidad",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ColorForeground
            )
            OutlinedTextField(
                value = dni,
                onValueChange = {
                    dni = it.filter { ch -> ch.isLetterOrDigit() }
                    viewModel.limpiarError()
                },
                placeholder = {
                    Text(
                        "Ej. 12345678",
                        color = ColorTextMuted,
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                enabled = loginState !is LoginUiState.Cargando && loginState !is LoginUiState.Autenticado,
                colors = outlinedFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Campo: PIN de acceso (sin leadingIcon)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "PIN de acceso",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ColorForeground
            )
            OutlinedTextField(
                value = pin,
                onValueChange = {
                    val soloDigitos = it.filter { ch -> ch.isDigit() }
                    if (soloDigitos.length <= 8) {
                        pin = soloDigitos
                        viewModel.limpiarError()
                    }
                },
                placeholder = {
                    Text(
                        "••••••••",
                        color = ColorTextMuted,
                        fontSize = 14.sp
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { mostrarPin = !mostrarPin }) {
                        Icon(
                            imageVector = if (mostrarPin)
                                Icons.Default.VisibilityOff
                            else
                                Icons.Default.Visibility,
                            contentDescription = if (mostrarPin) "Ocultar PIN" else "Mostrar PIN",
                            tint = ColorTextSecondary
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (mostrarPin)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboard?.hide()
                        viewModel.iniciarSesion(dni, pin)
                    }
                ),
                enabled = loginState !is LoginUiState.Cargando && loginState !is LoginUiState.Autenticado,
                colors = outlinedFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Alerta de Error de Credenciales
        AnimatedVisibility(visible = loginState is LoginUiState.ErrorCredenciales) {
            Surface(
                color = StatusDangerSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = StatusDanger,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = (loginState as? LoginUiState.ErrorCredenciales)?.mensaje
                            ?: "Documento o PIN incorrecto",
                        color = StatusDangerText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Botón Iniciar sesión con flecha derecha
        Button(
            onClick = {
                keyboard?.hide()
                viewModel.iniciarSesion(dni, pin)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GreenDark2,
                contentColor = Color.White
            ),
            enabled = dni.length >= 6 && pin.length == 8 && loginState !is LoginUiState.Cargando
        ) {
            if (loginState is LoginUiState.Cargando) {
                CircularProgressIndicator(
                    color = GreenBase,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Verificando credenciales...", fontSize = 15.sp)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Iniciar sesión",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Trama Arquitectónica Sutil de Fondo (Minimalist UI)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun FondoEditorialGrid() {
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        val paso = 36.dp.toPx()
        val colorLinea = Color(0xFF003826).copy(alpha = 0.035f)
        var x = paso
        while (x < size.width) {
            drawLine(
                color = colorLinea,
                start = androidx.compose.ui.geometry.Offset(x, 0f),
                end = androidx.compose.ui.geometry.Offset(x, size.height),
                strokeWidth = 1f
            )
            x += paso
        }
        var y = paso
        while (y < size.height) {
            drawLine(
                color = colorLinea,
                start = androidx.compose.ui.geometry.Offset(0f, y),
                end = androidx.compose.ui.geometry.Offset(size.width, y),
                strokeWidth = 1f
            )
            y += paso
        }
    }
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GreenDark2,
    unfocusedBorderColor = ColorBorder,
    cursorColor = GreenDark2,
    focusedTextColor = ColorForeground,
    unfocusedTextColor = ColorForeground,
    focusedLabelColor = GreenDark2,
    unfocusedLabelColor = ColorTextSecondary,
    focusedContainerColor = GrayLight3,
    unfocusedContainerColor = GrayLight3
)
