package com.RomeroVictor.myapplication1.presentation.feature.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.RomeroVictor.myapplication1.domain.model.District
import com.RomeroVictor.myapplication1.domain.model.GarageDraft
import com.RomeroVictor.myapplication1.domain.model.VehicleType
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.LabeledTextField
import com.RomeroVictor.myapplication1.presentation.components.SelectableTile
import com.RomeroVictor.myapplication1.presentation.components.icon
import java.time.LocalTime

/*
 * Secciones de formulario compartidas por "Publicar cochera" y "Editar cochera".
 * Trabajan sobre GarageDraft (DTO de UI que luego se envía a POST/PUT /parkings).
 */

@Composable
fun FormSectionTitle(icon: ImageVector, title: String, trailing: (@Composable () -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun GarageBasicsSection(draft: GarageDraft, errors: Map<String, String>, onEdit: ((GarageDraft) -> GarageDraft) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LabeledTextField(
            label = "Nombre de la cochera",
            value = draft.name,
            onValueChange = { v -> onEdit { it.copy(name = v) } },
            placeholder = "Ej. Cochera Techada Begonias",
            leadingIcon = Icons.Filled.Garage,
            errorText = errors["name"],
            labelTrailing = { Text("Obligatorio", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline) },
        )
        LabeledTextField(
            label = "Descripción del acceso",
            value = draft.description,
            onValueChange = { v -> onEdit { it.copy(description = v) } },
            placeholder = "Indica referencias, portón, facilidad de giro o seguridad...",
            singleLine = false,
            minLines = 3,
            supportingText = "Describe detalles útiles para conductores de ${draft.district.label} y zonas comerciales.",
            labelTrailing = { Text("Recomendado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline) },
        )
        LabeledTextField(
            label = "Dirección exacta",
            value = draft.address,
            onValueChange = { v -> onEdit { it.copy(address = v) } },
            placeholder = "Ej. Av. Larco 450",
            leadingIcon = Icons.Filled.LocationOn,
            errorText = errors["address"],
        )
        DistrictDropdown(draft.district) { d -> onEdit { it.copy(district = d) } }
    }
}

@Composable
private fun DistrictDropdown(selected: District, onSelect: (District) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text("Distrito", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(selected.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                District.entries.forEach { d ->
                    DropdownMenuItem(text = { Text(d.label) }, onClick = { onSelect(d); expanded = false })
                }
            }
        }
    }
}

@Composable
fun GaragePricingSection(draft: GarageDraft, errors: Map<String, String>, onEdit: ((GarageDraft) -> GarageDraft) -> Unit) {
    AppCard {
        FormSectionTitle(Icons.Filled.Payments, "Tarifas de estacionamiento") {
            Text("Soles (PEN)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LabeledTextField(
                label = "Por hora *",
                value = draft.pricePerHour,
                onValueChange = { v -> onEdit { it.copy(pricePerHour = v.filter { c -> c.isDigit() || c == '.' }) } },
                prefix = "S/",
                suffix = "/h",
                keyboardType = KeyboardType.Decimal,
                errorText = errors["price"],
                modifier = Modifier.weight(1f),
            )
            LabeledTextField(
                label = "Por día (Opcional)",
                value = draft.pricePerDay,
                onValueChange = { v -> onEdit { it.copy(pricePerDay = v.filter { c -> c.isDigit() || c == '.' }) } },
                prefix = "S/",
                suffix = "/24h",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text("La tarifa por día aplica como tarifa plana continua de 24 horas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun GarageScheduleSection(draft: GarageDraft, onEdit: ((GarageDraft) -> GarageDraft) -> Unit, error: String? = null) {
    AppCard {
        FormSectionTitle(Icons.Filled.Schedule, "Horario de atención") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = draft.is24Hours,
                    onCheckedChange = { v -> onEdit { it.copy(is24Hours = v) } },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primaryContainer),
                )
                Text("24 Horas", style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.alpha(if (draft.is24Hours) 0.4f else 1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TimeField("Apertura (Desde)", draft.openTime, Icons.Filled.WbSunny, enabled = !draft.is24Hours, modifier = Modifier.weight(1f)) { t ->
                onEdit { it.copy(openTime = t) }
            }
            TimeField("Cierre (Hasta)", draft.closeTime, Icons.Filled.Bedtime, enabled = !draft.is24Hours, modifier = Modifier.weight(1f)) { t ->
                onEdit { it.copy(closeTime = t) }
            }
        }
        if (error != null) {
            Spacer(Modifier.height(6.dp))
            Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeField(label: String, value: String, icon: ImageVector, enabled: Boolean, modifier: Modifier, onChange: (String) -> Unit) {
    var show by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .clickable(enabled = enabled) { show = true }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
    if (show) {
        val initial = runCatching { LocalTime.parse(value) }.getOrDefault(LocalTime.of(7, 0))
        val state = rememberTimePickerState(initial.hour, initial.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { show = false },
            title = { Text(label) },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    onChange(String.format(java.util.Locale.US, "%02d:%02d", state.hour, state.minute))
                    show = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
fun GarageSpotsSection(draft: GarageDraft, onEdit: ((GarageDraft) -> GarageDraft) -> Unit) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Espacios disponibles", style = MaterialTheme.typography.titleSmall)
                Text("Lugares en simultáneo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalIconButton(onClick = { onEdit { it.copy(spots = (it.spots - 1).coerceAtLeast(1)) } }) {
                Icon(Icons.Filled.Remove, "Disminuir espacios")
            }
            Text(
                "${draft.spots}",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            FilledTonalIconButton(onClick = { onEdit { it.copy(spots = (it.spots + 1).coerceAtMost(50)) } }) {
                Icon(Icons.Filled.Add, "Aumentar espacios")
            }
        }
    }
}

@Composable
fun GarageVehiclesSection(draft: GarageDraft, errors: Map<String, String>, onEdit: ((GarageDraft) -> GarageDraft) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Vehículos admitidos", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(
                "${draft.vehicleTypes.size} seleccionados",
                style = MaterialTheme.typography.labelMedium,
                color = if (errors.containsKey("vehicles")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            errors["vehicles"] ?: "Filtra automáticamente a usuarios según las dimensiones de tu rampa y techo.",
            style = MaterialTheme.typography.bodySmall,
            color = if (errors.containsKey("vehicles")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        VehicleType.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                row.forEach { t ->
                    SelectableTile(t.label, t.icon, t in draft.vehicleTypes, onClick = {
                        onEdit { it.copy(vehicleTypes = if (t in it.vehicleTypes) it.vehicleTypes - t else it.vehicleTypes + t) }
                    }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
