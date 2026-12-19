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
