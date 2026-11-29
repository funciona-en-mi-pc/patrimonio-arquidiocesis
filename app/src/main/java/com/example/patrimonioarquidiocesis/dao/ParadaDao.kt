package com.example.patrimonioarquidiocesis.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.patrimonioarquidiocesis.model.ParadaRuta
import kotlinx.coroutines.flow.Flow

@Dao
interface ParadaDao {

    // REPLACE: si llega del backend con un id que ya existe, se actualiza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(parada: ParadaRuta)

    @Query("DELETE FROM paradaRuta WHERE paradaId = :paradaId")
    suspend fun eliminar(paradaId: Int)

    @Query("SELECT * FROM paradaRuta WHERE rutaId = :rutaId ORDER BY orden")
    fun listarDeRuta(rutaId: Int): Flow<List<ParadaRuta>>

    @Query("SELECT * FROM paradaRuta WHERE rutaId = :rutaId ORDER BY orden")
    suspend fun leerDeRuta(rutaId: Int): List<ParadaRuta>

    // ---- Sincronización con el backend ----
    @Query("DELETE FROM paradaRuta WHERE rutaId = :rutaId")
    suspend fun borrarDeRuta(rutaId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(paradas: List<ParadaRuta>)

    // Las paradas de esa ruta quedan iguales a las del backend
    @Transaction
    suspend fun reemplazarDeRuta(rutaId: Int, paradas: List<ParadaRuta>) {
        borrarDeRuta(rutaId)
        insertarTodas(paradas)
    }
}
