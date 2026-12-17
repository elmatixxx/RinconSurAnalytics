package cl.duocuc.rinconsuranalytics.view.components

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Carga la foto reducida y fuera del hilo principal. */
@Composable
fun FotoMiniatura(ruta: String, descripcion: String, modifier: Modifier = Modifier) {
    val imagen by produceState<ImageBitmap?>(initialValue = null, ruta) {
        value = withContext(Dispatchers.IO) { leer(ruta) }
    }
    imagen?.let { Image(it, contentDescription = descripcion, modifier = modifier, contentScale = ContentScale.Crop) }
}

private const val REDUCCION = 8

private fun leer(ruta: String): ImageBitmap? = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(File(ruta))) { decoder, _, _ ->
            decoder.setTargetSampleSize(REDUCCION)
        }
    } else {
        BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = REDUCCION })
    }.asImageBitmap()
}.getOrNull()
