package com.example.patrimonioarquidiocesis.data

import com.example.patrimonioarquidiocesis.dao.AvisoDao
import com.example.patrimonioarquidiocesis.dao.EventoDao
import com.example.patrimonioarquidiocesis.data.remote.Backend
import com.example.patrimonioarquidiocesis.data.remote.RetrofitClient
import com.example.patrimonioarquidiocesis.model.AvisoNotificacion
import com.example.patrimonioarquidiocesis.model.EventoCultural
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime

// El backend manda y Room guarda una copia: las pantallas siempre leen Room,
// pero antes se actualiza con lo que tiene el backend (si está encendido).
class RepositorioEventos(
    private val eventoDao: EventoDao,
    private val avisoDao: AvisoDao
) {
    private val api = RetrofitClient.patrimonioApi

    // ---- Eventos ----
    private suspend fun sincronizarEventos() {
        Backend.intentar { api.listarEventos() }?.let { eventoDao.reemplazarTodo(it) }
    }

    fun listarEventos(): Flow<List<EventoCultural>> = flow {
        sincronizarEventos()
        emitAll(eventoDao.listar())
    }

    fun eventosDe(temploId: Int): Flow<List<EventoCultural>> = flow {
        sincronizarEventos()
        emitAll(eventoDao.listarDeTemplo(temploId))
    }

    suspend fun crearEvento(temploId: Int, nombre: String, tipo: String, fechaHora: String, descripcion: String) {
        val evento = EventoCultural(
            temploId = temploId,
            nombreEvento = nombre,
            tipoEvento = tipo,
            fechaHora = fechaHora,
            descripcion = descripcion
        )
        // Si el backend lo guardó, se usa su versión (con el id del servidor)
        eventoDao.insertar(Backend.intentar { api.crearEvento(evento) } ?: evento)
    }

    // ---- Avisos ----
    private suspend fun sincronizarAvisos() {
        Backend.intentar { api.listarAvisos() }?.let { avisoDao.reemplazarTodo(it) }
    }

    fun listarAvisos(): Flow<List<AvisoNotificacion>> = flow {
        sincronizarAvisos()
        emitAll(avisoDao.listar())
    }

    fun avisosDe(temploId: Int): Flow<List<AvisoNotificacion>> = flow {
        sincronizarAvisos()
        emitAll(avisoDao.listarDeTemplo(temploId))
    }

    suspend fun publicarAviso(temploId: Int, mensaje: String) {
        val aviso = AvisoNotificacion(
            temploId = temploId,
            tipoAviso = "GENERAL",
            mensaje = mensaje,
            fechaHora = LocalDateTime.now().toString().take(16),
            sincronizado = false
        )
        // El backend pone la fecha y sincronizado = true
        avisoDao.insertar(Backend.intentar { api.publicarAviso(aviso) } ?: aviso)
    }
}
