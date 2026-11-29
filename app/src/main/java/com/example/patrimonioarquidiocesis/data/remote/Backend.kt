package com.example.patrimonioarquidiocesis.data.remote

import retrofit2.HttpException
import java.io.IOException

object Backend {

    // Si el backend no responde, no se vuelve a intentar hasta esta hora (la app sigue con Room)
    private var caidoHasta = 0L

    // Ejecuta la llamada al backend; devuelve null si está apagado o responde con error
    suspend fun <T> intentar(llamada: suspend () -> T): T? {
        if (System.currentTimeMillis() < caidoHasta) return null
        return try {
            llamada()
        } catch (e: IOException) {
            caidoHasta = System.currentTimeMillis() + 30_000
            null
        } catch (e: HttpException) {
            null
        }
    }

    // Para login/registro: avisa que no hubo conexión (distinto de "clave incorrecta")
    fun marcarCaido() {
        caidoHasta = System.currentTimeMillis() + 30_000
    }

    fun estaCaido(): Boolean = System.currentTimeMillis() < caidoHasta
}
