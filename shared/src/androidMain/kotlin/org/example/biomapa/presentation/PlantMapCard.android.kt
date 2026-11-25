package org.example.biomapa.presentation

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.example.biomapa.domain.model.Planta
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import kotlin.math.roundToInt

@Composable
actual fun PlantMapCard(
    plantas: List<Planta>,
    onPlantClick: (Int) -> Unit,
    modifier: Modifier,
    mostrarMinhaLocalizacao: Boolean,
) {
    if (LocalInspectionMode.current) {
        MapPreviewPlaceholder(modifier)
        return
    }

    val context = LocalContext.current
    var locationPermissionGranted by remember { mutableStateOf(hasLocationPermission(context)) }
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions(),
        ) { result ->
            locationPermissionGranted = result.values.any { it }
        }

    val center = remember(plantas) { plantas.firstWithCoordinates() ?: MapPoint(CampusCenter.latitude, CampusCenter.longitude) }
    val corMarcador = MaterialTheme.colorScheme.primary.toArgb()
    val corContornoMarcador = MaterialTheme.colorScheme.surface.toArgb()
    val iconeMarcador = remember(corMarcador, corContornoMarcador) { iconeDePlanta(context.resources, corMarcador, corContornoMarcador) }
    val mapView =
        remember {
            configureOsmdroid(context)
            val tileProvider =
                MapTileProviderBasic(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                }
            MapView(context, tileProvider).apply {
                setMultiTouchControls(true)
                controller.setZoom(17.0)
            }
        }

    LaunchedEffect(Unit) {
        if (mostrarMinhaLocalizacao && !locationPermissionGranted) {
            permissionLauncher.launch(LocationPermissions)
        }
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { mapView },
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(MaterialTheme.shapes.extraLarge),
                update = { view ->
                    view.controller.setCenter(GeoPoint(center.latitude, center.longitude))
                    view.overlays.clear()

                    if (mostrarMinhaLocalizacao && locationPermissionGranted) {
                        view.overlays.add(
                            MyLocationNewOverlay(GpsMyLocationProvider(context), view).apply {
                                enableMyLocation()
                                enableFollowLocation()
                                runOnFirstFix {
                                    view.post {
                                        myLocation?.let { location ->
                                            view.controller.setZoom(17.0)
                                            view.controller.animateTo(location)
                                        }
                                    }
                                }
                            },
                        )
                    }

                    plantas.forEach { planta ->
                        val latitude = planta.latitude ?: return@forEach
                        val longitude = planta.longitude ?: return@forEach
                        view.overlays.add(
                            Marker(view).apply {
                                position = GeoPoint(latitude, longitude)
                                title = planta.nome
                                snippet = planta.localizacao
                                icon = iconeMarcador
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                setOnMarkerClickListener { _, _ ->
                                    planta.id?.let { onPlantClick(it) }
                                    true
                                }
                            },
                        )
                    }
                    view.invalidate()
                },
            )

            SeloDoMapa(modifier = Modifier.align(Alignment.TopStart).padding(14.dp)) {
                PontoVerde()
                TextoMono(
                    texto = if (mostrarMinhaLocalizacao && locationPermissionGranted) "OpenStreetMap · Você está aqui" else "OpenStreetMap",
                    cor = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (mostrarMinhaLocalizacao) {
                SeloDoMapa(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    Icon(
                        Icons.Default.Eco,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    val comCoordenadas = plantas.count { it.latitude != null && it.longitude != null }
                    Text(
                        text =
                            when (comCoordenadas) {
                                0 -> "Nenhuma planta marcada"
                                1 -> "1 planta mapeada"
                                else -> "$comCoordenadas plantas mapeadas"
                            },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

// Preview do IDE não tem Activity (permissões) nem suporta o MapView do osmdroid.
@Composable
internal fun MapPreviewPlaceholder(modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = LocalBioMapaColors.current.mapa,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Mapa (indisponível no preview)",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// Pino redondo verde com contorno claro e uma folha, como no design. O bitmap tem 48x48dp,
// então o alvo de toque do marcador (que usa os limites do ícone) já fica no mínimo recomendado.
internal fun iconeDePlanta(
    resources: Resources,
    corFundo: Int,
    corContorno: Int,
): BitmapDrawable {
    val densidade = resources.displayMetrics.density
    val tamanho = (TamanhoMarcadorDp * densidade).roundToInt()
    val bitmap = Bitmap.createBitmap(tamanho, tamanho, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val centro = tamanho / 2f
    val pincel = Paint(Paint.ANTI_ALIAS_FLAG)

    pincel.color = SombraMarcador
    canvas.drawCircle(centro, centro + 1.5f * densidade, RaioMarcadorDp * densidade, pincel)
    pincel.color = corContorno
    canvas.drawCircle(centro, centro, RaioMarcadorDp * densidade, pincel)
    pincel.color = corFundo
    canvas.drawCircle(centro, centro, (RaioMarcadorDp - ContornoMarcadorDp) * densidade, pincel)

    // Folha: elipse inclinada em traço, na cor do contorno.
    pincel.style = Paint.Style.STROKE
    pincel.strokeWidth = 1.6f * densidade
    pincel.color = corContorno
    val meiaFolha = 6f * densidade
    canvas.save()
    canvas.rotate(-45f, centro, centro)
    canvas.drawOval(RectF(centro - meiaFolha * 0.6f, centro - meiaFolha, centro + meiaFolha * 0.6f, centro + meiaFolha), pincel)
    canvas.restore()

    return BitmapDrawable(resources, bitmap)
}

private const val TamanhoMarcadorDp = 48f
private const val RaioMarcadorDp = 20f
private const val ContornoMarcadorDp = 3f
private const val SombraMarcador = 0x33000000

private data class MapPoint(val latitude: Double, val longitude: Double)

private fun List<Planta>.firstWithCoordinates(): MapPoint? {
    val planta = firstOrNull { it.latitude != null && it.longitude != null } ?: return null
    return MapPoint(latitude = planta.latitude!!, longitude = planta.longitude!!)
}
