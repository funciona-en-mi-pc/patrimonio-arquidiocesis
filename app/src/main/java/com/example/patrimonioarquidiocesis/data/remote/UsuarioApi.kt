package com.example.patrimonioarquidiocesis.data.remote

import com.example.patrimonioarquidiocesis.model.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Endpoints de UsuarioController (backend). El backend nunca devuelve la contraseña.
interface UsuarioApi {

    // Recibe {"email": "...", "password": "..."}; si está mal responde 401
    @POST("api/usuarios/login")
    suspend fun login(@Body datos: Map<String, String>): Usuario

    // 409 si el correo ya existe, 403 si el rol es ENCARGADO
    @POST("api/usuarios/registro")
    suspend fun registrar(@Body usuario: Usuario): Usuario

    @GET("api/usuarios")
    suspend fun listar(): List<Usuario>

    @GET("api/usuarios/{id}")
    suspend fun obtener(@Path("id") usuarioId: Int): Usuario
}
