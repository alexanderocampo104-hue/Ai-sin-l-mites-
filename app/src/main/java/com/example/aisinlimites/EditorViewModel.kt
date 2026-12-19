package com.example.aisinlimites

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Dos modos:
 *  - LOCAL: modelo .litertlm que corre en el teléfono (sin internet).
 *  - API: la API que el usuario configure en Ajustes (su propia clave, guardada cifrada).
 */
class EditorViewModel(app: Application) : AndroidViewModel(app) {

    private var engine: Engine? = null
    private var conversation: Conversation? = null

    val modo = MutableStateFlow(Ajustes.cargarModo(app))
    val configApi = MutableStateFlow(Ajustes.cargar(app))

    val estado = MutableStateFlow("Falta cargar el modelo.")
    val modeloListo = MutableStateFlow(false)
    val ocupado = MutableStateFlow(false)

    val imagen = MutableStateFlow<Bitmap?>(null)
    val respuesta = MutableStateFlow("")
    val puedeDeshacer = MutableStateFlow(false)

    private val pila = ArrayDeque<Bitmap>()
    private var imagenPendiente = false   // el modelo local aún no ha visto la versión actual

    private val archivoModelo get() = File(getApplication<Application>().filesDir, "modelo.litertlm")

    init {
        if (archivoModelo.exists()) viewModelScope.launch { iniciarMotor() }
    }

    // ---------- Ajustes ----------

    fun cambiarModo(m: Modo) {
        modo.value = m
        Ajustes.guardarModo(getApplication(), m)
    }

    fun guardarConfig(c: ConfigApi) {
        Ajustes.guardar(getApplication(), c)
        configApi.value = c
        respuesta.value = "Ajustes guardados."
    }

    // ---------- Modelo local ----------

    fun importarModelo(uri: Uri) {
        viewModelScope.launch {
            ocupado.value = true
            estado.value = "Copiando el modelo (puede tardar unos minutos)…"
            try {
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)!!.use { entrada ->
                        archivoModelo.outputStream().use { salida -> entrada.copyTo(salida) }
                    }
                }
                iniciarMotor()
            } catch (e: Exception) {
                estado.value = "Error al importar: ${e.message}"
            } finally {
                ocupado.value = false
            }
        }
    }

    private suspend fun iniciarMotor() {
        ocupado.value = true
        estado.value = "Cargando el modelo…"
        try {
            withContext(Dispatchers.IO) {
                conversation?.close(); engine?.close()
                val config = EngineConfig(
                    modelPath = archivoModelo.absolutePath,
                    backend = Backend.CPU(),
                    visionBackend = Backend.GPU(),  // si falla en tu equipo, prueba Backend.CPU()
                    cacheDir = getApplication<Application>().cacheDir.path
                )
                val e = Engine(config)
                e.initialize()
                engine = e
                conversation = e.createConversation(
                    ConversationConfig(
                        systemInstruction = Contents.of(
                            "Eres un asistente en español que describe y analiza fotos " +
                                "y ayuda a decidir qué ediciones hacerles."
                        )
                    )
                )
            }
            modeloListo.value = true
            estado.value = "Modelo listo (corre en este teléfono, sin internet)."
        } catch (e: Exception) {
            modeloListo.value = false
            estado.value = "No se pudo cargar el modelo: ${e.message}"
        } finally {
            ocupado.value = false
        }
    }

    // ---------- Foto y ediciones ----------

    fun cargarFoto(bitmap: Bitmap) {
        pila.clear(); puedeDeshacer.value = false
        imagen.value = bitmap
        imagenPendiente = true
    }

    fun editar(transformar: (Bitmap) -> Bitmap) {
        val actual = imagen.value ?: return
        viewModelScope.launch(Dispatchers.Default) {
            val nueva = transformar(actual)
            pila.addLast(actual)
            if (pila.size > 10) pila.removeFirst()
            imagen.value = nueva
            puedeDeshacer.value = true
            imagenPendiente = true
        }
    }

    fun deshacer() {
        val anterior = pila.removeLastOrNull() ?: return
        imagen.value = anterior
        puedeDeshacer.value = pila.isNotEmpty()
        imagenPendiente = true
    }

    // ---------- Preguntar ----------

    fun preguntar(texto: String) {
        if (modo.value == Modo.API) preguntarApi(texto) else preguntarLocal(texto)
    }

    private fun preguntarApi(texto: String) {
        viewModelScope.launch {
            ocupado.value = true
            respuesta.value = "Consultando la API…"
            try {
                respuesta.value = ClienteApi.preguntar(configApi.value, texto, imagen.value)
            } catch (e: Exception) {
                respuesta.value = "Error: ${e.message}"
            } finally {
                ocupado.value = false
            }
        }
    }

    private fun preguntarLocal(texto: String) {
        val conv = conversation ?: return
        viewModelScope.launch(Dispatchers.IO) {
            ocupado.value = true
            respuesta.value = ""
            try {
                val partes = mutableListOf<Content>()
                val img = imagen.value
                if (img != null && imagenPendiente) {
                    val f = File(getApplication<Application>().cacheDir, "actual.png")
                    f.outputStream().use { img.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    partes.add(Content.ImageFile(f.absolutePath))
                    imagenPendiente = false
                }
                partes.add(Content.Text(texto))

                conv.sendMessageAsync(Contents.of(partes)).collect { trozo ->
                    respuesta.value += trozo.toString()
                }
            } catch (e: Exception) {
                respuesta.value = "Error: ${e.message}"
            } finally {
                ocupado.value = false
            }
        }
    }

    override fun onCleared() {
        conversation?.close()
        engine?.close()
    }
}
