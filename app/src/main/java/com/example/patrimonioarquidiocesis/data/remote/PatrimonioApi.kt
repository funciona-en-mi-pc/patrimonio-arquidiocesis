package com.example.patrimonioarquidiocesis.data.remote

import com.example.patrimonioarquidiocesis.model.AsignacionGuia
import com.example.patrimonioarquidiocesis.model.AvisoNotificacion
import com.example.patrimonioarquidiocesis.model.DisponibilidadHoraria
import com.example.patrimonioarquidiocesis.model.EventoCultural
import com.example.patrimonioarquidiocesis.model.ParadaRuta
import com.example.patrimonioarquidiocesis.model.RutaPatrimonial
import com.example.patrimonioarquidiocesis.model.SalidaPedagogica
import com.example.patrimonioarquidiocesis.model.Templo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Resto de los endpoints del backend. Los nombres de los campos del JSON
// son iguales a los de nuestras data class, así que Gson las llena directo.
interface PatrimonioApi {

    // ---- Templos (TemploController) ----
    @GET("api/templos")
    suspend fun listarTemplos(): List<Templo>

    @GET("api/templos/{id}")
    suspend fun obtenerTemplo(@Path("id") temploId: Int): Templo

    @GET("api/templos/{id}/horarios")
    suspend fun horariosDe(@Path("id") temploId: Int): List<DisponibilidadHoraria>

    // ---- Eventos y avisos (EventoController) ----
    @GET("api/eventos")
    suspend fun listarEventos(): List<EventoCultural>

    @POST("api/eventos")
    suspend fun crearEvento(@Body evento: EventoCultural): EventoCultural

    @GET("api/avisos")
    suspend fun listarAvisos(): List<AvisoNotificacion>

    @POST("api/avisos")
    suspend fun publicarAviso(@Body aviso: AvisoNotificacion): AvisoNotificacion

    // ---- Rutas y paradas (RutaController) ----
    @GET("api/rutas")
    suspend fun listarRutas(@Query("usuarioId") usuarioId: Int? = null): List<RutaPatrimonial>

    @GET("api/rutas/{id}")
    suspend fun obtenerRuta(@Path("id") rutaId: Int): RutaPatrimonial

    @POST("api/rutas")
    suspend fun crearRuta(@Body ruta: RutaPatrimonial): RutaPatrimonial

    @PUT("api/rutas/{id}/confirmar")
    suspend fun confirmarRuta(@Path("id") rutaId: Int): RutaPatrimonial

    @GET("api/rutas/{id}/paradas")
    suspend fun paradasDe(@Path("id") rutaId: Int): List<ParadaRuta>

    // Recibe {"temploId": 3}; el backend calcula el orden y el traslado
    @POST("api/rutas/{id}/paradas")
    suspend fun agregarParada(@Path("id") rutaId: Int, @Body datos: Map<String, Int>): ParadaRuta

    @DELETE("api/rutas/paradas/{paradaId}")
    suspend fun quitarParada(@Path("paradaId") paradaId: Int): Response<Unit>

    // ---- Salidas pedagógicas y asignaciones (SalidaController) ----
    @GET("api/salidas")
    suspend fun listarSalidas(): List<SalidaPedagogica>

    @POST("api/salidas")
    suspend fun crearSalida(@Body salida: SalidaPedagogica): SalidaPedagogica

    @GET("api/asignaciones")
    suspend fun listarAsignaciones(@Query("guiaId") guiaId: Int? = null): List<AsignacionGuia>

    @PUT("api/asignaciones/{id}/responder")
    suspend fun responderAsignacion(@Path("id") asignacionId: Int, @Query("aceptar") aceptar: Boolean): AsignacionGuia
}
