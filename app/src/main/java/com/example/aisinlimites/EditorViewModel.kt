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
    @Volatile private var imagenPendiente = false   // el modelo local aún no ha visto la versión actual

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
        // Se limpia aquí también: lo guardado y lo que se usa ahora deben ser idénticos.
        val limpia = c.copy(url = c.url.trim(), modelo = c.modelo.trim(), clave = c.clave.trim())
        Ajustes.guardar(getApplication(), limpia)
        configApi.value = limpia
        respuesta.value = "Ajustes guardados."
    }

    // ---------- Modelo local ----------

    fun importarModelo(uri: Uri) {
        viewModelScope.launch {
            ocupado.value = true
            estado.value = "Copiando el modelo (puede tardar unos minutos)…"
            try {
                withContext(Dispatchers.IO) {
                    cerrarMotor()  // el archivo no puede estar en uso mientras se reemplaza
                    val dir = getApplication<Application>().filesDir
                    val temporal = File(dir, "modelo.tmp")
                    val entrada = getApplication<Application>().contentResolver.openInputStream(uri)
                        ?: throw IllegalStateException("No se pudo abrir el archivo elegido.")
                    entrada.use { e -> temporal.outputStream().use { s -> e.copyTo(s) } }
                    if (!temporal.renameTo(archivoModelo)) {
                        temporal.copyTo(archivoModelo, overwrite = true)
                        temporal.delete()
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

    private fun cerrarMotor() {
        modeloListo.value = false
        runCatching { conversation?.close() }
        runCatching { engine?.close() }
        conversation = null
        engine = null
    }

    private fun crearMotor(vision: Backend): Engine {
        val config = EngineConfig(
            modelPath = archivoModelo.absolutePath,
            backend = Backend.CPU(),
            visionBackend = vision,
            cacheDir = getApplication<Application>().cacheDir.path
        )
        val e = Engine(config)
        try {
            e.initialize()
        } catch (ex: Exception) {
            runCatching { e.close() }
            throw ex
        }
        return e
    }

    private suspend fun iniciarMotor() {
        ocupado.value = true
        estado.value = "Cargando el modelo…"
        try {
            withContext(Dispatchers.IO) {
                cerrarMotor()
                // La visión va en GPU; si ese equipo no la soporta, se reintenta en CPU.
                val e = try {
                    crearMotor(Backend.GPU())
                } catch (ex: Exception) {
                    crearMotor(Backend.CPU())
                }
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
        synchronized(pila) { pila.clear() }
        puedeDeshacer.value = false
        imagen.value = bitmap
        imagenPendiente = true
    }

    fun editar(transformar: (Bitmap) -> Bitmap) {
        val actual = imagen.value ?: return
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val nueva = transformar(actual)
                synchronized(pila) {
                    pila.addLast(actual)
                    if (pila.size > 5) pila.removeFirst()
                    puedeDeshacer.value = true
                }
                imagen.value = nueva
                imagenPendiente = true
            } catch (e: OutOfMemoryError) {
                respuesta.value = "La foto es demasiado grande para esta edición."
            } catch (e: Exception) {
                respuesta.value = "No se pudo aplicar la edición: ${e.message}"
            }
        }
    }

    fun deshacer() {
        val anterior = synchronized(pila) {
            val a = pila.removeLastOrNull()
            puedeDeshacer.value = pila.isNotEmpty()
            a
        } ?: return
        imagen.value = anterior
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
                var enviaImagen = false
                if (img != null && imagenPendiente) {
                    val f = File(getApplication<Application>().cacheDir, "actual.png")
                    f.outputStream().use { img.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    partes.add(Content.ImageFile(f.absolutePath))
                    enviaImagen = true
                }
                partes.add(Content.Text(texto))

                conv.sendMessageAsync(Contents.of(*partes.toTypedArray())).collect { trozo ->
                    respuesta.value += trozo.toString()
                }
                if (enviaImagen) imagenPendiente = false  // solo si la respuesta llegó bien
            } catch (e: Exception) {
                respuesta.value = "Error: ${e.message}"
            } finally {
                ocupado.value = false
            }
        }
    }

    override fun onCleared() {
        cerrarMotor()
    }
}
