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
