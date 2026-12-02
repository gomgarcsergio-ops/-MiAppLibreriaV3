package com.example.miappLibreria

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LibroOnlineDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(libro: LibroOnlineGuardado)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(libros: List<LibroOnlineGuardado>)

    @Query("SELECT * FROM libros_online ORDER BY titulo ASC")
    suspend fun obtenerTodos(): List<LibroOnlineGuardado>

    @Query("SELECT * FROM libros_online WHERE titulo LIKE '%' || :titulo || '%' ORDER BY titulo ASC")
    suspend fun buscarPorTitulo(titulo: String): List<LibroOnlineGuardado>

    @Query("SELECT * FROM libros_online WHERE `key` = :key LIMIT 1")
    suspend fun obtenerPorKey(key: String): LibroOnlineGuardado?

    @Query("UPDATE libros_online SET favorito = :favorito WHERE `key` = :key")
    suspend fun cambiarFavorito(key: String, favorito: Boolean)

    @Query("SELECT * FROM libros_online WHERE favorito = 1 ORDER BY titulo ASC")
    suspend fun obtenerFavoritos(): List<LibroOnlineGuardado>
}
