package com.example.ozareventscanner.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ozareventscanner.ui.components.ModalBottomSheetResultadoScan
import com.example.ozareventscanner.ui.components.ZendovIcons
import com.example.ozareventscanner.ui.theme.*
import com.example.ozareventscanner.viewmodel.EventoViewModel
import com.example.ozareventscanner.viewmodel.ScanUiState
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

/**
 * Pantalla de Escaneo Inmersivo — Zendov Scanner.
 * Implementación 1:1 de Figma Make con retícula animada, esquinas acentuadas,
 * indicador LIVE y validación en tiempo real.
 */
@Composable
fun PantallaLectorQr(
    viewModel: EventoViewModel,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val scanState by viewModel.scanState.collectAsState()
    val scanModalData by viewModel.scanModalData.collectAsState()
    val beneficioSeleccionado by viewModel.beneficioSeleccionado.collectAsState()

    var tienePermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> tienePermiso = concedido }

    LaunchedEffect(Unit) {
        if (!tienePermiso) launcher.launch(Manifest.permission.CAMERA)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GrayDark2)
    ) {
        if (tienePermiso) {
            // ── 1. Visor de Cámara CameraX ────────────────────────────────────
            CameraPreviewWithValidation(
                modifier = Modifier.fillMaxSize(),
                estaEscaneandoActivo = scanState is ScanUiState.Idle && scanModalData == null,
                onQrDetectado = { codigo ->
                    viewModel.validarYMarcarParticipante(codigo)
                }
            )

            // ── 2. Viñeta óptica limpia (mantiene el visor central despejado) ─
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF00141D).copy(alpha = 0.62f),
                                Color(0xFF00141D).copy(alpha = 0.22f),
                                Color(0xFF00141D).copy(alpha = 0.22f),
                                Color(0xFF00141D).copy(alpha = 0.78f)
                            )
                        )
                    )
            )

            // ── 3. Retícula Óptica Minimalista (sin texto encima del visor) ───
            var indiceSimulacion by remember { mutableIntStateOf(0) }
            val esUsuarioModelo = remember { viewModel.esUsuarioModelo() }
            val uuidsSimulacion = remember {
                listOf(
                    "550e8400-e29b-41d4-a716-446655440001",
                    "550e8400-e29b-41d4-a716-446655440002"
                )
            }

            ZendovFocusZone(
                scanState = scanState,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-28).dp)
                    .size(248.dp)
                    .then(
                        if (esUsuarioModelo && scanModalData == null) {
                            Modifier.clickable {
                                val uuid = uuidsSimulacion[indiceSimulacion % uuidsSimulacion.size]
                                indiceSimulacion++
                                viewModel.validarYMarcarParticipante(uuid)
                            }
                        } else {
                            Modifier
                        }
                    )
            )

            // ── 4. Indicador sutil solo mientras procesa una lectura ──────────
            AnimatedVisibility(
                visible = scanState is ScanUiState.Procesando,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-28).dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF00141D).copy(alpha = 0.85f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = GreenBase,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Validando...",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

        } else {
            // ── Permiso de Cámara Requerido ───────────────────────────────────
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = GreenLight1.copy(alpha = 0.6f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Permiso de cámara requerido",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Para escanear códigos QR de acreditación y entrega de beneficios necesitas habilitar el acceso a la cámara.",
                        color = GrayBase,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                    )
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenDark2)
                    ) {
                        Text("Permitir acceso", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ── 5. Barra Superior Minimalista (solo ícono de volver) ──────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Surface(
                onClick = onVolver,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF00141D).copy(alpha = 0.68f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = ZendovIcons.ArrowLeft,
                        contentDescription = "Volver",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // ── 6. Dock Inferior Minimalista (solo beneficio + indicación) ────────
        if (tienePermiso && scanModalData == null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF00141D).copy(alpha = 0.86f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = beneficioSeleccionado?.nombre ?: "Escáner QR",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "Encuadra el código QR del participante",
                        color = Color.White.copy(alpha = 0.70f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // ── 7. Modal BottomSheet de Resultado ─────────────────────────────────
        scanModalData?.let { data ->
            ModalBottomSheetResultadoScan(
                data = data,
                onDismiss = {
                    viewModel.cerrarModalScan()
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Retícula de Escaneo Inmersiva Zendov — 1:1 Figma Make
// ─────────────────────────────────────────────────────────────────────────────
private data class SparkPoint(val xRatio: Float, val yRatio: Float, val delayFraction: Float)

private val sparksList = listOf(
    SparkPoint(0.10f, 0.14f, 0.0f),
    SparkPoint(0.88f, 0.16f, 0.35f),
    SparkPoint(0.92f, 0.72f, 0.15f),
    SparkPoint(0.14f, 0.84f, 0.55f),
    SparkPoint(0.74f, 0.90f, 0.75f),
    SparkPoint(0.24f, 0.08f, 0.25f)
)

@Composable
private fun ZendovFocusZone(
    scanState: ScanUiState,
    modifier: Modifier = Modifier
) {
    val colorAcento = when (scanState) {
        is ScanUiState.Valido -> StatusSuccess
        is ScanUiState.YaEscaneado,
        is ScanUiState.FormatoInvalido -> StatusWarning
        is ScanUiState.NoEncontrado,
        is ScanUiState.ErrorScan -> StatusDanger
        else -> GreenBase
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sparks_transition")
    val twinkleProgressState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkle_progress"
    )

    Box(
        modifier = modifier.drawBehind {
            val cornerLen = 36.dp.toPx()
            val radius = 14.dp.toPx()
            val strokeWidth = 2.2.dp.toPx()
            val w = size.width
            val h = size.height
            val twinkleProgress = twinkleProgressState.value

            // Marco fino exterior ultra-sutil para definir la ventana óptica
            drawRoundRect(
                color = Color.White.copy(alpha = 0.12f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                style = Stroke(width = 1.dp.toPx())
            )

            // 4 Esquinas de precisión
            val pathTL = Path().apply {
                moveTo(0f, cornerLen)
                lineTo(0f, radius)
                quadraticTo(0f, 0f, radius, 0f)
                lineTo(cornerLen, 0f)
            }
            drawPath(pathTL, color = colorAcento, style = Stroke(width = strokeWidth))

            val pathTR = Path().apply {
                moveTo(w - cornerLen, 0f)
                lineTo(w - radius, 0f)
                quadraticTo(w, 0f, w, radius)
                lineTo(w, cornerLen)
            }
            drawPath(pathTR, color = colorAcento, style = Stroke(width = strokeWidth))

            val pathBL = Path().apply {
                moveTo(0f, h - cornerLen)
                lineTo(0f, h - radius)
                quadraticTo(0f, h, radius, h)
                lineTo(cornerLen, h)
            }
            drawPath(pathBL, color = colorAcento, style = Stroke(width = strokeWidth))

            val pathBR = Path().apply {
                moveTo(w - cornerLen, h)
                lineTo(w - radius, h)
                quadraticTo(w, h, w, h - radius)
                lineTo(w, h - cornerLen)
            }
            drawPath(pathBR, color = colorAcento, style = Stroke(width = strokeWidth))

            // Retícula óptica central ultra-sutil (mira de precisión sin texto)
            val cx = w / 2f
            val cy = h / 2f
            val crossHalf = 7.dp.toPx()
            val crossStroke = 1.dp.toPx()
            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(cx - crossHalf, cy),
                end = Offset(cx + crossHalf, cy),
                strokeWidth = crossStroke
            )
            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(cx, cy - crossHalf),
                end = Offset(cx, cy + crossHalf),
                strokeWidth = crossStroke
            )

            // 6 destellos perimetrales discretos
            sparksList.forEach { spark ->
                val sparkPhase = (twinkleProgress + spark.delayFraction) % 1f
                val alpha = (0.15f + 0.55f * kotlin.math.sin(sparkPhase * Math.PI.toFloat())).coerceIn(0.10f, 0.70f)
                val sx = w * spark.xRatio
                val sy = h * spark.yRatio
                drawCircle(
                    color = GreenLight1.copy(alpha = alpha),
                    radius = 1.6.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }
        }
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// CameraX Preview + ML Kit Analyzer
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun CameraPreviewWithValidation(
    modifier: Modifier = Modifier,
    estaEscaneandoActivo: Boolean,
    onQrDetectado: (String) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }

    // Referencias actualizadas para evitar closures obsoletos dentro de AndroidView.factory
    val activoState by rememberUpdatedState(estaEscaneandoActivo)
    val onQrDetectadoState by rememberUpdatedState(onQrDetectado)

    // Control atómico de concurrencia y cooldown para la cámara
    val isProcessingQr = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    val ultimoTimestampEscaneo = remember { java.util.concurrent.atomic.AtomicLong(0L) }

    LaunchedEffect(estaEscaneandoActivo) {
        if (estaEscaneandoActivo) {
            isProcessingQr.set(false)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            scanner.close()
            executor.shutdown()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                    val now = System.currentTimeMillis()
                    val cooldownActivo = (now - ultimoTimestampEscaneo.get()) < 1500L

                    if (!activoState || isProcessingQr.get() || cooldownActivo) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val mediaImage = imageProxy.image
                    if (mediaImage != null) {
                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )
                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                val barcode = barcodes.firstOrNull { it.rawValue != null }?.rawValue
                                if (barcode != null && isProcessingQr.compareAndSet(false, true)) {
                                    ultimoTimestampEscaneo.set(System.currentTimeMillis())
                                    onQrDetectadoState(barcode)
                                }
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    } else {
                        imageProxy.close()
                    }
                }


                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}
