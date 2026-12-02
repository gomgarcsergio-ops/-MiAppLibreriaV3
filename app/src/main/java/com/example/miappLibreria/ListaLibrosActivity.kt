package com.example.miappLibreria

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.content.Intent

class ListaLibrosActivity : AppCompatActivity() {

    private lateinit var baseDatos: AppDatabase
    private lateinit var recyclerLibros: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista_libros)

        baseDatos = AppDatabase.obtener(this)

        recyclerLibros = findViewById(R.id.recyclerLibros)

        // RecyclerView para que los libros se muestren en una lista vertical.
        recyclerLibros.layoutManager = LinearLayoutManager(this)

        val botonVolver = findViewById<Button>(R.id.botonVolver)

        botonVolver.setOnClickListener {
            finish()
        }

        val botonLibrosOnline = findViewById<Button>(R.id.botonLibrosOnline)
        botonLibrosOnline.setOnClickListener {
            val intent = Intent(this, LibrosOnlineActivity::class.java)
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }

    override fun onResume() {
        super.onResume()

        lifecycleScope.launch {
            actualizarLista()
        }
    }

    //Esta nueva funcion sirve para consultar libros guardados y actualizar la lista
    private suspend fun actualizarLista() {
        val librosActualizados = baseDatos.libroDao().obtenerTodos()

        recyclerLibros.adapter = LibroAdapter(librosActualizados) { libroSeleccionado ->

            lifecycleScope.launch {
                // Con la siguiente función se elimina de la base de datos el libro que seleccionado
                baseDatos.libroDao().borrar(libroSeleccionado)

                //Se actualiza la lista para ver los libros que quedan:
                actualizarLista()

                // Se muestra un mensaje para confirmar que se ha eliminado el libro
                Toast.makeText(
                    this@ListaLibrosActivity,
                    "Libro eliminado",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
