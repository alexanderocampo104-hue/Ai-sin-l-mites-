# AI sin límites: todo el código en un solo archivo

Cada sección es un archivo del proyecto. El título dice la ruta exacta.
En GitHub: **Add file > Create new file**, escribe la ruta como nombre (GitHub crea las carpetas solo), pega el contenido del bloque y toca **Commit changes**.
Haz esto con los 15 archivos.


---

## 1. `README.md`

````markdown
# AI sin límites (versión local)

App Android (Kotlin + Jetpack Compose) con dos modos, que se eligen en **Ajustes**:

- **IA local:** el modelo corre en el teléfono, sin internet.
- **Mi API:** cada usuario pone la API que prefiera (URL, modelo y su propia clave).

## Qué hace

- Carga un modelo local `.litertlm` (por ejemplo Gemma 3n) con [LiteRT-LM](https://developers.google.com/edge/litert-lm/android).
- Permite elegir una foto y preguntarle a la IA sobre ella (describir, analizar, sugerir ediciones).
- Edita la foto con herramientas clásicas locales: blanco y negro, brillo, contraste,
  color, rotar, voltear y deshacer.

## Modo "Mi API"

En Ajustes elige el tipo de API y completa los datos:

- **Compatible con OpenAI:** sirve para OpenAI, DeepSeek, Groq, OpenRouter y cualquier servicio
  que use el formato `/chat/completions` (incluido el endpoint compatible de Gemini). Pon la URL base
  del servicio.
- **Anthropic (Claude):** formato `/v1/messages`.

Debes escribir el **nombre del modelo** que quieras usar (cambian con frecuencia, así que no va fijo).
La clave se guarda **cifrada con Android Keystore** solo en tu teléfono y se envía únicamente a la URL
que configuraste. **Nunca pongas una clave en el código ni la subas al repositorio.**
Este modo necesita internet (por eso la app declara el permiso INTERNET); el modo local no.

## Qué NO hace

Un modelo local entiende imágenes, pero no genera ni retoca píxeles
con calidad (cambiar fondos, quitar objetos, generar video). Eso requiere modelos mucho
más grandes que solo funcionan en servidores.

## Configuración

1. Abre la carpeta en Android Studio y deja que sincronice Gradle.
2. Descarga un modelo multimodal `.litertlm` desde
   [Hugging Face LiteRT Community](https://huggingface.co/litert-community)
   (por ejemplo Gemma 3n E2B; puede requerir aceptar la licencia de Gemma).
   Para que entienda fotos, el modelo debe ser multimodal.
3. Pasa el archivo al teléfono, abre la app y toca **Cargar modelo**. Se copia una sola vez
   al almacenamiento de la app (son varios GB).
4. Elige una foto y pregunta.

## Conseguir el APK

- **Con GitHub (sin Android Studio):** al subir el código, la pestaña **Actions** compila el APK
  automáticamente. Entra a la ejecución más reciente, baja a **Artifacts** y descarga
  `AI-sin-limites-debug-apk`. También puedes lanzarlo a mano con **Run workflow**.
- **Con Android Studio:** *Build > Build Bundle(s) / APK(s) > Build APK(s)*.

El APK es de depuración: para instalarlo debes permitir "instalar apps de orígenes desconocidos".

## Requisitos

Funciona mejor en teléfonos de gama alta recientes y no es fiable en emuladores.
La primera carga del modelo puede tardar varios segundos.

## Licencia

El código de este repositorio es de código abierto bajo la licencia [MIT](LICENSE).

Los modelos no se incluyen y tienen sus propias licencias: por ejemplo, Gemma se
distribuye bajo los términos de uso de Google. LiteRT-LM se publica bajo Apache 2.0.
Revisa la licencia de cada modelo antes de redistribuirlo.

## Contribuir

Lee [CONTRIBUTING.md](CONTRIBUTING.md). Los Pull Requests son bienvenidos.
````


---

## 2. `LICENSE`

````
MIT License

Copyright (c) 2026 alexanderocampo104-hue

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
````


---

## 3. `CONTRIBUTING.md`

````markdown
# Cómo contribuir

¡Gracias por querer ayudar! Este proyecto es de código abierto (licencia MIT).

1. Haz un fork y crea una rama: `git checkout -b mi-mejora`.
2. Abre el proyecto en Android Studio y comprueba que compila.
3. Mantén los cambios pequeños y con un propósito claro.
4. Haz commit y abre un Pull Request explicando qué cambia y por qué.

## Ideas para contribuir

- Más ediciones locales (recorte, filtros, ajustes de color).
- Que la IA local elija las ediciones a partir de una instrucción en texto.
- Guardar la foto editada en la galería.
- Soporte para más modelos `.litertlm`.
- Traducciones y mejoras de documentación.

## Reglas

- El modo local debe seguir funcionando sin internet. En el modo API, la clave la pone el usuario: nunca se incluyen claves en el código.
- No se aceptan funciones para crear o alterar imágenes íntimas de personas sin su consentimiento.
- Reporta errores y propuestas en la pestaña Issues.
````


---

## 4. `.gitignore`

````
*.iml
.gradle/
/local.properties
/.idea/
.DS_Store
/build/
/captures/
.externalNativeBuild/
.cxx/
app/build/
app/google-services.json
````


---

## 5. `settings.gradle.kts`

````kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "AiSinLimites"
include(":app")
````


---

## 6. `build.gradle.kts`

````kotlin
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
}
````


---

## 7. `gradle.properties`

````
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
````


---

## 8. `app/build.gradle.kts`

````kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.aisinlimites"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.aisinlimites"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.2-local"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    // IA local en el teléfono: sin API, sin Firebase, sin internet.
    // Conviene fijar la última versión concreta de Google Maven en vez de latest.release.
    implementation("com.google.ai.edge.litertlm:litertlm-android:latest.release")

    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
}
````


