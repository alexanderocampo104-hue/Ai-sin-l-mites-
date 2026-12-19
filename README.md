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
