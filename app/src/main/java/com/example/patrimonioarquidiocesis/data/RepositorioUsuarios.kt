package com.example.patrimonioarquidiocesis.data

import com.example.patrimonioarquidiocesis.dao.ConfiguracionDao
import com.example.patrimonioarquidiocesis.dao.UsuarioDao
import com.example.patrimonioarquidiocesis.data.remote.Backend
import com.example.patrimonioarquidiocesis.data.remote.RetrofitClient
import com.example.patrimonioarquidiocesis.model.Constantes
import com.example.patrimonioarquidiocesis.model.Usuario
import retrofit2.HttpException
import java.io.IOException

class RepositorioUsuarios(
    private val usuarioDao: UsuarioDao,
    configuracionDao: ConfiguracionDao
) {
    private val configuracion = RepositorioConfiguracion(configuracionDao)
    private val api = RetrofitClient.usuarioApi

    // null si el correo no existe o la clave está mal; si es correcto guarda la sesión
    suspend fun iniciarSesion(email: String, password: String): Usuario? {
        val emailLimpio = email.trim().lowercase()

        // 1) Backend: si responde, manda él
        if (!Backend.estaCaido()) {
            try {
                val remoto = api.login(mapOf("email" to emailLimpio, "password" to password))
                // El backend no devuelve la clave: se guarda la escrita para poder entrar sin conexión
                val usuario = remoto.copy(password = password)
                usuarioDao.insertar(usuario)
                configuracion.guardarSesion(usuario.usuarioId)
                return usuario
            } catch (e: HttpException) {
                return null   // 401: correo o clave incorrectos
            } catch (e: IOException) {
                Backend.marcarCaido()
            }
        }

        // 2) Sin conexión: se revisa la copia local en Room
        val usuario = usuarioDao.buscarPorEmail(emailLimpio)
        if (usuario == null || usuario.password != password) return null
        configuracion.guardarSesion(usuario.usuarioId)
        return usuario
    }

    suspend fun usuarioActual(): Usuario? {
        val id = configuracion.leerSesion() ?: return null
        return usuarioDao.buscarPorId(id)
    }

    // Primero Room; si no está (por ejemplo, un colegio registrado en otro celular), se pide al backend
    suspend fun obtenerUsuario(usuarioId: Int): Usuario? {
        return usuarioDao.buscarPorId(usuarioId)
            ?: Backend.intentar { api.obtener(usuarioId) }?.copy(password = "")
    }

    suspend fun cerrarSesion() {
        configuracion.borrarSesion()
    }

    // null si el correo ya existe o el rol es ENCARGADO
    suspend fun registrarUsuario(nombre: String, email: String, password: String, rol: String, institucion: String): Usuario? {
        val emailLimpio = email.trim().lowercase()
        if (rol == Constantes.ROL_ENCARGADO) return null
        val nuevo = Usuario(nombre = nombre.trim(), email = emailLimpio, password = password, rol = rol, institucion = institucion)

        // 1) Backend: crea la cuenta y devuelve su id
        if (!Backend.estaCaido()) {
            try {
                val usuario = api.registrar(nuevo).copy(password = password)
                usuarioDao.insertar(usuario)
                configuracion.guardarSesion(usuario.usuarioId)
                return usuario
            } catch (e: HttpException) {
                return null   // 409: el correo ya existe
            } catch (e: IOException) {
                Backend.marcarCaido()
            }
        }

        // 2) Sin conexión: solo en Room
        // shortcut: la cuenta creada sin conexión no se sube después al backend; se registra con el backend encendido
        if (usuarioDao.buscarPorEmail(emailLimpio) != null) return null
        val id = usuarioDao.insertar(nuevo).toInt()
        configuracion.guardarSesion(id)
        return nuevo.copy(usuarioId = id)
    }
}
