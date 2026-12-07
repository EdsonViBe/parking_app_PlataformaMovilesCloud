package com.RomeroVictor.myapplication1.presentation.feature.driver

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.Amenity
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.DotsIndicator
import com.RomeroVictor.myapplication1.presentation.components.ErrorState
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.ImageBadge
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.InitialsAvatar
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
import com.RomeroVictor.myapplication1.presentation.components.ParkingImage
import com.RomeroVictor.myapplication1.presentation.components.PrimaryButton
import com.RomeroVictor.myapplication1.presentation.components.SecondaryButton
import com.RomeroVictor.myapplication1.presentation.components.SectionHeader
import com.RomeroVictor.myapplication1.presentation.components.SegmentedTabs
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.components.icon
import com.RomeroVictor.myapplication1.presentation.util.Fmt
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import java.time.LocalTime

/** true si la cochera está abierta en este momento según su horario. */
fun Parking.isOpenNow(now: LocalTime = LocalTime.now()): Boolean {
    if (is24Hours) return true
    val open = runCatching { LocalTime.parse(openTime) }.getOrNull() ?: return true
    val close = runCatching { LocalTime.parse(closeTime) }.getOrNull() ?: return true
    return !now.isBefore(open) && now.isBefore(close)
}

@Composable
private fun ParkingLoader(
    title: String,
    onBack: () -> Unit,
    content: @Composable (Parking, ParkingDetailViewModel, Boolean) -> Unit,
) {
    val vm: ParkingDetailViewModel = viewModel(
        factory = appViewModelFactory { c, h -> ParkingDetailViewModel(h, c.useCases.getParkingDetail, c.useCases.observeFavorites, c.useCases.toggleFavorite) }
    )
    val state by vm.state.collectAsState()
    when (val p = state.parking) {
        LoadState.Loading -> Scaffold(topBar = { AppTopBar(title, onBack) }) { LoadingState(Modifier.padding(it)) }
        is LoadState.Error -> Scaffold(topBar = { AppTopBar(title, onBack) }) { ErrorState(p.message, vm::load, Modifier.padding(it)) }
        is LoadState.Ready -> content(p.data, vm, state.isFavorite)
    }
}