---

## 9. `app/src/main/AndroidManifest.xml`

````xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Solo se usa en el modo API (el usuario pone su propia clave). El modo local no lo necesita. -->
    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:label="AI sin límites"
        android:largeHeap="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">

        <!-- Necesario para el backend GPU de LiteRT-LM -->
        <uses-native-library android:name="libvndksupport.so" android:required="false" />
        <uses-native-library android:name="libOpenCL.so" android:required="false" />

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
````


---

## 10. `app/src/main/java/com/example/aisinlimites/Ediciones.kt`

````kotlin
package com.example.aisinlimites

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint

/** Ediciones clásicas de imagen, 100% locales y sin modelo de IA. */
object Ediciones {

    private fun conMatriz(src: Bitmap, cm: ColorMatrix): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(cm) }
        Canvas(out).drawBitmap(src, 0f, 0f, paint)
        return out
    }

    fun blancoNegro(b: Bitmap) = conMatriz(b, ColorMatrix().apply { setSaturation(0f) })

    fun saturacion(b: Bitmap, factor: Float) =
        conMatriz(b, ColorMatrix().apply { setSaturation(factor) })

    /** delta en 0..255 (positivo aclara, negativo oscurece). */
    fun brillo(b: Bitmap, delta: Float) = conMatriz(
        b, ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, delta,
                0f, 1f, 0f, 0f, delta,
                0f, 0f, 1f, 0f, delta,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    /** factor > 1 sube el contraste, < 1 lo baja. */
    fun contraste(b: Bitmap, factor: Float): Bitmap {
        val t = (1f - factor) / 2f * 255f
        return conMatriz(
            b, ColorMatrix(
                floatArrayOf(
                    factor, 0f, 0f, 0f, t,
                    0f, factor, 0f, 0f, t,
                    0f, 0f, factor, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    fun rotar(b: Bitmap, grados: Float): Bitmap {
        val m = Matrix().apply { postRotate(grados) }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    }

    fun voltear(b: Bitmap): Bitmap {
        val m = Matrix().apply { preScale(-1f, 1f) }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    }
}
````


---

## 11. `app/src/main/java/com/example/aisinlimites/ClienteApi.kt`

````kotlin
package com.example.aisinlimites

import android.graphics.Bitmap
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Cliente mínimo para la API que el usuario elija:
 *  - "Compatible con OpenAI": OpenAI, DeepSeek, Groq, OpenRouter, Gemini (endpoint compatible), etc.
 *  - "Anthropic": Claude.
 * Cada consulta es independiente (sin historial) y puede incluir la foto actual.
 */
object ClienteApi {

    suspend fun preguntar(cfg: ConfigApi, texto: String, imagen: Bitmap?): String =
        withContext(Dispatchers.IO) {
            require(cfg.clave.isNotBlank()) { "Falta la clave de la API (Ajustes)." }
            require(cfg.modelo.isNotBlank()) { "Falta el nombre del modelo (Ajustes)." }
            require(cfg.url.startsWith("https://")) { "La URL debe empezar con https://" }

            val base64 = imagen?.let { aBase64Jpeg(it) }
            when (cfg.tipo) {
                TipoApi.OPENAI_COMPATIBLE -> openAi(cfg, texto, base64)
                TipoApi.ANTHROPIC -> anthropic(cfg, texto, base64)
            }
        }

    private fun openAi(cfg: ConfigApi, texto: String, base64: String?): String {
        val partes = JSONArray().put(JSONObject().put("type", "text").put("text", texto))
        if (base64 != null) {
            partes.put(
                JSONObject().put("type", "image_url").put(
                    "image_url", JSONObject().put("url", "data:image/jpeg;base64,$base64")
                )
            )
        }
        val cuerpo = JSONObject()
            .put("model", cfg.modelo)
            .put(
                "messages",
                JSONArray().put(JSONObject().put("role", "user").put("content", partes))
            )
        val respuesta = post(
            cfg.url.trimEnd('/') + "/chat/completions",
            mapOf("Authorization" to "Bearer ${cfg.clave}"),
            cuerpo
        )
        return JSONObject(respuesta).getJSONArray("choices").getJSONObject(0)
            .getJSONObject("message").optString("content", "")
    }

    private fun anthropic(cfg: ConfigApi, texto: String, base64: String?): String {
        val partes = JSONArray()
        if (base64 != null) {
            partes.put(
                JSONObject().put("type", "image").put(
                    "source", JSONObject()
                        .put("type", "base64")
                        .put("media_type", "image/jpeg")
                        .put("data", base64)
                )
            )
        }
        partes.put(JSONObject().put("type", "text").put("text", texto))

        val cuerpo = JSONObject()
            .put("model", cfg.modelo)
            .put("max_tokens", 1000)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", partes)))

        val respuesta = post(
            cfg.url.trimEnd('/') + "/v1/messages",
            mapOf("x-api-key" to cfg.clave, "anthropic-version" to "2023-06-01"),
            cuerpo
        )
        val contenido = JSONObject(respuesta).getJSONArray("content")
        val sb = StringBuilder()
        for (i in 0 until contenido.length()) {
            val b = contenido.getJSONObject(i)
            if (b.optString("type") == "text") sb.append(b.optString("text"))
        }
        return sb.toString()
    }

    private fun post(url: String, cabeceras: Map<String, String>, cuerpo: JSONObject): String {
        val con = URL(url).openConnection() as HttpURLConnection
        try {
            con.requestMethod = "POST"
            con.connectTimeout = 20_000
            con.readTimeout = 90_000
            con.doOutput = true
            con.setRequestProperty("Content-Type", "application/json")
            cabeceras.forEach { (k, v) -> con.setRequestProperty(k, v) }
            con.outputStream.use { it.write(cuerpo.toString().toByteArray(Charsets.UTF_8)) }

            val codigo = con.responseCode
            val flujo = if (codigo in 200..299) con.inputStream else con.errorStream
            val texto = flujo?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (codigo !in 200..299) throw IOException("Error $codigo: ${texto.take(300)}")
            return texto
        } finally {
            con.disconnect()
        }
    }

    /** Reduce la foto (lado mayor 1280 px) para no enviar archivos enormes. */
    private fun aBase64Jpeg(b: Bitmap): String {
        val escala = 1280f / maxOf(b.width, b.height)
        val reducida = if (escala < 1f)
            Bitmap.createScaledBitmap(b, (b.width * escala).toInt(), (b.height * escala).toInt(), true)
        else b
        val salida = ByteArrayOutputStream()
        reducida.compress(Bitmap.CompressFormat.JPEG, 85, salida)
        return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
    }
}
````


---

## 12. `app/src/main/java/com/example/aisinlimites/Ajustes.kt`

````kotlin
package com.example.aisinlimites

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

enum class Modo { LOCAL, API }

enum class TipoApi(val etiqueta: String, val urlSugerida: String) {
    OPENAI_COMPATIBLE("Compatible con OpenAI", "https://api.openai.com/v1"),
    ANTHROPIC("Anthropic (Claude)", "https://api.anthropic.com")
}

/** Configuración que elige el usuario. La clave NUNCA va en el código ni en el repositorio. */
data class ConfigApi(
    val tipo: TipoApi = TipoApi.OPENAI_COMPATIBLE,
    val url: String = TipoApi.OPENAI_COMPATIBLE.urlSugerida,
    val modelo: String = "",
    val clave: String = ""
)

object Ajustes {
    private const val ARCHIVO = "ajustes_api"

    fun cargar(context: Context): ConfigApi {
        val sp = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val tipo = runCatching { TipoApi.valueOf(sp.getString("tipo", "")!!) }
            .getOrDefault(TipoApi.OPENAI_COMPATIBLE)
        return ConfigApi(
            tipo = tipo,
            url = sp.getString("url", tipo.urlSugerida) ?: tipo.urlSugerida,
            modelo = sp.getString("modelo", "") ?: "",
            clave = sp.getString("clave", null)?.let { ClaveSegura.descifrar(it) } ?: ""
        )
    }

    fun guardar(context: Context, c: ConfigApi) {
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit()
            .putString("tipo", c.tipo.name)
            .putString("url", c.url.trim())
            .putString("modelo", c.modelo.trim())
            .putString("clave", if (c.clave.isBlank()) null else ClaveSegura.cifrar(c.clave.trim()))
            .apply()
    }

    fun cargarModo(context: Context): Modo =
        runCatching {
            Modo.valueOf(
                context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).getString("modo", "")!!
            )
        }.getOrDefault(Modo.LOCAL)

    fun guardarModo(context: Context, m: Modo) {
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit()
            .putString("modo", m.name).apply()
    }
}

/** Cifra la clave con AES-GCM usando una llave guardada en Android Keystore. */
object ClaveSegura {
    private const val ALIAS = "aisl_clave_api"

    private fun llave(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(
                ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return gen.generateKey()
    }

    fun cifrar(texto: String): String {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, llave())
        val datos = c.iv + c.doFinal(texto.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(datos, Base64.NO_WRAP)
    }

    fun descifrar(codificado: String): String? = try {
        val todo = Base64.decode(codificado, Base64.NO_WRAP)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, llave(), GCMParameterSpec(128, todo.copyOfRange(0, 12)))
        String(c.doFinal(todo.copyOfRange(12, todo.size)), Charsets.UTF_8)
    } catch (e: Exception) {
        null
    }
}
````


---

## 13. `app/src/main/java/com/example/aisinlimites/EditorViewModel.kt`

````kotlin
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
````


---

## 14. `app/src/main/java/com/example/aisinlimites/MainActivity.kt`

````kotlin
package com.example.aisinlimites

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Pantalla() } }
    }
}

