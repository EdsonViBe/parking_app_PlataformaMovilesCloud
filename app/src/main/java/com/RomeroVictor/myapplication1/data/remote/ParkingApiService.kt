package com.RomeroVictor.myapplication1.data.remote

import com.RomeroVictor.myapplication1.data.remote.dto.AuthResponseDto
import com.RomeroVictor.myapplication1.data.remote.dto.CancelReservationRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.CreateReservationRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.GarageRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.LoginRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.ParkingDto
import com.RomeroVictor.myapplication1.data.remote.dto.RegisterRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.ReservationDto
import com.RomeroVictor.myapplication1.data.remote.dto.UpdateProfileRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.UpdateRoleRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.UpdateStatusRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.UserDto
import com.RomeroVictor.myapplication1.data.remote.dto.VehicleDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato REST con el API Gateway de AWS. Cada función = un recurso/método del API
 * (normalmente una Lambda). Las rutas autenticadas reciben "Authorization: Bearer <token>"
 * automáticamente desde AuthInterceptor (ver NetworkModule).
 *
 * Tablas DynamoDB sugeridas: Users, Parkings, Reservations, Favorites.
 */
interface ParkingApiService {

    // ---------------- Auth ----------------
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @POST("auth/logout")
    suspend fun logout()

    // ---------------- Usuario ----------------
    @GET("users/me")
    suspend fun me(): UserDto

    @PUT("users/me")
    suspend fun updateProfile(@Body body: UpdateProfileRequestDto): UserDto

    @PATCH("users/me")
    suspend fun updateRole(@Body body: UpdateRoleRequestDto): UserDto

    @PUT("users/me/vehicle")
    suspend fun updateVehicle(@Body body: VehicleDto): UserDto

    @GET("users/me/favorites")
    suspend fun favorites(): List<String>

    @POST("users/me/favorites/{id}")
    suspend fun addFavorite(@Path("id") parkingId: String)

    @DELETE("users/me/favorites/{id}")
    suspend fun removeFavorite(@Path("id") parkingId: String)

    // ---------------- Cocheras (conductor) ----------------
    @GET("parkings/featured")
    suspend fun featuredParkings(): List<ParkingDto>

    @GET("parkings")
    suspend fun searchParkings(
        @Query("q") query: String?,
        @Query("district") districts: List<String>?,
        @Query("maxPrice") maxPrice: Double?,
        @Query("vehicle") vehicles: List<String>?,
        @Query("available") onlyAvailable: Boolean?,
        @Query("roofed") onlyRoofed: Boolean?,
        @Query("security") onlySecurity: Boolean?,
        @Query("remoteAccess") onlyRemoteAccess: Boolean?,
        @Query("open24h") only24Hours: Boolean?,
        @Query("sort") sort: String?,
    ): List<ParkingDto>

    @GET("parkings/{id}")
    suspend fun parking(@Path("id") id: String): ParkingDto

    // ---------------- Cocheras (propietario) ----------------
    @GET("owners/me/parkings")
    suspend fun myParkings(): List<ParkingDto>

    @POST("parkings")
    suspend fun publishParking(@Body body: GarageRequestDto): ParkingDto

    @PUT("parkings/{id}")
    suspend fun updateParking(@Path("id") id: String, @Body body: GarageRequestDto): ParkingDto

    @PATCH("parkings/{id}")
    suspend fun updateParkingStatus(@Path("id") id: String, @Body body: UpdateStatusRequestDto): ParkingDto

    @DELETE("parkings/{id}")
    suspend fun deleteParking(@Path("id") id: String)

    // ---------------- Reservas ----------------
    /** role = "driver" (mis reservas) | "owner" (reservas recibidas). */
    @GET("reservations")
    suspend fun reservations(@Query("role") role: String): List<ReservationDto>

    @GET("reservations/{id}")
    suspend fun reservation(@Path("id") id: String): ReservationDto

    @POST("reservations")
    suspend fun createReservation(@Body body: CreateReservationRequestDto): ReservationDto

    @POST("reservations/{id}/cancel")
    suspend fun cancelReservation(@Path("id") id: String, @Body body: CancelReservationRequestDto): ReservationDto

    @PATCH("reservations/{id}")
    suspend fun updateReservationStatus(@Path("id") id: String, @Body body: UpdateStatusRequestDto): ReservationDto
}
