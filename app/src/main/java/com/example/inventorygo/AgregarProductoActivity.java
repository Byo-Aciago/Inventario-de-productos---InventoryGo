package com.example.inventorygo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.textfield.TextInputEditText;

public class AgregarProductoActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etCantidad, etPrecio;
    private TextView tvEstadoFoto;
    private Bitmap fotoBitmap = null;

    private com.google.android.material.textfield.TextInputLayout tilNombre;
    private com.google.android.material.textfield.TextInputLayout tilCantidad;
    private com.google.android.material.textfield.TextInputLayout tilPrecio;

    // Lanzador para la cámara
    private final ActivityResultLauncher<Void> tomarFotoLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            result -> {
                if (result != null) {
                    fotoBitmap = result;
                    tvEstadoFoto.setText("Foto capturada con éxito");
                }
            });

    // Lanzador para pedir el permiso de la cámara
    private final ActivityResultLauncher<String> pedirPermisoCamaraLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    // Si el usuario acepta se abre la camara
                    tomarFotoLauncher.launch(null);
                } else {
                    // Si el usuario rechaza se muestra un mensaje
                    Toast.makeText(this, "Se necesita permiso para usar la cámara", Toast.LENGTH_SHORT).show();
                }
            });

    // Lanzador para la galería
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

        tilNombre = findViewById(R.id.tilNombre);
        tilCantidad = findViewById(R.id.tilCantidad);
        tilPrecio = findViewById(R.id.tilPrecio);

        etNombre = findViewById(R.id.etNombre);
        etCantidad = findViewById(R.id.etCantidad);
        etPrecio = findViewById(R.id.etPrecio);

        tvEstadoFoto = findViewById(R.id.tvEstadoFoto);
        Button btnFoto = findViewById(R.id.btnFoto);
        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        btnFoto.setOnClickListener(v -> {
            String[] opciones = {"Tomar con la cámara", "Elegir de la galería"};

            new androidx.appcompat.app.AlertDialog.Builder(AgregarProductoActivity.this)
                    .setTitle("Selecciona una opción")
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            // Verificacion de permiso de camara antes de lanzar la camara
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

        btnGuardar.setOnClickListener(v -> {
            tilNombre.setError(null);
            tilCantidad.setError(null);
            tilPrecio.setError(null);

            String nombre = etNombre.getText().toString().trim();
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

            byte[] imagenBytes = null;
            if (fotoBitmap != null) {
                java.io.ByteArrayOutputStream stream = new java.io.ByteArrayOutputStream();
                fotoBitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream);
                imagenBytes = stream.toByteArray();
            }

            Producto nuevoProducto = new Producto(nombre, cantidad, precio, imagenBytes);
            Intent intentResultado = new Intent();
            intentResultado.putExtra("nuevo_producto", nuevoProducto);
            setResult(RESULT_OK, intentResultado);
            finish();
        });
    }
}