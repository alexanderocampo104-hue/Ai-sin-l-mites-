package com.example.aisinlimites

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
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
        uri?.let { Fotos.cargar(context, it)?.let(vm::cargarFoto) }
    }

    val selectorModelo = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(vm::importarModelo) }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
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
