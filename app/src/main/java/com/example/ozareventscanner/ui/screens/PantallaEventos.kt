package com.example.ozareventscanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ozareventscanner.data.BeneficioEntity
import com.example.ozareventscanner.network.StaffDataDto
import com.example.ozareventscanner.ui.components.ZendovIcons
import com.example.ozareventscanner.ui.theme.*
import com.example.ozareventscanner.viewmodel.EventoViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Pestaña "Inicio" — Zendov Scanner.
 * Vista editorial minimalista alineada con Overview: superficies planas,
 * tipografía tabular y lista unificada de beneficios listos para escanear.
 */
@Composable
fun PantallaEventos(
    staffActual: StaffDataDto?,
    eventoViewModel: EventoViewModel,
    onEscanearBeneficio: (BeneficioEntity) -> Unit
) {
    val eventoData = staffActual?.evento
    val nombreEvento = eventoData?.nombre ?: "Zendov Tech Summit 2025"
    val eventoId = eventoData?.eventoId ?: "EVT-025"

    val beneficios by eventoViewModel.beneficiosActivos.collectAsState()
    val totalAsistentes by eventoViewModel.totalAsistentes.collectAsState()
    val conteoPorBeneficio by eventoViewModel.conteoPorBeneficio.collectAsState()

    LaunchedEffect(eventoId) {
        eventoViewModel.cargarBeneficios(eventoId)
    }

    val nombreCompleto = staffActual?.nombreCompleto ?: "Staff"
    val primerNombre = nombreCompleto.split(" ").firstOrNull() ?: "Staff"
    val iniciales = nombreCompleto.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "ST" }

    val fechaHoy = remember {
        val localeEs = Locale.forLanguageTag("es-ES")
        val formato = SimpleDateFormat("EEEE, d 'de' MMMM", localeEs)
        formato.format(Date()).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(localeEs) else it.toString()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ── 1. Cabecera Editorial ─────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fechaHoy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorForegroundMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hola, $primerNombre",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorForeground,
                        letterSpacing = (-0.04).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = GreenLight3,
                    border = BorderStroke(1.dp, GreenLight2)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = iniciales,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = GreenDark2
                        )
                    }
                }
            }
        }

        // ── 2. Tarjeta Compacta del Evento (Bento Editorial Plano) ────────────
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GrayLight2)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(GreenDark2)
                        )
                        Text(
                            text = nombreEvento,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorForeground,
                            lineHeight = 23.sp,
                            letterSpacing = (-0.03).sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = GrayLight2)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$totalAsistentes",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = ColorForeground
                            )
                            Text(
                                text = "participantes",
                                fontSize = 12.sp,
                                color = ColorForegroundMuted
                            )
                        }

                        VerticalDivider(thickness = 1.dp, color = GrayLight2)

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${beneficios.size}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = GreenDark2
                            )
                            Text(
                                text = "beneficios",
                                fontSize = 12.sp,
                                color = ColorForegroundMuted
                            )
                        }
                    }
                }
            }
        }

        // ── 3. Encabezado de Sección: Beneficios ──────────────────────────────
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Beneficios",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorForeground,
                    letterSpacing = (-0.02).sp
                )
                Text(
                    text = "Selecciona un beneficio para abrir el escáner",
                    fontSize = 12.sp,
                    color = ColorForegroundMuted
                )
            }
        }

        // ── 4. Contenedor Unificado de Beneficios ─────────────────────────────
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GrayLight2)
            ) {
                if (beneficios.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Sin beneficios disponibles",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorForeground
                        )
                        Text(
                            text = "Se mostrarán automáticamente al sincronizar el evento.",
                            fontSize = 12.sp,
                            color = ColorForegroundMuted
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        beneficios.forEachIndexed { index, beneficio ->
                            val numStr = String.format(Locale.US, "%02d", index + 1)
                            val entregados = conteoPorBeneficio[beneficio.id] ?: 0
                            val progreso = if (totalAsistentes > 0) {
                                (entregados.toFloat() / totalAsistentes.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            val porcentaje = (progreso * 100).toInt()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEscanearBeneficio(beneficio) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = numStr,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = GrayBase
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = beneficio.nombre,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ColorForeground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (!beneficio.descripcion.isNullOrBlank()) {
                                        Text(
                                            text = beneficio.descripcion,
                                            fontSize = 12.sp,
                                            color = ColorForegroundMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    LinearProgressIndicator(
                                        progress = { progreso },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = GreenDark1,
                                        trackColor = GrayLight2
                                    )

                                    Text(
                                        text = "$entregados/$totalAsistentes entregados · $porcentaje%",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = GrayBase
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Surface(
                                    onClick = { onEscanearBeneficio(beneficio) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = GreenLight3,
                                    border = BorderStroke(1.dp, GreenLight2),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = ZendovIcons.Scan,
                                            contentDescription = "Escanear ${beneficio.nombre}",
                                            tint = GreenDark2,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (index < beneficios.lastIndex) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = GrayLight2,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
