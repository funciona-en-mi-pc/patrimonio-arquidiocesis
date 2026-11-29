package com.example.patrimonioarquidiocesis.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.patrimonioarquidiocesis.model.Usuario

@Dao
interface UsuarioDao {

    // REPLACE: el usuario que llega del backend (con su id) se guarda o se actualiza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(usuario: Usuario): Long

    @Query("SELECT * FROM usuario WHERE email = :email")
    suspend fun buscarPorEmail(email: String): Usuario?

    @Query("SELECT * FROM usuario WHERE usuarioId = :id")
    suspend fun buscarPorId(id: Int): Usuario?

    @Query("SELECT COUNT(*) FROM usuario")
    suspend fun contar(): Int
}