@Composable
fun Pantalla(vm: EditorViewModel = viewModel()) {
    val context = LocalContext.current
    val modo by vm.modo.collectAsState()
    val config by vm.configApi.collectAsState()
    val estado by vm.estado.collectAsState()
    val modeloListo by vm.modeloListo.collectAsState()
    val ocupado by vm.ocupado.collectAsState()
    val imagen by vm.imagen.collectAsState()
    val respuesta by vm.respuesta.collectAsState()
    val puedeDeshacer by vm.puedeDeshacer.collectAsState()
    var texto by remember { mutableStateOf("") }

    val selectorFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.use { s ->
                BitmapFactory.decodeStream(s)?.let(vm::cargarFoto)
            }
        }
    }

    val selectorModelo = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(vm::importarModelo) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---------- Ajustes: modo y API ----------
        Text("Ajustes", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (modo == Modo.LOCAL) Button(onClick = {}) { Text("IA local") }
            else OutlinedButton(onClick = { vm.cambiarModo(Modo.LOCAL) }) { Text("IA local") }

            if (modo == Modo.API) Button(onClick = {}) { Text("Mi API") }
            else OutlinedButton(onClick = { vm.cambiarModo(Modo.API) }) { Text("Mi API") }
        }

        if (modo == Modo.API) {
            AjustesApi(config, onGuardar = vm::guardarConfig)
        } else {
            Text(estado)
            OutlinedButton(
                onClick = { selectorModelo.launch(arrayOf("*/*")) },
                enabled = !ocupado
            ) { Text("Cargar modelo (.litertlm)") }
        }
        if (ocupado) CircularProgressIndicator()

        HorizontalDivider()

        // ---------- Foto ----------
        Button(onClick = {
            selectorFoto.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }) { Text("Elegir foto") }

        imagen?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Foto actual",
                modifier = Modifier.fillMaxWidth().height(320.dp)
            )

            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = { vm.editar(Ediciones::blancoNegro) }) { Text("B/N") }
                OutlinedButton(onClick = { vm.editar { b -> Ediciones.brillo(b, 25f) } }) { Text("Brillo +") }
                OutlinedButton(onClick = { vm.editar { b -> Ediciones.brillo(b, -25f) } }) { Text("Brillo −") }
                OutlinedButton(onClick = { vm.editar { b -> Ediciones.contraste(b, 1.15f) } }) { Text("Contraste +") }
                OutlinedButton(onClick = { vm.editar { b -> Ediciones.contraste(b, 0.87f) } }) { Text("Contraste −") }
                OutlinedButton(onClick = { vm.editar { b -> Ediciones.saturacion(b, 1.3f) } }) { Text("Color +") }
                OutlinedButton(onClick = { vm.editar { b -> Ediciones.rotar(b, 90f) } }) { Text("Rotar") }
                OutlinedButton(onClick = { vm.editar(Ediciones::voltear) }) { Text("Voltear") }
                OutlinedButton(onClick = vm::deshacer, enabled = puedeDeshacer) { Text("Deshacer") }
            }
        }

        // ---------- Chat ----------
        if (modo == Modo.API || modeloListo) {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Pregúntale a la IA (sobre la foto o lo que quieras)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { vm.preguntar(texto); texto = "" },
                enabled = texto.isNotBlank() && !ocupado
            ) { Text("Preguntar") }
            if (respuesta.isNotBlank()) Text(respuesta)
        }
    }
}

