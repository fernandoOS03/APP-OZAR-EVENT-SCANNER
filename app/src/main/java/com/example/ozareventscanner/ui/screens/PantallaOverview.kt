package com.example.ozareventscanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.example.ozareventscanner.network.StaffDataDto
import com.example.ozareventscanner.ui.theme.*
import com.example.ozareventscanner.viewmodel.EventoViewModel

/**
 * Pantalla de Overview — Zendov Scanner.
 * Diseño editorial minimalista con bento-grid plano, tipografía tabular y jerarquía limpia.
 */
@Composable
fun PantallaOverview(
    staffActual: StaffDataDto?,
    eventoViewModel: EventoViewModel
) {
    val totalAsistentes by eventoViewModel.totalAsistentes.collectAsState()
    val beneficios by eventoViewModel.beneficiosActivos.collectAsState()
    val conteoPorBeneficio by eventoViewModel.conteoPorBeneficio.collectAsState()
    val totalEscaneados by eventoViewModel.totalParticipantesEscaneados.collectAsState()
    val escaneos by eventoViewModel.escaneosEntregados.collectAsState()

    val escaneosUltimaHora = remember(escaneos) {
        val ahora = System.currentTimeMillis()
        escaneos.count { (it.timestampEscaneo ?: 0L) >= ahora - 60 * 60 * 1000L }
    }
    val bucketsActividad = remember(escaneos) {
        val ahora = System.currentTimeMillis()
        val tamanoBucket = 5 * 60 * 1000L
        val conteos = (11 downTo 0).map { indice ->
            val desde = ahora - (indice + 1) * tamanoBucket
            val hasta = ahora - indice * tamanoBucket
            escaneos.count { (it.timestampEscaneo ?: 0L) in desde until hasta }
        }
        val maximo = conteos.maxOrNull()?.coerceAtLeast(1) ?: 1
        conteos.map { count ->
            count to if (count == 0) 0.10f else (count.toFloat() / maximo.toFloat()).coerceIn(0.22f, 1f)
        }
    }

    val progresoGeneral = if (totalAsistentes > 0) {
        (totalEscaneados.toFloat() / totalAsistentes.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val porcentaje = (progresoGeneral * 100).toInt()

    val nombreEvento = staffActual?.evento?.nombre ?: "Resumen del evento"
    val nombreStaff = staffActual?.nombreCompleto ?: "Staff"
    val iniciales = nombreStaff.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "ST" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── 1. Cabecera Editorial ─────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Overview",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorForeground,
                        letterSpacing = (-0.04).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = nombreEvento,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorForegroundMuted,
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

        // ── 2. Bento Principal: Acreditación + Métricas Integradas ────────────
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GrayLight2)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Acreditación general",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = ColorForegroundMuted
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = GreenLight3
                            ) {
                                Text(
                                    text = "$porcentaje%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = GreenDark2,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$totalEscaneados",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = ColorForeground,
                                lineHeight = 40.sp,
                                letterSpacing = (-0.04).sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "/ $totalAsistentes participantes",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = ColorForegroundMuted,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { progresoGeneral },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = GreenDark2,
                            trackColor = GrayLight2
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = GrayLight2)

                    // Sub-métricas integradas en dos columnas separadas por línea fina
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Entregas totales",
                                fontSize = 12.sp,
                                color = ColorForegroundMuted
                            )
                            Text(
                                text = "${escaneos.size}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = ColorForeground
                            )
                        }

                        VerticalDivider(thickness = 1.dp, color = GrayLight2)

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Última hora",
                                fontSize = 12.sp,
                                color = ColorForegroundMuted
                            )
                            Text(
                                text = "$escaneosUltimaHora",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = GreenDark2
                            )
                        }
                    }
                }
            }
        }

        // ── 3. Cadencia de Escaneo (Últimos 60 minutos) ───────────────────────
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GrayLight2)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ritmo de escaneo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorForeground
                        )
                        Text(
                            text = "Intervalos de 5 min",
                            fontSize = 11.sp,
                            color = ColorForegroundMuted
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        bucketsActividad.forEach { (count, altura) ->
                            Box(
                                modifier = Modifier
                                    .width(8.dp)
                                    .fillMaxHeight(altura)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (count > 0) GreenDark2 else GrayLight2
                                    )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Hace 60m",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GrayBase
                        )
                        Text(
                            text = "Hace 30m",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GrayBase
                        )
                        Text(
                            text = "Ahora",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ColorForegroundMuted
                        )
                    }
                }
            }
        }

        // ── 4. Desglose Agrupado por Beneficio ────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Desglose por beneficio",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorForeground
                )
                Text(
                    text = "${beneficios.size} en total",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = ColorForegroundMuted
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GrayLight2)
            ) {
                if (beneficios.isEmpty()) {
                    Text(
                        text = "Sin beneficios sincronizados para este evento.",
                        fontSize = 13.sp,
                        color = ColorForegroundMuted,
                        modifier = Modifier.padding(18.dp)
                    )
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        beneficios.forEachIndexed { index, beneficio ->
                            val entregados = conteoPorBeneficio[beneficio.id] ?: 0
                            val progreso = if (totalAsistentes > 0) {
                                (entregados.toFloat() / totalAsistentes.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            val pctBeneficio = (progreso * 100).toInt()

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = beneficio.nombre,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ColorForeground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "$entregados/$totalAsistentes · $pctBeneficio%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (entregados > 0) GreenDark2 else ColorForegroundMuted
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { progreso },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = GreenDark1,
                                    trackColor = GrayLight2
                                )
                            }

                            if (index < beneficios.lastIndex) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = GrayLight2,
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
