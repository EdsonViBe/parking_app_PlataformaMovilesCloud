package com.RomeroVictor.myapplication1.data.remote

import com.RomeroVictor.myapplication1.BuildConfig
import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.data.remote.dto.ApiErrorDto
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Guarda el JWT de la sesión actual. TODO: persistir en DataStore cifrado. */
class TokenStore {
    @Volatile var accessToken: String? = null
}

/** Construye Retrofit/OkHttp para el API Gateway configurado en BuildConfig.API_BASE_URL. */
object NetworkModule {
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    fun createApi(tokenStore: TokenStore, baseUrl: String = BuildConfig.API_BASE_URL): ParkingApiService {
        val auth = Interceptor { chain ->
            val token = tokenStore.accessToken
            val request = chain.request().newBuilder().apply {
                header("Accept", "application/json")
                if (token != null) header("Authorization", "Bearer $token")
            }.build()
            chain.proceed(request)
        }
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(auth)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ParkingApiService::class.java)
    }
}

/** Ejecuta una llamada al API y traduce excepciones HTTP/red a [AppResult] / [AppError]. */
suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: HttpException) {
    val message = runCatching {
        e.response()?.errorBody()?.string()?.let { NetworkModule.json.decodeFromString(ApiErrorDto.serializer(), it).message }
    }.getOrNull()
    AppResult.Failure(
        when (e.code()) {
            401, 403 -> AppError.Unauthorized(message ?: "Credenciales inválidas o sesión expirada")
            404 -> AppError.NotFound(message ?: "No se encontró el recurso")
            409 -> AppError.Conflict(message ?: "Conflicto con el estado actual")
            400, 422 -> AppError.Validation(message ?: "Datos inválidos")
            else -> AppError.Unknown(message ?: "Error del servidor (${e.code()})")
        }
    )
} catch (e: IOException) {
    AppResult.Failure(AppError.Network())
} catch (e: Exception) {
    AppResult.Failure(AppError.Unknown(e.message ?: "Ocurrió un error inesperado"))
}
