package com.example.inventorygo;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Locale;

// Utilidades para formatear texto de QR y gestionar archivos de imágenes QR en almacenamiento interno
public class QrUtils {

    private static final String TAG = "QrUtils";

    // Formatea los datos del producto en una cadena de texto estructurada para codificar en el QR
    public static String generarTextoQr(int id, String nombre, String descripcion, int cantidad, double precio) {
        StringBuilder builder = new StringBuilder();
        if (id > 0) {
            builder.append("ID: ").append(id).append("\n");
        }
        builder.append("Producto: ").append(nombre != null ? nombre.trim() : "").append("\n");
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            builder.append("Descripción: ").append(descripcion.trim()).append("\n");
        }
        builder.append("Cantidad: ").append(cantidad).append("\n");
        builder.append(String.format(Locale.US, "Precio: Q%.2f", precio));
        return builder.toString();
    }

    // Sobrecarga de conveniencia para generar el texto del QR sin descripción
    public static String generarTextoQr(int id, String nombre, int cantidad, double precio) {
        return generarTextoQr(id, nombre, null, cantidad, precio);
    }

    // Guarda el Bitmap de un código QR en el disco en la carpeta interna de la app
    public static String guardarBitmapQrEnDisco(Context context, Bitmap bitmap, String fileName) {
        if (context == null || bitmap == null || fileName == null) return null;
        try {
            File qrsDir = new File(context.getFilesDir(), "qrs");
            if (!qrsDir.exists()) {
                qrsDir.mkdirs();
            }
            File qrFile = new File(qrsDir, fileName);
            try (FileOutputStream fos = new FileOutputStream(qrFile)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
            Log.d(TAG, "QR guardado exitosamente en: " + qrFile.getAbsolutePath());
            return qrFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Error al guardar la imagen QR en disco", e);
            return null;
        }
    }

    // Carga un Bitmap guardado en disco a partir de su ruta absoluta
    public static Bitmap cargarBitmapDesdeDisco(String path) {
        if (path != null && !path.trim().isEmpty()) {
            File file = new File(path);
            if (file.exists() && file.length() > 0) {
                Log.d(TAG, "Cargando QR existente desde disco: " + path);
                return BitmapFactory.decodeFile(path);
            }
        }
        return null;
    }
}