// =============================================================================================
// 5. Detalle de Cochera
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParkingDetailScreen(
    onBack: () -> Unit,
    onOpenGallery: (startOnLocation: Boolean) -> Unit,
    onReserve: () -> Unit,
) {
    val context = LocalContext.current
    ParkingLoader("Detalle de Cochera", onBack) { parking, vm, isFavorite ->
        Scaffold(
            topBar = {
                AppTopBar("Detalle de Cochera", onBack) {
                    IconButton(onClick = {
                        val text = "${parking.name} - ${parking.address}, ${parking.district.label}. ${Fmt.money(parking.pricePerHour)}/h en Parking App"
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Compartir cochera"))
                    }) { Icon(Icons.Filled.Share, "Compartir") }
                    IconButton(onClick = vm::toggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            "Favorito",
                            tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            },
            bottomBar = {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                    Row(Modifier.navigationBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Total estimado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(Fmt.money(parking.pricePerHour), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                                Text(" / h", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        PrimaryButton(
                            text = if (parking.isAvailableNow) "Reservar cochera" else "Sin cupos",
                            onClick = onReserve,
                            icon = Icons.Filled.EventSeat,
                            enabled = parking.isActive,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            },
        ) { padding ->
            Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()),
            ) {
                PhotoCarousel(parking, onClickPhoto = { onOpenGallery(false) })
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Encabezado
                    Column {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            parking.level?.let { StatusPill(it, tone = Tone.Primary, dot = false) }
                            StatusPill("${parking.rating} (${parking.reviewsCount})", tone = Tone.Warning, icon = Icons.Filled.Star)
                            Text("#${parking.id.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, modifier = Modifier.align(Alignment.CenterVertically))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(parking.name, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(4.dp))
                        Row {
                            Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Column {
                                Text("${parking.address}, ${parking.district.label}, Lima", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(Modifier.clickable { onOpenGallery(true) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Ver galería y ubicación en mapa", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    // Precio
                    AppCard(color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f), border = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Costo por permanencia", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(Fmt.money(parking.pricePerHour), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(" / hora", style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    "Tarifa estándar por hora o fracción" + (parking.pricePerDay?.let { " • Día ${Fmt.money(it)}" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconBadge(Icons.Filled.Payments, size = 48.dp)
                        }
                    }
                    // Horario
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Filled.Schedule)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Horario de atención", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    if (parking.isOpenNow()) StatusPill("Abierto ahora", tone = Tone.Success) else StatusPill("Cerrado", tone = Tone.Error)
                                }
                                Text(
                                    if (parking.is24Hours) "Lunes a Domingo: 24 horas" else "Lunes a Domingo: ${parking.openTime} - ${parking.closeTime} hrs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    // Vehículos
                    Column {
                        SectionHeader("Vehículos permitidos")
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            parking.vehicleTypes.forEach { t ->
                                Row(
                                    Modifier.clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(t.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(t.label, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                    // Descripción
                    Column {
                        SectionHeader("Descripción de la cochera")
                        Spacer(Modifier.height(8.dp))
                        AppCard {
                            Text(parking.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (parking.accessInstructions.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                InfoBanner(parking.accessInstructions, icon = Icons.Filled.Info)
                            }
                        }
                    }
                    // Servicios
                    if (parking.amenities.isNotEmpty()) {
                        Column {
                            SectionHeader("Servicios y seguridad incluidos")
                            Spacer(Modifier.height(8.dp))
                            AmenityGrid(parking.amenities.toList())
                        }
                    }
                    // Propietario
                    Column {
                        SectionHeader("Información del propietario")
                        Spacer(Modifier.height(8.dp))
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InitialsAvatar(parking.ownerName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString(""), size = 52.dp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(parking.ownerName, style = MaterialTheme.typography.titleMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.VerifiedUser, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Miembro verificado", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    // Mini mapa
                    Column {
                        SectionHeader("Ubicación aproximada", subtitle = parking.district.label)
                        Spacer(Modifier.height(8.dp))
                        MapPreview(parking, Modifier.clickable { onOpenGallery(true) })
                    }
                    InfoBanner(
                        title = "Estacionamiento seguro",
                        text = "Control vehicular en garita las 24 horas y monitoreo constante. Presenta tu reserva al ingresar.",
                        icon = Icons.Filled.Shield,
                        tone = Tone.Success,
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoCarousel(parking: Parking, onClickPhoto: () -> Unit) {
    val images = parking.imageUrls.ifEmpty { listOf<String?>(null) }
    val pager = rememberPagerState(pageCount = { images.size })
    Box(Modifier.fillMaxWidth().height(240.dp)) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            ParkingImage(images[page], Modifier.fillMaxSize().clickable(onClick = onClickPhoto), contentDescription = parking.name)
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)))))
        Row(Modifier.align(Alignment.TopStart).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (Amenity.ROOFED in parking.amenities) ImageBadge("Techado y Seguro", icon = Icons.Filled.Verified)
            parking.maxHeightMeters?.let { ImageBadge("Máx ${Fmt.plainMoney(it)} m", icon = Icons.Filled.Height) }
        }
        ImageBadge(
            "${pager.currentPage + 1}/${images.size}",
            icon = Icons.Filled.PhotoCamera,
            dark = true,
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
        )
        DotsIndicator(
            count = images.size,
            selected = pager.currentPage,
            activeColor = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        )
    }
}

@Composable
private fun AmenityGrid(amenities: List<Amenity>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        amenities.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { a ->
                    Row(
                        Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconBadge(a.icon, size = 32.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(a.label, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MapPreview(parking: Parking, modifier: Modifier = Modifier, height: Int = 160) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(Color(0xFFDCE9FF), Color(0xFFEFF4FF), Color(0xFFD5F5E3)))),
    ) {
        MapGrid()
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.LocalParking, null, tint = Color.White) }
            Spacer(Modifier.height(4.dp))
            ImageBadge(parking.name.removePrefix("Cochera ").removePrefix("Estacionamiento "))
        }
        ImageBadge(
            "${parking.district.label} • ${Fmt.distance(parking.distanceMeters).ifBlank { "Lima" }}",
            icon = Icons.Filled.MyLocation,
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
        )
    }
}

@Composable
private fun BoxScope.MapGrid() {
    // Calles estilizadas (placeholder hasta integrar Google Maps / Mapbox)
    Column(Modifier.matchParentSize(), verticalArrangement = Arrangement.SpaceEvenly) {
        repeat(4) { Box(Modifier.fillMaxWidth().height(6.dp).background(Color.White.copy(alpha = 0.8f))) }
    }
    Row(Modifier.matchParentSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
        repeat(5) { Box(Modifier.width(6.dp).fillMaxSize().background(Color.White.copy(alpha = 0.6f))) }
    }
}

// =============================================================================================
// 6. Galería y Ubicación
// =============================================================================================

@Composable
fun ParkingGalleryScreen(
    startOnLocation: Boolean,
    onBack: () -> Unit,
    onReserve: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(if (startOnLocation) 1 else 0) }
    ParkingLoader("Galería y Ubicación", onBack) { parking, _, _ ->
        val photos = parking.imageUrls
        Scaffold(
            topBar = { AppTopBar("Galería y Ubicación", onBack) },
            bottomBar = {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                    Row(Modifier.navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SecondaryButton("Volver", onClick = onBack, icon = Icons.AutoMirrored.Filled.ArrowBack, modifier = Modifier.weight(1f))
                        PrimaryButton("Reservar cochera", onClick = onReserve, icon = Icons.Filled.Bookmark, enabled = parking.isActive, modifier = Modifier.weight(1.4f))
                    }
                }
            },
        ) { padding ->
            Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${parking.address}, ${parking.district.label}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(parking.name, tone = Tone.Primary)
                        Text(
                            listOfNotNull(
                                if (Amenity.ROOFED in parking.amenities) "Techado" else null,
                                parking.maxHeightMeters?.let { "${Fmt.plainMoney(it)}m máx." },
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                SegmentedTabs(
                    tabs = listOf("Fotografías (${photos.size})" to Icons.Filled.PhotoLibrary, "Ubicación y Referencias" to Icons.Filled.Map),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                )
                if (tab == 0) {
                    if (photos.isEmpty()) {
                        AppCard {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                IconBadge(Icons.Filled.PhotoLibrary, tone = Tone.Neutral, size = 56.dp, circle = true)
                                Spacer(Modifier.height(10.dp))
                                Text("Sin fotos por ahora", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "El anfitrión aún no ha publicado fotos de esta cochera.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        Text("Fotos de la cochera", style = MaterialTheme.typography.titleMedium)
                        photos.forEachIndexed { i, url ->
                            PhotoCard(url, "${i + 1} de ${photos.size}")
                        }
                    }
                } else {
                    MapPreview(parking, height = 200)
                    AppCard {
                        Row {
                            IconBadge(Icons.Filled.Apartment)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Dirección exacta", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(parking.address, style = MaterialTheme.typography.titleMedium)
                                Text("${parking.district.label}, Lima, Perú", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (parking.references.isNotEmpty()) {
                        SectionHeader("Puntos de referencia", icon = Icons.Filled.Explore)
                        AppCard {
                            parking.references.forEachIndexed { i, ref ->
                                val (title, detail) = ref.split("|").let { it[0] to it.getOrElse(1) { "" } }
                                val icon = listOf(Icons.Filled.DirectionsBus, Icons.Filled.Domain, Icons.AutoMirrored.Filled.AltRoute)[i % 3]
                                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    IconBadge(icon, tone = Tone.Neutral, size = 36.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(title, style = MaterialTheme.typography.titleSmall)
                                        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    SectionHeader("Instrucciones de llegada", icon = Icons.Filled.Info)
                    AppCard {
                        Text(
                            parking.accessInstructions.ifBlank { "El anfitrión compartirá las indicaciones de acceso al confirmar tu reserva." },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(10.dp))
                        InfoBanner(
                            if (parking.is24Hours) "Conserje disponible las 24 horas" else "Conserje disponible de Lunes a Domingo de ${parking.openTime} a ${parking.closeTime}",
                            icon = Icons.Filled.LockClock,
                            tone = Tone.Neutral,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoCard(url: String, counter: String) {
    AppCard(contentPadding = 0.dp) {
        ParkingImage(url, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        Text(
            counter,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.align(Alignment.End).padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
