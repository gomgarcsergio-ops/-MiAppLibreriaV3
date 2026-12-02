package com.example.miappLibreria.data

import android.content.Context
import com.example.miappLibreria.AppDatabase
import com.example.miappLibreria.LibroOnlineGuardado

class RepositorioLibros(context: Context) {

    private val baseDatos = AppDatabase.obtener(context)

    //Creo la función buscarLibros tal y como dice el nombre es para buscar libros
    //dentro de la API en Open Library
    suspend fun buscarLibros(titulo: String): List<LibroOnline> {
        return RetrofitClient.api.buscarLibros(titulo).docs
    }

    //Para guardar los libros encontrados sin perder los datos que ya tenía:
    suspend fun guardarLibros(libros: List<LibroOnline>) {
        val librosGuardados = libros.map { libro ->
            val anterior = baseDatos.libroOnlineDao().obtenerPorKey(libro.key)

            LibroOnlineGuardado(
                key = libro.key,
                titulo = libro.title,
                autores = libro.autores?.joinToString(", ")
                    ?: "Autor desconocido",
                fechaPublicacion = libro.fechaPublicacion,
                descripcion = anterior?.descripcion,
                portadaId = libro.portadaId ?: anterior?.portadaId,
                favorito = anterior?.favorito ?: false
            )
        }
        baseDatos.libroOnlineDao().insertarTodos(librosGuardados)
    }

    //La siguiente función sirve para buscar en Room los libros guardados cuando no hay conexión
    suspend fun buscarLibrosGuardados(titulo: String): List<LibroOnline> {
        return baseDatos.libroOnlineDao().buscarPorTitulo(titulo).map { libro ->
            LibroOnline(
                key = libro.key,
                title = libro.titulo,
                autores = libro.autores.split(", "),
                fechaPublicacion = libro.fechaPublicacion,
                portadaId = libro.portadaId
            )
        }
    }

    //Esta función sirve para obtener los datos de un libro que ya esté guardado en Room
    suspend fun obtenerLibroGuardado(key: String): LibroOnlineGuardado? {
        return baseDatos.libroOnlineDao().obtenerPorKey(key)
    }

    //Con esta función guardo los detalles del libro, conservando también si está marcado como favorito
    suspend fun guardarDetalle(libro: LibroOnlineGuardado) {
        baseDatos.libroOnlineDao().insertar(libro)
    }

    //Para cambiar el estado de favorito de un libro:
    suspend fun cambiarFavorito(key: String, favorito: Boolean) {
        baseDatos.libroOnlineDao().cambiarFavorito(key, favorito)
    }

    //Y por último obtengo los libros marcados como favoritos
    suspend fun obtenerFavoritos(): List<LibroOnline> {
        return baseDatos.libroOnlineDao().obtenerFavoritos().map { libro ->
            LibroOnline(
                key = libro.key,
                title = libro.titulo,
                autores = libro.autores.split(", "),
                fechaPublicacion = libro.fechaPublicacion,
                portadaId = libro.portadaId
            )
        }
    }
}