package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.model.MapProviderChoice
import com.example.model.NusaMartConstants
import com.example.model.resolveNearestIndonesianAddress
import com.example.ui.theme.Amber400
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue700
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical300
import com.example.ui.theme.Botanical50
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Forest500
import com.example.ui.theme.Forest700
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate500
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.max

// Full All-Indonesia Geographic Bounding Box (Sabang to Merauke, Miangas to Rote)
private const val MIN_ID_LAT = -11.2
private const val MAX_ID_LAT = 6.2
private const val MIN_ID_LNG = 94.8
private const val MAX_ID_LNG = 141.2

private fun indonesiaLatLngToBaseOffset(lat: Double, lng: Double, size: Size): Offset {
    val xNorm = ((lng - MIN_ID_LNG) / (MAX_ID_LNG - MIN_ID_LNG)).coerceIn(0.02, 0.98)
    val yNorm = ((MAX_ID_LAT - lat) / (MAX_ID_LAT - MIN_ID_LAT)).coerceIn(0.04, 0.96)
    return Offset((xNorm * size.width).toFloat(), (yNorm * size.height).toFloat())
}

private fun applyZoomPan(base: Offset, size: Size, zoom: Float, pan: Offset): Offset {
    val cx = size.width / 2f
    val cy = size.height / 2f
    return Offset(
        x = (base.x - cx) * zoom + cx + pan.x,
        y = (base.y - cy) * zoom + cy + pan.y
    )
}

private fun indonesiaLatLngToOffset(
    lat: Double,
    lng: Double,
    size: Size,
    zoom: Float = 1f,
    pan: Offset = Offset.Zero
): Offset {
    val base = indonesiaLatLngToBaseOffset(lat, lng, size)
    return applyZoomPan(base, size, zoom, pan)
}

private fun indonesiaOffsetToLatLng(
    offset: Offset,
    size: Size,
    zoom: Float = 1f,
    pan: Offset = Offset.Zero
): Pair<Double, Double> {
    if (size.width <= 0f || size.height <= 0f) return -6.2088 to 106.8456
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseX = (offset.x - pan.x - cx) / zoom + cx
    val baseY = (offset.y - pan.y - cy) / zoom + cy
    val xNorm = (baseX / size.width).coerceIn(0.02f, 0.98f)
    val yNorm = (baseY / size.height).coerceIn(0.02f, 0.98f)
    val lng = MIN_ID_LNG + xNorm * (MAX_ID_LNG - MIN_ID_LNG)
    val lat = MAX_ID_LAT - yNorm * (MAX_ID_LAT - MIN_ID_LAT)
    val rLat = String.format(Locale.US, "%.6f", lat).toDouble()
    val rLng = String.format(Locale.US, "%.6f", lng).toDouble()
    return rLat to rLng
}

private fun clampMapPan(pan: Offset, size: Size, zoom: Float): Offset {
    if (zoom <= 1.01f || size.width <= 0f || size.height <= 0f) return Offset.Zero
    val maxPanX = size.width * (zoom - 1f) / 2f
    val maxPanY = size.height * (zoom - 1f) / 2f
    return Offset(
        x = pan.x.coerceIn(-maxPanX, maxPanX),
        y = pan.y.coerceIn(-maxPanY, maxPanY)
    )
}

private fun centerPanOnLatLng(lat: Double, lng: Double, size: Size, zoom: Float): Offset {
    if (zoom <= 1.01f || size.width <= 0f || size.height <= 0f) return Offset.Zero
    val base = indonesiaLatLngToBaseOffset(lat, lng, size)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val raw = Offset(
        x = -(base.x - cx) * zoom,
        y = -(base.y - cy) * zoom
    )
    return clampMapPan(raw, size, zoom)
}

private fun boundedLatLngToOffset(
    lat: Double,
    lng: Double,
    minLat: Double,
    maxLat: Double,
    minLng: Double,
    maxLng: Double,
    size: Size,
    zoom: Float = 1f,
    pan: Offset = Offset.Zero
): Offset {
    val xNorm = ((lng - minLng) / (maxLng - minLng)).coerceIn(0.08, 0.92)
    val yNorm = ((maxLat - lat) / (maxLat - minLat)).coerceIn(0.12, 0.88)
    val base = Offset((xNorm * size.width).toFloat(), (yNorm * size.height).toFloat())
    return applyZoomPan(base, size, zoom, pan)
}

