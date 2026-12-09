package com.example.inventorygo;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;


public class QrDialogHelper {

    // Interfaz para suministrar dinámicamente el texto a codificar en el código QR
    public interface QrTextProvider {
        String getQrText();
    }

    // Construye y muestra el AlertDialog personalizado para visualizar el código QR generado
    public static void mostrarDialogoQr(Context context, QrCodeApiClient apiClient, QrTextProvider textProvider) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_qr_code, null);

        // Obtiene referencias de los componentes del diálogo
        ProgressBar pbCargando = view.findViewById(R.id.pbCargandoQr);
        ImageView ivQr = view.findViewById(R.id.ivQrCode);
        TextView tvTexto = view.findViewById(R.id.tvTextoQr);
        TextView tvError = view.findViewById(R.id.tvErrorQr);
        Button btnRegenerar = view.findViewById(R.id.btnRegenerarQr);
        Button btnCerrar = view.findViewById(R.id.btnCerrarQr);

        String textoQrInicial = textProvider.getQrText();
        tvTexto.setText(textoQrInicial);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(true)
                .create();

        btnCerrar.setOnClickListener(v -> dialog.dismiss());

        // Re-solicita el texto actualizado y vuelve a consultar la API al presionar Regenerar
        btnRegenerar.setOnClickListener(v -> {
            String nuevoTexto = textProvider.getQrText();
            tvTexto.setText(nuevoTexto);
            cargarQr(apiClient, nuevoTexto, pbCargando, ivQr, tvError);
        });

        // Inicia la carga de la imagen QR desde la API
        cargarQr(apiClient, textoQrInicial, pbCargando, ivQr, tvError);

        dialog.show();
    }

    // Realiza la llamada asíncrona a la API y actualiza la interfaz con la imagen o mensaje de error
    private static void cargarQr(QrCodeApiClient apiClient, String textoQr,
                                 ProgressBar pbCargando, ImageView ivQr,
                                 TextView tvError) {
        pbCargando.setVisibility(View.VISIBLE);
        ivQr.setVisibility(View.GONE);
        tvError.setVisibility(View.GONE);

        apiClient.generarQrCode(textoQr, new QrCodeApiClient.QrCallback() {
            @Override
            public void onSuccess(Bitmap qrBitmap) {
                pbCargando.setVisibility(View.GONE);
                ivQr.setImageBitmap(qrBitmap);
                ivQr.setVisibility(View.VISIBLE);
                tvError.setVisibility(View.GONE);
            }

            @Override
            public void onError(String errorMessage) {
                pbCargando.setVisibility(View.GONE);
                ivQr.setVisibility(View.GONE);
                tvError.setText(errorMessage);
                tvError.setVisibility(View.VISIBLE);
            }
        });
    }
}
