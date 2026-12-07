package com.RomeroVictor.myapplication1.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.RomeroVictor.myapplication1.domain.model.Amenity
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.model.VehicleType

// Mapeo de enums de dominio a iconos / tonos de UI (la capa de dominio no conoce Compose).

val VehicleType.icon: ImageVector
    get() = when (this) {
        VehicleType.SEDAN -> Icons.Filled.DirectionsCar
        VehicleType.SUV -> Icons.Filled.AirportShuttle
        VehicleType.MOTO -> Icons.Filled.TwoWheeler
        VehicleType.PICKUP -> Icons.Filled.LocalShipping
    }

/** Etiqueta corta para chips: "Auto", "SUV", "Moto", "Pickup". */
val VehicleType.shortLabel: String
    get() = when (this) {
        VehicleType.SEDAN -> "Auto"
        VehicleType.SUV -> "SUV"
        VehicleType.MOTO -> "Moto"
        VehicleType.PICKUP -> "Pickup"
    }

val Amenity.icon: ImageVector
    get() = when (this) {
        Amenity.ROOFED -> Icons.Filled.Roofing
        Amenity.CCTV -> Icons.Filled.Videocam
        Amenity.ELECTRIC_GATE -> Icons.Filled.Garage
        Amenity.SECURITY_GUARD -> Icons.Filled.Security
        Amenity.LED_LIGHTING -> Icons.Filled.LightMode
        Amenity.EV_CHARGER -> Icons.Filled.ElectricCar
        Amenity.REMOTE_ACCESS -> Icons.Filled.Key
    }

val ReservationStatus.tone: Tone
    get() = when (this) {
        ReservationStatus.PENDING -> Tone.Warning
        ReservationStatus.CONFIRMED -> Tone.Success
        ReservationStatus.IN_PROGRESS -> Tone.Primary
        ReservationStatus.FINISHED -> Tone.Neutral
        ReservationStatus.CANCELLED -> Tone.Neutral
        ReservationStatus.REJECTED -> Tone.Error
    }

val ReservationStatus.label: String
    get() = when (this) {
        ReservationStatus.PENDING -> "Pendiente"
        ReservationStatus.CONFIRMED -> "Confirmada"
        ReservationStatus.IN_PROGRESS -> "En curso"
        ReservationStatus.FINISHED -> "Finalizada"
        ReservationStatus.CANCELLED -> "Cancelada"
        ReservationStatus.REJECTED -> "Rechazada"
    }

val ReservationStatus.icon: ImageVector
    get() = when (this) {
        ReservationStatus.PENDING -> Icons.Filled.HourglassTop
        ReservationStatus.CONFIRMED -> Icons.Filled.CheckCircle
        ReservationStatus.IN_PROGRESS -> Icons.Filled.Timer
        ReservationStatus.FINISHED -> Icons.Filled.History
        ReservationStatus.CANCELLED -> Icons.Filled.Cancel
        ReservationStatus.REJECTED -> Icons.Filled.Block
    }

@Composable
fun ReservationStatusPill(status: ReservationStatus, modifier: Modifier = Modifier, text: String = status.label) {
    StatusPill(text = text, tone = status.tone, icon = status.icon, modifier = modifier)
}

/**
 * Imagen remota de cochera (S3 / CloudFront en el futuro). Muestra un placeholder con degradado
 * y el icono de parking mientras carga o si la URL falla.
 */
@Composable
fun ParkingImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.secondaryContainer))
        ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.LocalParking,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            modifier = Modifier.size(40.dp),
        )
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        overlay()
    }
}

/** Píldora semitransparente sobre fotos ("Disponible ahora", "Techado", "1/4"...). */
@Composable
fun ImageBadge(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    dark: Boolean = false,
    dotColor: Color? = null,
) {
    val bg = if (dark) Color.Black.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.92f)
    val fg = if (dark) Color.White else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier.clip(CircleShape).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dotColor != null) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
            Spacer(Modifier.width(6.dp))
        }
        if (icon != null) {
            Icon(icon, null, tint = if (dark) Color.White else MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

/** Chip pequeño de vehículo admitido ("Auto", "SUV"...). */
@Composable
fun VehicleTag(type: VehicleType, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(type.icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(type.shortLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Chip pequeño de característica ("Techada", "Cámaras 24/7"...). */
@Composable
fun FeatureTag(text: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
