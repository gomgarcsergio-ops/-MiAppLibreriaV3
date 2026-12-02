package com.example.miappLibreria

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "libros_online")
data class LibroOnlineGuardado(
    @PrimaryKey val key: String,
    val titulo: String,
    val autores: String,

    //Con este bloque @ColumInfo logro que se mantenga el nombre de la columna anterior para
    //conservar los datos guardados
    @ColumnInfo(name = "anioPublicacion")
    val fechaPublicacion: Int?,

    val descripcion: String? = null,
    val portadaId: Int? = null,
    val favorito: Boolean = false
)
