package com.example.inventorygo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AgregarProductoActivity extends AppCompatActivity {


    private TextInputEditText etNombre, etDescripcion, etCantidad, etPrecio;
    private TextView tvEstadoFoto;
    private Bitmap fotoBitmap = null;

    private TextInputLayout tilNombre;
    private TextInputLayout tilDescripcion;
    private TextInputLayout tilCantidad;
    private TextInputLayout tilPrecio;

    private String qrPathActual = null;
    private final QrCodeApiClient qrApiClient = new QrCodeApiClient();

    // Lanzador para captura de fotografía desde la cámara
    private final ActivityResultLauncher<Void> tomarFotoLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            result -> {
                if (result != null) {
                    fotoBitmap = result;
                    tvEstadoFoto.setText("Foto capturada con éxito");
                }
            });

    // Lanzador para solicitud de permiso de uso de la cámara
    private final ActivityResultLauncher<String> pedirPermisoCamaraLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    tomarFotoLauncher.launch(null);
                } else {
                    Toast.makeText(this, "Se necesita permiso para usar la cámara", Toast.LENGTH_SHORT).show();
                }
            });

    // Lanzador para selección de imágenes desde la galería del dispositivo
    private final ActivityResultLauncher<String> seleccionarGaleriaLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
                        fotoBitmap = android.graphics.BitmapFactory.decodeStream(inputStream);
                        tvEstadoFoto.setText("Foto de galería cargada con éxito");
                    } catch (Exception e) {
                        e.printStackTrace();
                        tvEstadoFoto.setText("Error al cargar la imagen");
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_producto);
        setTitle("Nuevo producto");

        // Obtiene referencias de los componentes de entrada y botones
        tilNombre = findViewById(R.id.tilNombre);
        tilDescripcion = findViewById(R.id.tilDescripcion);
        tilCantidad = findViewById(R.id.tilCantidad);
        tilPrecio = findViewById(R.id.tilPrecio);

        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        etCantidad = findViewById(R.id.etCantidad);
        etPrecio = findViewById(R.id.etPrecio);

        tvEstadoFoto = findViewById(R.id.tvEstadoFoto);
        Button btnFoto = findViewById(R.id.btnFoto);
        Button btnGenerarQr = findViewById(R.id.btnGenerarQr);
        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        // Obtiene referencias de los componentes del contenedor del código QR
        ScrollView scrollViewAgregar = findViewById(R.id.scrollViewAgregar);
        MaterialCardView cardContenedorQr = findViewById(R.id.cardContenedorQr);
        ProgressBar pbCargandoQr = findViewById(R.id.pbCargandoQr);
        ImageView ivQrCode = findViewById(R.id.ivQrCode);
        TextView tvErrorQr = findViewById(R.id.tvErrorQr);
        TextView tvTextoQr = findViewById(R.id.tvTextoQr);

        // Genera y previsualiza el código QR consumiendo el cliente API
        btnGenerarQr.setOnClickListener(v -> {
            tilNombre.setError(null);
            String nombre = etNombre.getText().toString().trim();
            if (nombre.isEmpty()) {
                tilNombre.setError("Ingresa al menos el nombre del producto para generar el QR");
                return;
            }

            String descripcion = etDescripcion.getText().toString().trim();
            String cantStr = etCantidad.getText().toString().trim();
            String precStr = etPrecio.getText().toString().trim();

            int cant = 0;
            double prec = 0.0;

            try {
                if (!cantStr.isEmpty()) cant = Integer.parseInt(cantStr);
            } catch (NumberFormatException ignored) {}

            try {
                if (!precStr.isEmpty()) prec = Double.parseDouble(precStr);
            } catch (NumberFormatException ignored) {}

            String textoQr = QrUtils.generarTextoQr(-1, nombre, descripcion, cant, prec);
            tvTextoQr.setText(textoQr);

            cardContenedorQr.setVisibility(View.VISIBLE);
            pbCargandoQr.setVisibility(View.VISIBLE);
            ivQrCode.setVisibility(View.GONE);
            tvErrorQr.setVisibility(View.GONE);

            if (scrollViewAgregar != null) {
                scrollViewAgregar.post(() -> scrollViewAgregar.fullScroll(View.FOCUS_DOWN));
            }

            qrApiClient.generarQrCode(textoQr, new QrCodeApiClient.QrCallback() {
                @Override
                public void onSuccess(Bitmap qrBitmap) {
                    pbCargandoQr.setVisibility(View.GONE);
                    ivQrCode.setImageBitmap(qrBitmap);
                    ivQrCode.setVisibility(View.VISIBLE);
                    tvErrorQr.setVisibility(View.GONE);

                    // Registrar evento de Analytics
                    AnalyticsHelper.logQrGenerado(AgregarProductoActivity.this, -1, nombre, true);

                    String fileName = "qr_temp_" + System.currentTimeMillis() + ".png";
                    qrPathActual = QrUtils.guardarBitmapQrEnDisco(AgregarProductoActivity.this, qrBitmap, fileName);

                    if (scrollViewAgregar != null) {
                        scrollViewAgregar.post(() -> scrollViewAgregar.fullScroll(View.FOCUS_DOWN));
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    pbCargandoQr.setVisibility(View.GONE);
                    ivQrCode.setVisibility(View.GONE);
                    tvErrorQr.setText(errorMessage);
                    tvErrorQr.setVisibility(View.VISIBLE);
                }
            });
        });

        // Muestra el diálogo para seleccionar el origen de la fotografía
        btnFoto.setOnClickListener(v -> {
            String[] opciones = {"Tomar con la cámara", "Elegir de la galería"};

            new androidx.appcompat.app.AlertDialog.Builder(AgregarProductoActivity.this)
                    .setTitle("Selecciona una opción")
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                tomarFotoLauncher.launch(null);
                            } else {
                                pedirPermisoCamaraLauncher.launch(Manifest.permission.CAMERA);
                            }
                        } else if (which == 1) {
                            seleccionarGaleriaLauncher.launch("image/*");
                        }
                    })
                    .show();
        });

        btnCancelar.setOnClickListener(v -> finish());

        // Valida los campos obligatorios y envía el nuevo producto de regreso a MainActivity
        btnGuardar.setOnClickListener(v -> {
            tilNombre.setError(null);
            tilCantidad.setError(null);
            tilPrecio.setError(null);

            String nombre = etNombre.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();
            String cantidadStr = etCantidad.getText().toString().trim();
            String precioStr = etPrecio.getText().toString().trim();

            boolean esValido = true;

            if (nombre.isEmpty()) {
                tilNombre.setError("El nombre es obligatorio");
                esValido = false;
            }
            if (cantidadStr.isEmpty()) {
                tilCantidad.setError("Ingresa una cantidad");
                esValido = false;
            }
            if (precioStr.isEmpty()) {
                tilPrecio.setError("Ingresa un precio");
                esValido = false;
            }

            if (!esValido) {
                return;
            }

            int cantidad = Integer.parseInt(cantidadStr);
            double precio = Double.parseDouble(precioStr);

            // Convierte la imagen capturada a un arreglo de bytes en formato PNG
            byte[] imagenBytes = null;
            if (fotoBitmap != null) {
                java.io.ByteArrayOutputStream stream = new java.io.ByteArrayOutputStream();
                fotoBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                imagenBytes = stream.toByteArray();
            }

            // Crea el objeto del producto y envía el resultado a la actividad principal
            Producto nuevoProducto = new Producto(nombre, descripcion, cantidad, precio, imagenBytes, qrPathActual);
            Intent intentResultado = new Intent();
            intentResultado.putExtra("nuevo_producto", nuevoProducto);
            setResult(RESULT_OK, intentResultado);
            finish();
        });
    }
}
