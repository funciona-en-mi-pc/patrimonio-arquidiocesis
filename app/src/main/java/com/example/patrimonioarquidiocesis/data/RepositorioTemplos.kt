package com.example.patrimonioarquidiocesis.data

import com.example.patrimonioarquidiocesis.data.remote.Backend
import com.example.patrimonioarquidiocesis.data.remote.RetrofitClient
import com.example.patrimonioarquidiocesis.model.Constantes
import com.example.patrimonioarquidiocesis.model.DisponibilidadHoraria
import com.example.patrimonioarquidiocesis.model.Templo
import java.time.LocalDate

// El catálogo de templos lo administra la Arquidiócesis: la app solo lo consulta al backend.
// Si el backend está apagado se usan los datos de ejemplo (DatosEjemplo).
object RepositorioTemplos {

    private val api = RetrofitClient.patrimonioApi

    // Lo que ya llegó del backend se guarda en memoria para no pedirlo en cada pantalla
    private var templos: List<Templo>? = null
    private val horarios = mutableMapOf<Int, List<DisponibilidadHoraria>>()

    suspend fun listarTemplos(): List<Templo> {
        templos?.let { return it }
        val remotos = Backend.intentar { api.listarTemplos() } ?: return DatosEjemplo.templos
        templos = remotos
        return remotos
    }

    suspend fun obtenerTemplo(temploId: Int): Templo? {
        return listarTemplos().find { it.temploId == temploId }
    }

    suspend fun horariosDe(temploId: Int): List<DisponibilidadHoraria> {
        horarios[temploId]?.let { return it }
        val remotos = Backend.intentar { api.horariosDe(temploId) }
            ?: return DatosEjemplo.horarios.filter { it.temploId == temploId }
        horarios[temploId] = remotos
        return remotos
    }

    suspend fun estadoActualDe(temploId: Int): String {
        val dias = listOf("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO")
        val hoy = dias[LocalDate.now().dayOfWeek.value - 1]

        val horarioDeHoy = horariosDe(temploId).find { it.diaSemana == hoy && !it.esExcepcional }

        return horarioDeHoy?.estado ?: Constantes.ESTADO_CERRADO
    }
}