@Suppress("DEPRECATION")
private suspend fun resolveAddressFromCoordinates(
    context: Context,
    lat: Double,
    lng: Double
): String = withContext(Dispatchers.IO) {
    runCatching {
        if (Geocoder.isPresent()) {
            val geocoder = Geocoder(context, Locale("id", "ID"))
            val results = geocoder.getFromLocation(lat, lng, 1)
            val first = results?.firstOrNull()
            if (first != null) {
                val line = first.getAddressLine(0)
                if (!line.isNullOrBlank()) return@withContext line
                val parts = listOfNotNull(
                    first.thoroughfare,
                    first.subLocality,
                    first.locality,
                    first.adminArea
                ).filter { it.isNotBlank() }
                if (parts.isNotEmpty()) return@withContext parts.joinToString(", ")
            }
        }
    }
    resolveNearestIndonesianAddress(lat, lng)
}

@SuppressLint("MissingPermission")
private suspend fun fetchAccurateDeviceLocation(context: Context): Location? {
    val fused = LocationServices.getFusedLocationProviderClient(context)
    val fresh = suspendCancellableCoroutine<Location?> { cont ->
        val tokenSource = CancellationTokenSource()
        cont.invokeOnCancellation { tokenSource.cancel() }
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
            .addOnSuccessListener { loc ->
                if (cont.isActive) cont.resume(loc)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }
    if (fresh != null) return fresh

    val lastFused = suspendCancellableCoroutine<Location?> { cont ->
        fused.lastLocation
            .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
    }
    if (lastFused != null) return lastFused

    return runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    }.getOrNull()
}

@Composable
fun MapProviderSelectorBar(
    selected: MapProviderChoice,
    onSelect: (MapProviderChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Botanical50)
            .border(1.dp, Botanical200, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MapProviderChoice.entries.forEach { choice ->
            val active = choice == selected
            Surface(
                color = if (active) Forest800 else Color.Transparent,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(choice) }
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (choice == MapProviderChoice.APP_MAP) Icons.Default.Public else Icons.Default.Map,
                        contentDescription = null,
                        tint = if (active) Color.White else Forest800,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = choice.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else Forest900
                    )
                }
            }
        }
    }
}

