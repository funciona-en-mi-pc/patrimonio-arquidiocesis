package com.example.patrimonioarquidiocesis.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.patrimonioarquidiocesis.model.SalidaPedagogica

@Dao
interface SalidaDao {

    // REPLACE: si llega del backend con un id que ya existe, se actualiza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(salida: SalidaPedagogica)

    @Query("SELECT * FROM salidaPedagogica")
    suspend fun leerTodas(): List<SalidaPedagogica>

    // ---- Sincronización con el backend ----
    @Query("DELETE FROM salidaPedagogica")
    suspend fun borrarTodo()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(salidas: List<SalidaPedagogica>)

    // La tabla queda igual a la del backend
    @Transaction
    suspend fun reemplazarTodo(salidas: List<SalidaPedagogica>) {
        borrarTodo()
        insertarTodas(salidas)
    }
}
