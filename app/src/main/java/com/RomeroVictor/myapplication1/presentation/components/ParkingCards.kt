package com.RomeroVictor.myapplication1.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.presentation.theme.Success
import com.RomeroVictor.myapplication1.presentation.util.Fmt

@Composable
fun PriceText(price: Double, unit: String = "/hora", modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.End) {
        Text(Fmt.money(price), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Tarjeta horizontal de "Espacios destacados" (Inicio del Conductor). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeaturedParkingCard(parking: Parking, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier = modifier, onClick = onClick, contentPadding = 12.dp) {
        Row {
            ParkingImage(
                url = parking.coverImage,
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(12.dp)),
                contentDescription = parking.name,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row {
                    Column(Modifier.weight(1f)) {
                        Eyebrow(parking.district.label)
                        Text(parking.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    PriceText(parking.pricePerHour)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Navigation, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${Fmt.distance(parking.distanceMeters)} • ${parking.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    parking.amenities.take(2).forEach { FeatureTag(it.label, it.icon) }
                }
            }
        }
        AppDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Apto para:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            FlowRow(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                parking.vehicleTypes.forEach { VehicleTag(it) }
            }
        }
        Spacer(Modifier.height(10.dp))
        TonalButton(
            "Ver detalles",
            onClick = onClick,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            height = 40.dp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Tarjeta vertical con foto (Buscar Cocheras / Resultados de Búsqueda). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParkingListCard(
    parking: Parking,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    primaryCta: Boolean = false,
) {
    AppCard(modifier = modifier, onClick = onClick, contentPadding = 0.dp) {
        ParkingImage(
            url = parking.coverImage,
            contentDescription = parking.name,
            modifier = Modifier.fillMaxWidth().height(150.dp),
        ) {
            Row(
                Modifier.align(Alignment.TopStart).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (parking.availableSpots > 0) ImageBadge("Disponible ahora", dotColor = Success)
                else ImageBadge("Sin cupos", dotColor = MaterialTheme.colorScheme.error)
                if (parking.is24Hours) ImageBadge("24 Horas", icon = Icons.Filled.AllInclusive)
            }
            Row(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                ImageBadge("${parking.rating} (${parking.reviewsCount})", icon = Icons.Filled.Star, dark = true)
            }
            if (parking.distanceMeters != null) {
                ImageBadge(
                    Fmt.distance(parking.distanceMeters),
                    icon = Icons.Filled.Navigation,
                    dark = true,
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                )
            }
        }
        Column(Modifier.padding(16.dp)) {
            Row {
                Column(Modifier.weight(1f)) {
                    Text(parking.name, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            "${parking.address}, ${parking.district.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                PriceText(parking.pricePerHour, unit = "por hora")
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InlineInfo(if (parking.is24Hours) Icons.Filled.AllInclusive else Icons.Filled.Schedule, parking.scheduleLabel)
                parking.maxHeightMeters?.let { InlineInfo(Icons.Filled.Height, "Máx. ${Fmt.plainMoney(it)} m") }
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                parking.vehicleTypes.forEach { VehicleTag(it) }
                parking.amenities.take(2).forEach { FeatureTag(it.label, it.icon) }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (primaryCta) {
                    PrimaryButton(
                        "Ver detalles y reservar",
                        onClick = onClick,
                        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    TonalButton(
                        "Ver detalles",
                        onClick = onClick,
                        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                        modifier = Modifier.weight(1f),
                        height = 48.dp,
                    )
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalIconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    Icon(
                        if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Guardar cochera",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
fun InlineInfo(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