@Composable
fun AjustesApi(config: ConfigApi, onGuardar: (ConfigApi) -> Unit) {
    var tipo by remember(config) { mutableStateOf(config.tipo) }
    var url by remember(config) { mutableStateOf(config.url) }
    var modelo by remember(config) { mutableStateOf(config.modelo) }
    var clave by remember(config) { mutableStateOf(config.clave) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tipo de API")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipoApi.entries.forEach { t ->
                val accion = { tipo = t; url = t.urlSugerida }
                if (tipo == t) Button(onClick = accion) { Text(t.etiqueta) }
                else OutlinedButton(onClick = accion) { Text(t.etiqueta) }
            }
        }
        OutlinedTextField(
            value = url, onValueChange = { url = it },
            label = { Text("URL base (https://…)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        OutlinedTextField(
            value = modelo, onValueChange = { modelo = it },
            label = { Text("Nombre del modelo") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        OutlinedTextField(
            value = clave, onValueChange = { clave = it },
            label = { Text("Clave de la API") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Text(
            "La clave se guarda cifrada solo en este teléfono y se envía únicamente a la URL de arriba.",
            style = MaterialTheme.typography.bodySmall
        )
        Button(onClick = { onGuardar(ConfigApi(tipo, url, modelo, clave)) }) { Text("Guardar") }
    }
}
````


---

## 15. `.github/workflows/build-apk.yml`

````yaml
name: Compilar APK

on:
  push:
    branches: [main]
  pull_request:
  workflow_dispatch:   # permite ejecutarlo a mano desde la pestaña Actions

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Descargar el código
        uses: actions/checkout@v4

      - name: Instalar Java 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17

      - name: Instalar Gradle
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: "8.9"

      - name: Compilar APK de depuración
        run: gradle assembleDebug --stacktrace

      - name: Subir el APK
        uses: actions/upload-artifact@v4
        with:
          name: AI-sin-limites-debug-apk
          path: app/build/outputs/apk/debug/*.apk
````
