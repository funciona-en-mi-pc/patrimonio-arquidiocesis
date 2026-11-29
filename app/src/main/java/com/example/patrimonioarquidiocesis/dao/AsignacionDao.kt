package com.example.patrimonioarquidiocesis.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.patrimonioarquidiocesis.model.AsignacionGuia
import kotlinx.coroutines.flow.Flow

@Dao
interface AsignacionDao {

    // REPLACE: si llega del backend con un id que ya existe, se actualiza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(asignacion: AsignacionGuia)

    @Query("SELECT * FROM asignacionGuia WHERE guiaId = :guiaId ORDER BY fechaAsignacion")
    fun listarDeGuia(guiaId: Int): Flow<List<AsignacionGuia>>

    @Query("SELECT * FROM asignacionGuia WHERE rutaId = :rutaId LIMIT 1")
    suspend fun buscarDeRuta(rutaId: Int): AsignacionGuia?

    @Query("UPDATE asignacionGuia SET estadoAsignacion = :estado WHERE asignacionId = :asignacionId")
    suspend fun cambiarEstado(asignacionId: Int, estado: String)

    // ---- Sincronización con el backend ----
    @Query("DELETE FROM asignacionGuia")
    suspend fun borrarTodo()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(asignaciones: List<AsignacionGuia>)

    // La tabla queda igual a la del backend
    @Transaction
    suspend fun reemplazarTodo(asignaciones: List<AsignacionGuia>) {
        borrarTodo()
        insertarTodas(asignaciones)
    }
}
