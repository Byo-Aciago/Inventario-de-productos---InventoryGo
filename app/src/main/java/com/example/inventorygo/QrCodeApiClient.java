package com.example.inventorygo;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Cliente de red para consumir la API de Barcodes.dev y generar imágenes QR
public class QrCodeApiClient {

    // Interfaz de callback para notificar resultados al hilo principal
    public interface QrCallback {
        void onSuccess(Bitmap qrBitmap);
        void onError(String errorMessage);
    }

    private static final String TAG = "QrCodeApiClient";
    private static final String API_URL = "https://barcodes.dev/api/v1/qrcode";
    private static final int TIMEOUT_MS = 10000;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Ejecuta la petición POST a la API en un hilo secundario
    public void generarQrCode(String text, QrCallback callback) {
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                // Construye el cuerpo JSON de la petición
                JSONObject jsonBody = new JSONObject();
                jsonBody.put("text", text);
                jsonBody.put("error_correction", "M");
                jsonBody.put("box_size", 10);
                jsonBody.put("border", 4);
                jsonBody.put("image_format", "PNG");

                // Configura la conexión HTTP POST
                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setRequestProperty("Accept", "application/json, image/png, */*");
                connection.setRequestProperty("User-Agent", "InventoryGO/1.0");
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setDoOutput(true);

                // Envía el cuerpo JSON
                byte[] input = jsonBody.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = connection.getOutputStream()) {
                    os.write(input, 0, input.length);
                }

                int responseCode = connection.getResponseCode();
                String contentType = connection.getContentType();
                Log.d(TAG, "HTTP Response Code: " + responseCode + ", Content-Type: " + contentType);

                // Obtiene el stream de entrada o de error según el código HTTP
                InputStream inputStream = (responseCode >= 200 && responseCode < 300)
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                if (inputStream == null) {
                    Log.e(TAG, "Stream de respuesta nulo. HTTP Code: " + responseCode);
                    postError(callback, "Respuesta vacía del servidor (HTTP " + responseCode + ").");
                    return;
                }

                // Lee el contenido completo de la respuesta una sola vez
                byte[] responseBytes;
                try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        baos.write(buffer, 0, bytesRead);
                    }
                    responseBytes = baos.toByteArray();
                }

                if (responseBytes.length == 0) {
                    Log.e(TAG, "Respuesta con 0 bytes recibida. HTTP Code: " + responseCode);
                    postError(callback, "Respuesta vacía del servidor.");
                    return;
                }

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    String errorText = new String(responseBytes, StandardCharsets.UTF_8);
                    Log.e(TAG, "Error HTTP " + responseCode + ": " + errorText);
                    postError(callback, "Error en el servidor: HTTP " + responseCode);
                    return;
                }

                byte[] imageBytes = null;

                // Procesa la respuesta según el tipo de contenido (JSON con Base64 o binario directo)
                if (contentType != null && contentType.toLowerCase().contains("application/json")) {
                    String jsonString = new String(responseBytes, StandardCharsets.UTF_8);
                    Log.d(TAG, "Respuesta JSON recibida: " + jsonString);

                    JSONObject jsonResponse = new JSONObject(jsonString);
                    if (jsonResponse.has("data")) {
                        String base64Data = jsonResponse.getString("data");
                        imageBytes = Base64.decode(base64Data, Base64.DEFAULT);
                    } else if (jsonResponse.has("error")) {
                        String apiError = jsonResponse.getString("error");
                        Log.e(TAG, "Error en respuesta JSON de API: " + apiError);
                        postError(callback, "Error de API: " + apiError);
                        return;
                    } else {
                        Log.e(TAG, "JSON recibido sin campo 'data' ni 'error': " + jsonString);
                        postError(callback, "Respuesta de la API con formato inesperado.");
                        return;
                    }
                } else if (contentType != null && contentType.toLowerCase().startsWith("image/")) {
                    imageBytes = responseBytes;
                } else {
                    String responseString = new String(responseBytes, StandardCharsets.UTF_8).trim();
                    if (responseString.startsWith("{")) {
                        try {
                            JSONObject jsonResponse = new JSONObject(responseString);
                            if (jsonResponse.has("data")) {
                                String base64Data = jsonResponse.getString("data");
                                imageBytes = Base64.decode(base64Data, Base64.DEFAULT);
                            }
                        } catch (Exception e) {
                            Log.w(TAG, "No se pudo parsear respuesta como JSON: " + e.getMessage());
                        }
                    }

                    if (imageBytes == null) {
                        imageBytes = responseBytes;
                    }
                }

                if (imageBytes == null || imageBytes.length == 0) {
                    Log.e(TAG, "No se obtuvieron bytes válidos para la imagen.");
                    postError(callback, "No se obtuvieron datos de la imagen QR.");
                    return;
                }

                // Decodifica la imagen en un objeto Bitmap
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                if (bitmap != null && bitmap.getWidth() > 0 && bitmap.getHeight() > 0) {
                    Log.d(TAG, "Bitmap QR creado con éxito. Dimensiones: " + bitmap.getWidth() + "x" + bitmap.getHeight());
                    postSuccess(callback, bitmap);
                } else {
                    Log.e(TAG, "BitmapFactory devolvió null o dimensiones 0x0.");
                    postError(callback, "Error al decodificar la imagen QR.");
                }

            } catch (UnknownHostException e) {
                Log.e(TAG, "Sin conexión a internet", e);
                postError(callback, "Sin conexión a internet. Revisa tu red.");
            } catch (SocketTimeoutException e) {
                Log.e(TAG, "Tiempo de espera agotado", e);
                postError(callback, "Tiempo de espera agotado. Intenta de nuevo.");
            } catch (Exception e) {
                Log.e(TAG, "Excepción inesperada al generar QR", e);
                postError(callback, "Error al generar QR: " + e.getLocalizedMessage());
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // Publica el resultado exitoso en el hilo de la interfaz de usuario
    private void postSuccess(QrCallback callback, Bitmap bitmap) {
        mainHandler.post(() -> callback.onSuccess(bitmap));
    }

    // Publica un error en el hilo de la interfaz de usuario
    private void postError(QrCallback callback, String message) {
        mainHandler.post(() -> callback.onError(message));
    }
}
