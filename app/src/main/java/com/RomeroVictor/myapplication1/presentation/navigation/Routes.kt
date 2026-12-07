package com.RomeroVictor.myapplication1.presentation.navigation

import kotlinx.serialization.Serializable

/*
 * Rutas type-safe de Navigation Compose. Los argumentos viajan en la ruta y los ViewModels
 * los leen desde SavedStateHandle (p.ej. handle.get<String>("parkingId")).
 * Comentario = pantalla de Stitch que implementa.
 */

// ---------- Autenticación ----------
@Serializable data object SplashRoute                       // 1. Splash Screen
@Serializable data object WelcomeRoute                      // 2. Bienvenida
@Serializable data object LoginRoute                        // 3. Iniciar Sesión + 6. Validación de Acceso
@Serializable data object RegisterRoute                     // 4. Registrarse
@Serializable data object AccountTypeRoute                  // 5. Seleccionar Tipo de Cuenta

// ---------- Conductor: pestañas ----------
@Serializable data object DriverHomeRoute                   // 1. Inicio del Conductor
@Serializable data object SearchRoute                       // 2. Buscar Cocheras
@Serializable data object MyReservationsRoute               // 4. Mis Reservas

// ---------- Conductor: flujos ----------
@Serializable data object FiltersRoute                      // 4. Filtros de Búsqueda
@Serializable data object SearchResultsRoute                // 3. Resultados de Búsqueda
@Serializable data class ParkingDetailRoute(val parkingId: String)                 // 5. Detalle de Cochera
@Serializable data class ParkingGalleryRoute(val parkingId: String, val startOnLocation: Boolean = false) // 6. Galería y Ubicación
@Serializable data class CreateReservationRoute(val parkingId: String)             // 1. Crear Reserva
@Serializable data class ConfirmReservationRoute(                                   // 2. Confirmar Reserva
    val parkingId: String,
    val epochDay: Long,
    val startMinute: Int,
    val endMinute: Int,
)
@Serializable data class ReservationSuccessRoute(val reservationId: String)       // 3. Reserva Registrada
@Serializable data class ReservationDetailRoute(val reservationId: String)        // 5. Detalle de Reserva
@Serializable data class CancelReservationRoute(val reservationId: String)        // 6. Cancelar Reserva

// ---------- Propietario: pestañas ----------
@Serializable data object OwnerDashboardRoute               // 1. Dashboard del Propietario
@Serializable data object MyGaragesRoute                    // 2. Mis Cocheras
@Serializable data object OwnerReservationsRoute            // 1. Reservas Recibidas

// ---------- Propietario: flujos ----------
@Serializable data object PublishGarageGraph                // Grafo anidado (comparte ViewModel entre pasos)
@Serializable data object PublishStep1Route                 // 3. Publicar Cochera
@Serializable data object PublishStep2Route                 // 4. Características de Cochera
@Serializable data class GarageDetailRoute(val garageId: String)                  // 5. Detalle de mi Cochera
@Serializable data class EditGarageRoute(val garageId: String)                    // 6. Editar Cochera
@Serializable data class DeleteGarageRoute(val garageId: String)                  // 7. Confirmar Eliminación (diálogo)
@Serializable data object PendingRequestsRoute              // 3. Reservas Pendientes
@Serializable data class ReceivedReservationDetailRoute(val reservationId: String) // 2. Detalle de Reserva Recibida
@Serializable data class ManageRequestRoute(val reservationId: String)            // 3/4. Gestionar Solicitud
@Serializable data object ReservationHistoryRoute           // 4/5. Historial de Reservas
@Serializable data object ActivitySummaryRoute              // 6. Resumen de Actividad

// ---------- Perfil (ambos roles) ----------
@Serializable data object ProfileRoute                      // 1. Mi perfil
@Serializable data object EditProfileRoute                  // 2. Editar perfil
@Serializable data object SwitchModeRoute                   // 3. Cambiar modo de usuario
@Serializable data object SettingsRoute                     // 4. Configuración y sesión
@Serializable data object VehicleRoute                      // 5. Mi vehículo
