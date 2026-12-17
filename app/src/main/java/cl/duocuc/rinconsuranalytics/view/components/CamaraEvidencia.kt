package cl.duocuc.rinconsuranalytics.view.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

/**
 * Vista previa de CameraX y botón para tomar la foto.
 * El permiso se pide recién cuando el usuario decide usar la cámara.
 */
@Composable
fun CamaraEvidencia(accesoId: Int, onFoto: (String) -> Unit, onError: () -> Unit) {
    val context = LocalContext.current
    var permiso by remember { mutableStateOf(tienePermiso(context)) }
    var rechazado by remember { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permiso = it
        rechazado = !it
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
            permiso -> CamaraActiva(accesoId, onFoto, onError)
            rechazado -> {
                Text("Sin el permiso de cámara no se pueden tomar fotos. Puedes activarlo en los ajustes de la app.")
                OutlinedButton(onClick = {
                    val ajustes = Uri.fromParts("package", context.packageName, null)
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, ajustes))
                    rechazado = false
                }) { Text("Abrir ajustes") }
            }
            else -> {
                Text("Toma una foto del acceso para respaldar el conteo. Queda solo en este teléfono.")
                OutlinedButton(onClick = {
                    if (tienePermiso(context)) permiso = true else pedirPermiso.launch(Manifest.permission.CAMERA)
                }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Activar cámara")
                }
            }
        }
    }
}

@Composable
private fun CamaraActiva(accesoId: Int, onFoto: (String) -> Unit, onError: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { ContextCompat.getMainExecutor(context) }
    val captura = remember { ImageCapture.Builder().build() }
    val previewView = remember { PreviewView(context) }
    var lista by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val futuro = ProcessCameraProvider.getInstance(context)
        var enPantalla = true
        futuro.addListener({
            if (!enPantalla) return@addListener
            try {
                val provider = futuro.get()
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, captura)
                lista = true
            } catch (e: Exception) {
                onError() // equipo sin cámara trasera o cámara ocupada por otra app
            }
        }, executor)
        onDispose {
            enPantalla = false
            if (futuro.isDone) runCatching { futuro.get().unbindAll() }
        }
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().height(220.dp).clipToBounds())
    Button(
        enabled = lista,
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            lista = false
            val carpeta = File(context.filesDir, "evidencias").apply { mkdirs() }
            val archivo = File(carpeta, "acceso${accesoId}_${System.currentTimeMillis()}.jpg")
            captura.takePicture(
                ImageCapture.OutputFileOptions.Builder(archivo).build(),
                executor,
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        lista = true
                        onFoto(archivo.absolutePath)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        lista = true
                        onError()
                    }
                }
            )
        }
    ) {
        Icon(Icons.Default.CameraAlt, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Tomar foto")
    }
}

private fun tienePermiso(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
