package cl.kaiju.appkaiju.util

import android.content.Context
import android.widget.Toast
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * Helper para iniciar el escáner de código de barras nativo de Google Play Services.
 *
 * @param context El contexto de la app/pantalla.
 * @param onCodigoEscaneado Lambda que recibe el texto del código de barras al escanear con éxito.
 */
fun escanearCodigoBarras(
    context: Context,
    onCodigoEscaneado: (String) -> Unit
) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
        .build()

    val scanner = GmsBarcodeScanning.getClient(context, options)

    scanner.startScan()
        .addOnSuccessListener { barcode ->
            val codigo = barcode.rawValue
            if (!codigo.isNullOrBlank()) {
                onCodigoEscaneado(codigo)
            } else {
                Toast.makeText(context, "No se pudo leer el código de barras.", Toast.LENGTH_SHORT).show()
            }
        }
        .addOnFailureListener {
            Toast.makeText(context, "Escaneo cancelado o no disponible.", Toast.LENGTH_SHORT).show()
        }
}