@Composable
fun IndonesiaInteractiveMap(
    lat: Double,
    lng: Double,
    pinLabel: String,
    height: Dp = 195.dp,
    mapProvider: MapProviderChoice = MapProviderChoice.APP_MAP,
    onMapProviderChange: ((MapProviderChoice) -> Unit)? = null,
    onLocationSelected: (newLat: Double, newLng: Double, resolvedAddress: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var gpsLoading by remember { mutableStateOf(false) }
    var gpsStatusNote by remember { mutableStateOf<String?>(null) }
    var isEnlarged by remember { mutableStateOf(false) }
    var zoomLevel by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasIntSize by remember { mutableStateOf(IntSize.Zero) }
    var resolvedPreviewAddress by remember(lat, lng) {
        mutableStateOf(resolveNearestIndonesianAddress(lat, lng))
    }
    var addressConfirmedBadge by remember(lat, lng) { mutableStateOf(false) }

    val pulse by rememberInfiniteTransition(label = "pinPulse").animateFloat(
        initialValue = 10f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulseRadius"
    )

    fun applyCoordinateSelection(
        newLat: Double,
        newLng: Double,
        overrideAddress: String? = null,
        autoConfirmNote: String? = null
    ) {
        val cLat = newLat.coerceIn(MIN_ID_LAT, MAX_ID_LAT)
        val cLng = newLng.coerceIn(MIN_ID_LNG, MAX_ID_LNG)
        val rLat = String.format(Locale.US, "%.6f", cLat).toDouble()
        val rLng = String.format(Locale.US, "%.6f", cLng).toDouble()
        addressConfirmedBadge = false
        if (overrideAddress != null) {
            resolvedPreviewAddress = overrideAddress
            if (autoConfirmNote != null) gpsStatusNote = autoConfirmNote
            onLocationSelected(rLat, rLng, overrideAddress)
        } else {
            scope.launch {
                val resolved = resolveAddressFromCoordinates(context, rLat, rLng)
                resolvedPreviewAddress = resolved
                if (autoConfirmNote != null) gpsStatusNote = autoConfirmNote
                onLocationSelected(rLat, rLng, resolved)
            }
        }
    }

    fun triggerGpsLookup(centerMapAfterSync: Boolean = true) {
        scope.launch {
            gpsLoading = true
            gpsStatusNote = "Menyinkronkan koordinat GPS perangkat..."
            val loc = fetchAccurateDeviceLocation(context)
            gpsLoading = false
            if (loc != null) {
                val rLat = String.format(Locale.US, "%.6f", loc.latitude).toDouble()
                val rLng = String.format(Locale.US, "%.6f", loc.longitude).toDouble()
                val addr = resolveAddressFromCoordinates(context, rLat, rLng)
                resolvedPreviewAddress = addr
                gpsStatusNote = "Tersinkron GPS Perangkat (±${loc.accuracy.toInt()} m) • siap dijadikan alamat"
                if (centerMapAfterSync && canvasIntSize.width > 0 && canvasIntSize.height > 0) {
                    val targetZoom = max(zoomLevel, 2.5f)
                    zoomLevel = targetZoom
                    panOffset = centerPanOnLatLng(
                        rLat.coerceIn(MIN_ID_LAT, MAX_ID_LAT),
                        rLng.coerceIn(MIN_ID_LNG, MAX_ID_LNG),
                        Size(canvasIntSize.width.toFloat(), canvasIntSize.height.toFloat()),
                        targetZoom
                    )
                }
                addressConfirmedBadge = false
                onLocationSelected(rLat, rLng, addr)
            } else {
                gpsStatusNote = "Sinyal GPS perangkat belum tersedia. Pastikan lokasi/GPS aktif atau ketuk titik di peta."
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerGpsLookup()
        } else {
            gpsStatusNote = "Izin lokasi GPS ditolak. Ketuk langsung peta Indonesia untuk menaruh pin."
        }
    }

    fun requestOrRunGpsSync() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            triggerGpsLookup()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun confirmAsAddress() {
        val finalAddr = resolvedPreviewAddress.ifBlank { resolveNearestIndonesianAddress(lat, lng) }
        onLocationSelected(lat, lng, finalAddr)
        addressConfirmedBadge = true
        gpsStatusNote = "✓ Lokasi tersinkron & dijadikan sebagai $pinLabel"
    }

    // Google Maps mode automatically syncs device GPS directly without manual city selection
    LaunchedEffect(mapProvider) {
        if (mapProvider == MapProviderChoice.GOOGLE_MAPS) {
            requestOrRunGpsSync()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onMapProviderChange != null) {
            MapProviderSelectorBar(
                selected = mapProvider,
                onSelect = onMapProviderChange
            )
        }

        if (mapProvider == MapProviderChoice.APP_MAP) {
            // Quick city jump chips across all of Indonesia (App Map mode)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NusaMartConstants.INDONESIA_REGIONS.forEach { region ->
                    val isNear = abs(lat - region.lat) < 0.25 && abs(lng - region.lng) < 0.25
                    Surface(
                        color = if (isNear) Forest800 else Color.White,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isNear) Forest800 else Botanical200),
                        modifier = Modifier.clickable {
                            if (canvasIntSize.width > 0 && canvasIntSize.height > 0 && zoomLevel > 1.05f) {
                                panOffset = centerPanOnLatLng(
                                    region.lat,
                                    region.lng,
                                    Size(canvasIntSize.width.toFloat(), canvasIntSize.height.toFloat()),
                                    zoomLevel
                                )
                            }
                            applyCoordinateSelection(
                                region.lat,
                                region.lng,
                                region.addressSample,
                                "Wilayah ${region.city}, ${region.province} dipilih"
                            )
                        }
                    ) {
                        Text(
                            text = region.city,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNear) Color.White else Forest900,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            ZoomableIndonesiaMapBox(
                lat = lat,
                lng = lng,
                pinLabel = pinLabel,
                zoomLevel = zoomLevel,
                panOffset = panOffset,
                pulse = pulse,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height),
                onSizeChanged = { canvasIntSize = it },
                onTapLatLng = { nLat, nLng ->
                    gpsStatusNote = null
                    applyCoordinateSelection(nLat, nLng)
                },
                onTransform = { zoomChange, panChange, sizeF ->
                    val nextZoom = (zoomLevel * zoomChange).coerceIn(1f, 5f)
                    zoomLevel = nextZoom
                    panOffset = clampMapPan(panOffset + panChange, sizeF, nextZoom)
                },
                onZoomIn = {
                    val nextZoom = (zoomLevel + 0.6f).coerceIn(1f, 5f)
                    zoomLevel = nextZoom
                    if (canvasIntSize.width > 0 && canvasIntSize.height > 0) {
                        panOffset = centerPanOnLatLng(
                            lat.coerceIn(MIN_ID_LAT, MAX_ID_LAT),
                            lng.coerceIn(MIN_ID_LNG, MAX_ID_LNG),
                            Size(canvasIntSize.width.toFloat(), canvasIntSize.height.toFloat()),
                            nextZoom
                        )
                    }
                },
                onZoomOut = {
                    val nextZoom = (zoomLevel - 0.6f).coerceIn(1f, 5f)
                    zoomLevel = nextZoom
                    panOffset = clampMapPan(
                        panOffset,
                        Size(canvasIntSize.width.toFloat(), canvasIntSize.height.toFloat()),
                        nextZoom
                    )
                },
                onResetZoom = {
                    zoomLevel = 1f
                    panOffset = Offset.Zero
                },
                onEnlarge = { isEnlarged = true }
            )
        } else {
            // Google Maps Selection Mode Card (Direct Auto GPS Sync without manual picking)
            Surface(
                color = Blue50,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Blue700.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Google Maps • Auto Sinkron GPS",
                            style = MaterialTheme.typography.labelLarge,
                            color = Blue700
                        )
                        if (gpsLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Blue700)
                        } else {
                            Surface(color = Color.White, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "GPS Langsung",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Forest800,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Lokasi otomatis disinkronkan langsung dengan GPS perangkat tanpa perlu memilih kota manual.",
                        fontSize = 11.sp,
                        color = Forest950
                    )
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Botanical200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Titik Tersinkron ($pinLabel):",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Forest700
                            )
                            Text(
                                text = resolvedPreviewAddress,
                                fontSize = 11.sp,
                                color = Forest950,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { requestOrRunGpsSync() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Blue700),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Blue700, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sinkron GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Blue700)
                        }
                        Button(
                            onClick = { openExternalUrl(context, "https://www.google.com/maps/search/?api=1&query=$lat,$lng") },
                            colors = ButtonDefaults.buttonColors(containerColor = Blue700),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Buka Google Maps", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // GPS Device Button + Live Coordinate Readout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .border(1.dp, Botanical200, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null, tint = Forest700, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lng)}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Forest950
                )
            }

            OutlinedButton(
                onClick = { requestOrRunGpsSync() },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Forest700),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("gps_sync_button")
            ) {
                if (gpsLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Forest800)
                } else {
                    Icon(Icons.Default.GpsFixed, contentDescription = null, tint = Forest800, modifier = Modifier.size(15.dp))
                }
                Spacer(Modifier.width(5.dp))
                Text("GPS Perangkat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest800)
            }
        }

        // Explicit "Jadikan Sebagai Alamat" action button
        Button(
            onClick = { confirmAsAddress() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (addressConfirmedBadge) Forest700 else Forest800
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("confirm_map_address_button")
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (addressConfirmedBadge) {
                    "✓ Dijadikan sebagai $pinLabel"
                } else {
                    "Jadikan Sebagai Alamat ($pinLabel)"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        gpsStatusNote?.let { note ->
            Text(
                text = note,
                fontSize = 10.sp,
                color = if (addressConfirmedBadge) Forest700 else Slate500,
                fontWeight = if (addressConfirmedBadge) FontWeight.Bold else FontWeight.Normal
            )
        }
    }

    // Enlarged Fullscreen Map Dialog ("Perbesar Peta")
    if (isEnlarged) {
        Dialog(
            onDismissRequest = { isEnlarged = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Botanical200),
                shadowElevation = 16.dp
            ) {
                var fullCanvasSize by remember { mutableStateOf(IntSize.Zero) }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Peta Indonesia Interaktif • $pinLabel", style = MaterialTheme.typography.titleMedium, color = Forest950)
                            Text(
                                text = "Cubitan/tombol +/- untuk perbesar • Ketuk untuk pindah pin",
                                fontSize = 11.sp,
                                color = Slate500
                            )
                        }
                        IconButton(onClick = { isEnlarged = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup peta besar")
                        }
                    }

                    ZoomableIndonesiaMapBox(
                        lat = lat,
                        lng = lng,
                        pinLabel = pinLabel,
                        zoomLevel = zoomLevel,
                        panOffset = panOffset,
                        pulse = pulse,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        onSizeChanged = { fullCanvasSize = it },
                        onTapLatLng = { nLat, nLng ->
                            gpsStatusNote = null
                            applyCoordinateSelection(nLat, nLng)
                        },
                        onTransform = { zoomChange, panChange, sizeF ->
                            val nextZoom = (zoomLevel * zoomChange).coerceIn(1f, 5f)
                            zoomLevel = nextZoom
                            panOffset = clampMapPan(panOffset + panChange, sizeF, nextZoom)
                        },
                        onZoomIn = {
                            val nextZoom = (zoomLevel + 0.6f).coerceIn(1f, 5f)
                            zoomLevel = nextZoom
                            if (fullCanvasSize.width > 0 && fullCanvasSize.height > 0) {
                                panOffset = centerPanOnLatLng(
                                    lat.coerceIn(MIN_ID_LAT, MAX_ID_LAT),
                                    lng.coerceIn(MIN_ID_LNG, MAX_ID_LNG),
                                    Size(fullCanvasSize.width.toFloat(), fullCanvasSize.height.toFloat()),
                                    nextZoom
                                )
                            }
                        },
                        onZoomOut = {
                            val nextZoom = (zoomLevel - 0.6f).coerceIn(1f, 5f)
                            zoomLevel = nextZoom
                            panOffset = clampMapPan(
                                panOffset,
                                Size(fullCanvasSize.width.toFloat(), fullCanvasSize.height.toFloat()),
                                nextZoom
                            )
                        },
                        onResetZoom = {
                            zoomLevel = 1f
                            panOffset = Offset.Zero
                        },
                        onEnlarge = null
                    )

                    Surface(
                        color = Botanical50,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Botanical200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Koordinat: ${String.format(Locale.US, "%.5f", lat)}, ${String.format(Locale.US, "%.5f", lng)} • Zoom ${String.format(Locale.US, "%.1fx", zoomLevel)}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Forest800
                            )
                            Text(resolvedPreviewAddress, fontSize = 11.sp, color = Forest950, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { requestOrRunGpsSync() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Forest700),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.GpsFixed, contentDescription = null, tint = Forest800, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("GPS Perangkat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest800)
                        }
                        Button(
                            onClick = {
                                confirmAsAddress()
                                isEnlarged = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Jadikan Sebagai Alamat", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomableIndonesiaMapBox(
    lat: Double,
    lng: Double,
    pinLabel: String,
    zoomLevel: Float,
    panOffset: Offset,
    pulse: Float,
    modifier: Modifier = Modifier,
    onSizeChanged: (IntSize) -> Unit,
    onTapLatLng: (Double, Double) -> Unit,
    onTransform: (zoomChange: Float, panChange: Offset, sizeF: Size) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    onEnlarge: (() -> Unit)?
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clipToBounds()
            .border(1.dp, Botanical300, RoundedCornerShape(16.dp))
            .background(Color(0xFFD5ECF8))
            .onSizeChanged(onSizeChanged)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(zoomLevel, panOffset) {
                    detectTapGestures { offset ->
                        val (newLat, newLng) = indonesiaOffsetToLatLng(
                            offset = offset,
                            size = Size(size.width.toFloat(), size.height.toFloat()),
                            zoom = zoomLevel,
                            pan = panOffset
                        )
                        onTapLatLng(newLat, newLng)
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        onTransform(zoom, pan, Size(size.width.toFloat(), size.height.toFloat()))
                    }
                }
        ) {
            drawAllIndonesiaArchipelago(size, zoomLevel, panOffset)

            NusaMartConstants.INDONESIA_REGIONS.forEach { region ->
                val p = indonesiaLatLngToOffset(region.lat, region.lng, size, zoomLevel, panOffset)
                drawCircle(color = Forest900.copy(alpha = 0.5f), radius = (2.8f * (1f + (zoomLevel - 1f) * 0.18f)).dp.toPx(), center = p)
            }

            val pinPos = indonesiaLatLngToOffset(lat, lng, size, zoomLevel, panOffset)
            drawCircle(color = Forest500.copy(alpha = 0.28f), radius = pulse.dp.toPx(), center = pinPos)
            drawCircle(color = Color.White, radius = 9.dp.toPx(), center = pinPos)
            drawCircle(color = Rose600, radius = 6.dp.toPx(), center = pinPos)
            drawCircle(
                color = Forest950,
                radius = 9.dp.toPx(),
                center = pinPos,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        // Top-left label
        Surface(
            color = Forest950.copy(alpha = 0.82f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Amber400, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Peta Indonesia (${String.format(Locale.US, "%.1fx", zoomLevel)}) • $pinLabel",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Top-right Enlarge ("Perbesar") button
        if (onEnlarge != null) {
            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clickable(onClick = onEnlarge)
                    .testTag("enlarge_map_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Fullscreen, contentDescription = "Perbesar Peta", tint = Forest800, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Perbesar", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Forest800)
                }
            }
        }

        // Bottom-left Zoom Controls (+ / - / 1x)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = CircleShape,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(30.dp)
                    .clickable(onClick = onZoomIn)
                    .testTag("map_zoom_in_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Perbesar Zoom Peta", tint = Forest900, modifier = Modifier.size(16.dp))
                }
            }
            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = CircleShape,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(30.dp)
                    .clickable(onClick = onZoomOut)
                    .testTag("map_zoom_out_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Remove, contentDescription = "Perkecil Zoom Peta", tint = Forest900, modifier = Modifier.size(16.dp))
                }
            }
            if (zoomLevel > 1.05f) {
                Surface(
                    color = Forest800,
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .height(30.dp)
                        .clickable(onClick = onResetZoom)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 7.dp)) {
                        Text("1x", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Shortcut Google Maps button in corner
        Surface(
            color = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(10.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            TextButton(
                onClick = { openExternalUrl(context, "https://www.google.com/maps?q=$lat,$lng") },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text("Google Maps", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Forest800)
                Spacer(Modifier.width(3.dp))
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Buka di Google Maps", tint = Forest800, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Composable
fun InteractivePinpointMap(
    lat: Double,
    lng: Double,
    pinLabel: String,
    height: Dp = 175.dp,
    onLocationChanged: (Double, Double) -> Unit
) {
    IndonesiaInteractiveMap(
        lat = lat,
        lng = lng,
        pinLabel = pinLabel,
        height = height,
        onLocationSelected = { newLat, newLng, _ ->
            onLocationChanged(newLat, newLng)
        }
    )
}

@Composable
fun LiveRouteTrackingMap(
    storeName: String,
    storeLat: Double,
    storeLng: Double,
    buyerAddress: String,
    buyerLat: Double,
    buyerLng: Double,
    orderStatus: String,
    distanceKm: Double,
    courierLabel: String,
    height: Dp = 185.dp,
    mapProvider: MapProviderChoice = MapProviderChoice.APP_MAP,
    onMapProviderChange: ((MapProviderChoice) -> Unit)? = null
) {
    val context = LocalContext.current
    var zoomLevel by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isEnlarged by remember { mutableStateOf(false) }

    val progress = when (orderStatus) {
        "Selesai" -> 1.0f
        "Dalam Pengiriman" -> 0.58f
        "Diproses Penjual" -> 0.22f
        else -> 0.08f
    }

    val pulse by rememberInfiniteTransition(label = "courierPulse").animateFloat(
        initialValue = 9f,
        targetValue = 17f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "courierRing"
    )

    val latSpan = abs(storeLat - buyerLat)
    val lngSpan = abs(storeLng - buyerLng)
    val isInterRegion = latSpan > 1.8 || lngSpan > 1.8

    val padLat = max(0.025, latSpan * 0.45)
    val padLng = max(0.035, lngSpan * 0.45)
    val minLat = if (isInterRegion) MIN_ID_LAT else minOf(storeLat, buyerLat) - padLat
    val maxLat = if (isInterRegion) MAX_ID_LAT else maxOf(storeLat, buyerLat) + padLat
    val minLng = if (isInterRegion) MIN_ID_LNG else minOf(storeLng, buyerLng) - padLng
    val maxLng = if (isInterRegion) MAX_ID_LNG else maxOf(storeLng, buyerLng) + padLng

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onMapProviderChange != null) {
            MapProviderSelectorBar(
                selected = mapProvider,
                onSelect = onMapProviderChange
            )
        }

        if (mapProvider == MapProviderChoice.APP_MAP) {
            RouteMapCanvasBox(
                storeName = storeName,
                storeLat = storeLat,
                storeLng = storeLng,
                buyerLat = buyerLat,
                buyerLng = buyerLng,
                minLat = minLat,
                maxLat = maxLat,
                minLng = minLng,
                maxLng = maxLng,
                isInterRegion = isInterRegion,
                progress = progress,
                pulse = pulse,
                distanceKm = distanceKm,
                courierLabel = courierLabel,
                zoomLevel = zoomLevel,
                panOffset = panOffset,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height),
                onTransform = { zc, pc, sizeF ->
                    val nz = (zoomLevel * zc).coerceIn(1f, 5f)
                    zoomLevel = nz
                    panOffset = clampMapPan(panOffset + pc, sizeF, nz)
                },
                onZoomIn = { zoomLevel = (zoomLevel + 0.6f).coerceIn(1f, 5f) },
                onZoomOut = {
                    zoomLevel = (zoomLevel - 0.6f).coerceIn(1f, 5f)
                    if (zoomLevel <= 1.05f) panOffset = Offset.Zero
                },
                onEnlarge = { isEnlarged = true }
            )
        } else {
            Surface(
                color = Blue50,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Blue700.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Navigasi Google Maps ($distanceKm km)", style = MaterialTheme.typography.labelLarge, color = Blue700)
                    Text("Rute langsung GPS dari $storeName menuju $buyerAddress", fontSize = 11.sp, color = Forest950)
                    Button(
                        onClick = {
                            val url = "https://www.google.com/maps/dir/?api=1&origin=$storeLat,$storeLng&destination=$buyerLat,$buyerLng"
                            openExternalUrl(context, url)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Blue700),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Buka Rute GPS di Google Maps", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (isEnlarged) {
        Dialog(
            onDismissRequest = { isEnlarged = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Botanical200)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Peta Rute Pengantaran ($distanceKm km)", style = MaterialTheme.typography.titleMedium, color = Forest950)
                            Text("$storeName → $buyerAddress", fontSize = 11.sp, color = Slate500, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { isEnlarged = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup peta rute")
                        }
                    }

                    RouteMapCanvasBox(
                        storeName = storeName,
                        storeLat = storeLat,
                        storeLng = storeLng,
                        buyerLat = buyerLat,
                        buyerLng = buyerLng,
                        minLat = minLat,
                        maxLat = maxLat,
                        minLng = minLng,
                        maxLng = maxLng,
                        isInterRegion = isInterRegion,
                        progress = progress,
                        pulse = pulse,
                        distanceKm = distanceKm,
                        courierLabel = courierLabel,
                        zoomLevel = zoomLevel,
                        panOffset = panOffset,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        onTransform = { zc, pc, sizeF ->
                            val nz = (zoomLevel * zc).coerceIn(1f, 5f)
                            zoomLevel = nz
                            panOffset = clampMapPan(panOffset + pc, sizeF, nz)
                        },
                        onZoomIn = { zoomLevel = (zoomLevel + 0.6f).coerceIn(1f, 5f) },
                        onZoomOut = {
                            zoomLevel = (zoomLevel - 0.6f).coerceIn(1f, 5f)
                            if (zoomLevel <= 1.05f) panOffset = Offset.Zero
                        },
                        onEnlarge = null
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteMapCanvasBox(
    storeName: String,
    storeLat: Double,
    storeLng: Double,
    buyerLat: Double,
    buyerLng: Double,
    minLat: Double,
    maxLat: Double,
    minLng: Double,
    maxLng: Double,
    isInterRegion: Boolean,
    progress: Float,
    pulse: Float,
    distanceKm: Double,
    courierLabel: String,
    zoomLevel: Float,
    panOffset: Offset,
    modifier: Modifier = Modifier,
    onTransform: (zoomChange: Float, panChange: Offset, sizeF: Size) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onEnlarge: (() -> Unit)?
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clipToBounds()
            .border(1.dp, Botanical300, RoundedCornerShape(16.dp))
            .background(Color(0xFFD5ECF8))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        onTransform(zoom, pan, Size(size.width.toFloat(), size.height.toFloat()))
                    }
                }
        ) {
            if (isInterRegion) {
                drawAllIndonesiaArchipelago(size, zoomLevel, panOffset)
            } else {
                drawLocalDistrictBackdrop(size)
            }

            val storePos = boundedLatLngToOffset(storeLat, storeLng, minLat, maxLat, minLng, maxLng, size, zoomLevel, panOffset)
            val buyerPos = boundedLatLngToOffset(buyerLat, buyerLng, minLat, maxLat, minLng, maxLng, size, zoomLevel, panOffset)
            val courierPos = Offset(
                x = storePos.x + (buyerPos.x - storePos.x) * progress,
                y = storePos.y + (buyerPos.y - storePos.y) * progress
            )

            drawLine(
                color = Forest700,
                start = storePos,
                end = buyerPos,
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
            )
            drawLine(
                color = Forest500,
                start = storePos,
                end = courierPos,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            drawCircle(color = Color.White, radius = 9.dp.toPx(), center = storePos)
            drawCircle(color = Forest800, radius = 6.dp.toPx(), center = storePos)

            drawCircle(color = Color.White, radius = 9.dp.toPx(), center = buyerPos)
            drawCircle(color = Rose600, radius = 6.dp.toPx(), center = buyerPos)

            drawCircle(color = Amber400.copy(alpha = 0.35f), radius = pulse.dp.toPx(), center = courierPos)
            drawCircle(color = Color.White, radius = 10.dp.toPx(), center = courierPos)
            drawCircle(color = Forest700, radius = 7.dp.toPx(), center = courierPos)
            drawCircle(
                color = Amber400,
                radius = 10.dp.toPx(),
                center = courierPos,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Surface(
            color = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text(
                    text = "Peta Aplikasi • $distanceKm km (${String.format(Locale.US, "%.1fx", zoomLevel)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = Forest950
                )
                Text(
                    text = "Toko: ${storeName.take(18)} → Tujuan",
                    fontSize = 10.sp,
                    color = Forest700
                )
                Text(
                    text = "Kurir: $courierLabel",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Forest800
                )
            }
        }

        if (onEnlarge != null) {
            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clickable(onClick = onEnlarge)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Fullscreen, contentDescription = "Perbesar Rute", tint = Forest800, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Perbesar", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Forest800)
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = CircleShape,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(28.dp)
                    .clickable(onClick = onZoomIn)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = Forest900, modifier = Modifier.size(15.dp))
                }
            }
            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = CircleShape,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(28.dp)
                    .clickable(onClick = onZoomOut)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = Forest900, modifier = Modifier.size(15.dp))
                }
            }
        }

        Surface(
            color = Forest800,
            shape = RoundedCornerShape(10.dp),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            TextButton(
                onClick = {
                    val url = "https://www.google.com/maps/dir/?api=1&origin=$storeLat,$storeLng&destination=$buyerLat,$buyerLng"
                    openExternalUrl(context, url)
                },
                modifier = Modifier.height(30.dp)
            ) {
                Text("Google Maps", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Buka rute di Google Maps",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawAllIndonesiaArchipelago(
    size: Size,
    zoom: Float = 1f,
    pan: Offset = Offset.Zero
) {
    drawRect(color = Color(0xFFCDE9F7), topLeft = Offset.Zero, size = size)
    val gridColor = Color.White.copy(alpha = 0.45f)
    for (i in 1..6) {
        val x = size.width * (i / 7f)
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
    }
    for (j in 1..3) {
        val y = size.height * (j / 4f)
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
    }

    val landFill = Color(0xFF74B88A)
    val landStroke = Forest800.copy(alpha = 0.65f)

    fun drawIsland(coords: List<Pair<Double, Double>>) {
        if (coords.isEmpty()) return
        val path = Path()
        coords.forEachIndexed { idx, (la, ln) ->
            val pt = indonesiaLatLngToOffset(la, ln, size, zoom, pan)
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        path.close()
        drawPath(path = path, color = landFill)
        drawPath(path = path, color = landStroke, style = Stroke(width = 1.4.dp.toPx()))
    }

    // Sumatra
    drawIsland(
        listOf(
            5.6 to 95.3, 4.3 to 98.2, 1.5 to 101.8, -1.6 to 104.5, -5.8 to 105.8,
            -5.9 to 104.5, -2.5 to 101.0, 1.2 to 97.8, 4.5 to 95.5
        )
    )
    // Jawa
    drawIsland(
        listOf(
            -6.0 to 105.8, -6.2 to 108.5, -6.9 to 112.8, -7.8 to 114.4,
            -8.4 to 114.0, -8.1 to 110.2, -7.5 to 106.5, -6.8 to 105.4
        )
    )
    // Bali & Nusa Tenggara chain
    drawIsland(
        listOf(
            -8.2 to 114.6, -8.5 to 118.8, -8.4 to 123.5, -10.2 to 124.2,
            -10.3 to 120.0, -8.9 to 115.2
        )
    )
    // Kalimantan
    drawIsland(
        listOf(
            1.6 to 109.2, 4.2 to 117.6, 1.1 to 118.9, -3.5 to 116.2,
            -3.5 to 111.5, -1.5 to 109.2
        )
    )
    // Sulawesi
    drawIsland(
        listOf(
            1.6 to 124.9, 0.8 to 123.2, -1.8 to 121.8, -4.6 to 122.7,
            -5.6 to 119.5, -3.5 to 119.0, 0.9 to 120.5, 1.4 to 122.8
        )
    )
    // Maluku / Halmahera
    drawIsland(
        listOf(
            2.1 to 127.8, 1.4 to 128.8, -0.5 to 128.4, -0.2 to 127.4
        )
    )
    drawIsland(
        listOf(
            -2.8 to 128.1, -3.8 to 130.6, -4.2 to 128.2, -3.4 to 127.5
        )
    )
    // Papua
    drawIsland(
        listOf(
            -0.8 to 131.0, -2.1 to 136.5, -2.5 to 140.9, -8.4 to 140.9,
            -8.2 to 138.0, -4.6 to 135.2, -2.6 to 132.2
        )
    )
}

private fun DrawScope.drawLocalDistrictBackdrop(size: Size) {
    drawRect(color = Botanical50, topLeft = Offset.Zero, size = size)
    drawRoundRect(
        color = Botanical100,
        topLeft = Offset(size.width * 0.12f, size.height * 0.14f),
        size = Size(size.width * 0.28f, size.height * 0.30f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = Botanical100,
        topLeft = Offset(size.width * 0.58f, size.height * 0.52f),
        size = Size(size.width * 0.30f, size.height * 0.32f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    val gridColor = Botanical200.copy(alpha = 0.5f)
    for (i in 1..4) {
        val x = size.width * (i / 5f)
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
    }
    for (j in 1..3) {
        val y = size.height * (j / 4f)
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
    }
    val roadColor = Color.White
    drawLine(roadColor, Offset(0f, size.height * 0.30f), Offset(size.width, size.height * 0.36f), strokeWidth = 6.dp.toPx())
    drawLine(roadColor, Offset(0f, size.height * 0.70f), Offset(size.width, size.height * 0.64f), strokeWidth = 5.dp.toPx())
    drawLine(roadColor, Offset(size.width * 0.36f, 0f), Offset(size.width * 0.42f, size.height), strokeWidth = 6.dp.toPx())
    drawLine(roadColor, Offset(size.width * 0.72f, 0f), Offset(size.width * 0.68f, size.height), strokeWidth = 5.dp.toPx())
}
