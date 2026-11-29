package com.example.patrimonioarquidiocesis.data

import com.example.patrimonioarquidiocesis.dao.AsignacionDao
import com.example.patrimonioarquidiocesis.dao.ParadaDao
import com.example.patrimonioarquidiocesis.dao.RutaDao
import com.example.patrimonioarquidiocesis.dao.SalidaDao
import com.example.patrimonioarquidiocesis.data.remote.Backend
import com.example.patrimonioarquidiocesis.data.remote.RetrofitClient
import com.example.patrimonioarquidiocesis.model.AsignacionGuia
import com.example.patrimonioarquidiocesis.model.Constantes
import com.example.patrimonioarquidiocesis.model.ParadaRuta
import com.example.patrimonioarquidiocesis.model.RutaPatrimonial
import com.example.patrimonioarquidiocesis.model.SalidaPedagogica
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

// El backend manda y Room guarda una copia: las pantallas siempre leen Room,
// pero antes se actualiza con lo que tiene el backend (si está encendido).
// shortcut: lo creado sin conexión queda solo en Room y se reemplaza en la próxima sincronización
class RepositorioRutas(
    private val rutaDao: RutaDao,
    private val paradaDao: ParadaDao,
    private val salidaDao: SalidaDao,
    private val asignacionDao: AsignacionDao
) {
    private val api = RetrofitClient.patrimonioApi

    // ---- Rutas ----
    private suspend fun sincronizarRutas() {
        Backend.intentar { api.listarRutas() }?.let { rutaDao.reemplazarTodo(it) }
    }

    fun listarRutasDe(usuarioId: Int): Flow<List<RutaPatrimonial>> = flow {
        sincronizarRutas()
        emitAll(rutaDao.listarDeUsuario(usuarioId))
    }

    suspend fun leerTodasLasRutas(): List<RutaPatrimonial> {
        sincronizarRutas()
        return rutaDao.leerTodas()
    }

    suspend fun crearRuta(usuarioCreadorId: Int, nombre: String): RutaPatrimonial {
        val nueva = RutaPatrimonial(usuarioCreadorId = usuarioCreadorId, nombreRuta = nombre)
        // Si el backend la creó, se guarda con su id; si no, Room le da uno
        val remota = Backend.intentar { api.crearRuta(nueva) }
        if (remota != null) {
            rutaDao.insertar(remota)
            return remota
        }
        val id = rutaDao.insertar(nueva).toInt()
        return nueva.copy(rutaId = id)
    }

    // La ruta que el usuario está armando; si no tiene una, se crea
    suspend fun rutaBorradorDe(usuarioId: Int): RutaPatrimonial {
        sincronizarRutas()   // para no crear un borrador nuevo si ya hay uno en el backend
        return rutaDao.buscarPorEstado(usuarioId, Constantes.RUTA_BORRADOR)
            ?: crearRuta(usuarioId, "Mi ruta patrimonial")
    }

    // La usa la Ficha del templo (botón "Agregar a mi ruta")
    suspend fun agregarTemploARutaBorrador(usuarioId: Int, temploId: Int) {
        val ruta = rutaBorradorDe(usuarioId)
        agregarParada(ruta.rutaId, temploId)
    }

    suspend fun obtenerRuta(rutaId: Int): RutaPatrimonial? {
        Backend.intentar { api.obtenerRuta(rutaId) }?.let { rutaDao.insertar(it) }
        return rutaDao.buscarPorId(rutaId)
    }

    // U: la ruta pasa de BORRADOR a CONFIRMADA y guarda su tiempo total
    suspend fun confirmarRuta(rutaId: Int) {
        // El backend calcula el tiempo con sus paradas; si no responde, se calcula aquí
        val remota = Backend.intentar { api.confirmarRuta(rutaId) }
        if (remota != null) {
            rutaDao.insertar(remota)
            return
        }
        val ruta = rutaDao.buscarPorId(rutaId) ?: return
        val minutos = calcularMinutos(paradaDao.leerDeRuta(rutaId))
        rutaDao.actualizar(ruta.copy(estado = Constantes.RUTA_CONFIRMADA, tiempoEstimadoTotal = minutos.toDouble()))
    }

    // ---- Paradas ----
    private suspend fun sincronizarParadas(rutaId: Int) {
        Backend.intentar { api.paradasDe(rutaId) }?.let { paradaDao.reemplazarDeRuta(rutaId, it) }
    }

    fun paradasDe(rutaId: Int): Flow<List<ParadaRuta>> = flow {
        sincronizarParadas(rutaId)
        emitAll(paradaDao.listarDeRuta(rutaId))
    }

    // Si el templo ya está en la ruta no se repite
    suspend fun agregarParada(rutaId: Int, temploId: Int) {
        sincronizarParadas(rutaId)
        val paradas = paradaDao.leerDeRuta(rutaId)
        if (paradas.any { it.temploId == temploId }) return

        // El backend calcula el orden y el traslado y devuelve la parada con su id
        val remota = Backend.intentar { api.agregarParada(rutaId, mapOf("temploId" to temploId)) }
        if (remota != null) {
            paradaDao.insertar(remota)
            return
        }
        // La primera parada es el punto de partida: no tiene traslado
        val traslado = if (paradas.isEmpty()) 0 else Constantes.MINUTOS_TRASLADO
        val orden = (paradas.maxOfOrNull { it.orden } ?: 0) + 1
        paradaDao.insertar(
            ParadaRuta(rutaId = rutaId, temploId = temploId, orden = orden, tiempoEstimadoTraslado = traslado.toDouble())
        )
    }

    // D: quitar una parada de la ruta
    suspend fun quitarParada(paradaId: Int) {
        Backend.intentar { api.quitarParada(paradaId) }
        paradaDao.eliminar(paradaId)
    }

    // shortcut: tiempos fijos por visita y traslado; en la etapa 3 se pueden calcular con latitud/longitud
    // Cada templo es una visita, y entre dos templos hay un traslado (la primera parada no tiene)
    fun calcularMinutos(paradas: List<ParadaRuta>): Int {
        if (paradas.isEmpty()) return 0
        return paradas.size * Constantes.MINUTOS_VISITA + (paradas.size - 1) * Constantes.MINUTOS_TRASLADO
    }

    // ---- Salida pedagógica ----
    suspend fun crearSalidaPedagogica(colegioId: Int, rutaId: Int, fecha: String, cantidadEstudiantes: Int, observaciones: String) {
        val salida = SalidaPedagogica(
            colegioId = colegioId,
            rutaId = rutaId,
            fechaSalida = fecha,
            cantidadEstudiantes = cantidadEstudiantes,
            observaciones = observaciones
        )
        salidaDao.insertar(Backend.intentar { api.crearSalida(salida) } ?: salida)
    }

    suspend fun leerSalidas(): List<SalidaPedagogica> {
        Backend.intentar { api.listarSalidas() }?.let { salidaDao.reemplazarTodo(it) }
        return salidaDao.leerTodas()
    }

    // ---- Asignaciones del guía ----
    private suspend fun sincronizarAsignaciones() {
        Backend.intentar { api.listarAsignaciones() }?.let { asignacionDao.reemplazarTodo(it) }
    }

    fun asignacionesDe(guiaId: Int): Flow<List<AsignacionGuia>> = flow {
        sincronizarAsignaciones()
        emitAll(asignacionDao.listarDeGuia(guiaId))
    }

    suspend fun asignacionDeRuta(rutaId: Int): AsignacionGuia? {
        sincronizarAsignaciones()
        return asignacionDao.buscarDeRuta(rutaId)
    }

    // U: el guía acepta (CONFIRMADA) o rechaza (RECHAZADA)
    suspend fun responderAsignacion(asignacionId: Int, aceptar: Boolean) {
        val remota = Backend.intentar { api.responderAsignacion(asignacionId, aceptar) }
        if (remota != null) {
            asignacionDao.insertar(remota)
            return
        }
        val estado = if (aceptar) Constantes.ASIGNACION_CONFIRMADA else Constantes.ASIGNACION_RECHAZADA
        asignacionDao.cambiarEstado(asignacionId, estado)
    }
}
