package com.example.patrimonioarquidiocesis.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.patrimonioarquidiocesis.model.AvisoNotificacion
import kotlinx.coroutines.flow.Flow

@Dao
interface AvisoDao {

    // REPLACE: si llega del backend con un id que ya existe, se actualiza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(aviso: AvisoNotificacion)

    @Query("SELECT * FROM avisoNotificacion ORDER BY fechaHora DESC")
    fun listar(): Flow<List<AvisoNotificacion>>

    @Query("SELECT * FROM avisoNotificacion WHERE temploId = :temploId ORDER BY fechaHora DESC")
    fun listarDeTemplo(temploId: Int): Flow<List<AvisoNotificacion>>

    @Query("SELECT COUNT(*) FROM avisoNotificacion")
    suspend fun contar(): Int

    // ---- Sincronización con el backend ----
    @Query("DELETE FROM avisoNotificacion")
    suspend fun borrarTodo()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(avisos: List<AvisoNotificacion>)

    // La tabla queda igual a la del backend
    @Transaction
    suspend fun reemplazarTodo(avisos: List<AvisoNotificacion>) {
        borrarTodo()
        insertarTodos(avisos)
    }
}
