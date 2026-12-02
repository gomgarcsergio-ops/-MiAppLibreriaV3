package com.example.miappLibreria

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var campoCorreo: EditText
    private lateinit var campoContrasena: EditText
    private lateinit var botonIniciarSesion: Button
    private lateinit var progreso: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        //La variable auth que he creado aqui se obtiene la instancia de Firebase Authentication
        auth = FirebaseAuth.getInstance()

        //Creo una condicion por si ya existe un usuario con una sesión iniciada
        if (auth.currentUser != null) {
            abrirPantallaPrincipal()
            return
        }

        //Relacion de los elementos del XML con sus variables:
        campoCorreo = findViewById(R.id.editTextCorreoLogin)
        campoContrasena = findViewById(R.id.editTextContrasenaLogin)
        botonIniciarSesion = findViewById(R.id.btnIniciarSesion)
        progreso = findViewById(R.id.progresoLogin)

        val textoIrRegistro = findViewById<TextView>(R.id.textoIrRegistro)

        //Al pulsar el botón se comprueban los datos e inicio sesión
        botonIniciarSesion.setOnClickListener {
            iniciarSesion()
        }

        //Se abre la pantalla de registro cuando el usuario todavía no tiene cuenta
        textoIrRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }
    }

    //Esta función comprueba el correo y la contraseña antes de enviarlos a Firebase
    private fun iniciarSesion() {

        val correo = campoCorreo.text.toString().trim()
        val contrasena = campoContrasena.text.toString()

        if (correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(
                this,
                "Introduce el correo y la contraseña",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        //Este if es para comprobar que el correo tenga un formato válido
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(
                this,
                "Introduce un correo electrónico válido",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        mostrarCarga()

        //Se envian los datos a Firebase para comprobar las credenciales:
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { tarea ->

                ocultarCarga()

                if (tarea.isSuccessful) {
                    //Si los datos son correctos, accedo a la biblioteca
                    abrirPantallaPrincipal()
                } else {
                    val mensaje = obtenerMensajeError(tarea.exception)

                    Toast.makeText(
                        this,
                        mensaje,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun mostrarCarga() {
        progreso.visibility = View.VISIBLE
        botonIniciarSesion.isEnabled = false
    }

    //Cuando termina la operación vuelvo a activar el botón
    private fun ocultarCarga() {
        progreso.visibility = View.GONE
        botonIniciarSesion.isEnabled = true
    }

    //Con obtenerMensajeError hago que los errores de Firebase se transformen
    // en mensajes que pueda entender el usuario igual que he echo en RegistroActivity basicamente
    private fun obtenerMensajeError(error: Exception?): String {
        return when (error) {

            is FirebaseNetworkException ->
                "No hay conexión a Internet"

            is FirebaseTooManyRequestsException ->
                "Demasiados intentos. Prueba más tarde"

            is FirebaseAuthException -> when (error.errorCode) {

                "ERROR_INVALID_CREDENTIAL",
                "ERROR_WRONG_PASSWORD",
                "ERROR_USER_NOT_FOUND",
                "ERROR_INVALID_LOGIN_CREDENTIALS" ->
                    "El correo o la contraseña son incorrectos"

                "ERROR_INVALID_EMAIL" ->
                    "El correo electrónico no es válido"

                "ERROR_USER_DISABLED" ->
                    "Esta cuenta está deshabilitada"

                "ERROR_TOO_MANY_REQUESTS" ->
                    "Demasiados intentos. Prueba más tarde"

                "ERROR_NETWORK_REQUEST_FAILED" ->
                    "No hay conexión a Internet"

                else ->
                    "No se ha podido iniciar sesión. Inténtalo de nuevo"
            }

            else ->
                "Ha ocurrido un error inesperado al iniciar sesión"
        }
    }

    private fun abrirPantallaPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}