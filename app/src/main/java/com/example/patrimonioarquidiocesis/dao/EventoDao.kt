package com.example.patrimonioarquidiocesis.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.patrimonioarquidiocesis.model.EventoCultural
import kotlinx.coroutines.flow.Flow

@Dao
interface EventoDao {

    // REPLACE: si llega del backend con un id que ya existe, se actualiza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(evento: EventoCultural)

    @Query("SELECT * FROM eventoCultural ORDER BY fechaHora")
    fun listar(): Flow<List<EventoCultural>>

    @Query("SELECT * FROM eventoCultural WHERE temploId = :temploId ORDER BY fechaHora")
    fun listarDeTemplo(temploId: Int): Flow<List<EventoCultural>>

    @Query("SELECT COUNT(*) FROM eventoCultural")
    suspend fun contar(): Int

    // ---- Sincronización con el backend ----
    @Query("DELETE FROM eventoCultural")
    suspend fun borrarTodo()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(eventos: List<EventoCultural>)

    // La tabla queda igual a la del backend
    @Transaction
    suspend fun reemplazarTodo(eventos: List<EventoCultural>) {
        borrarTodo()
        insertarTodos(eventos)
    }
}
