package com.example.inventorygo;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class AgregarProductoActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etCantidad, etPrecio;
    private TextView tvEstadoFoto;
    private Bitmap fotoBitmap = null;

    // Contenedores para la validación visual
    private com.google.android.material.textfield.TextInputLayout tilNombre;
    private com.google.android.material.textfield.TextInputLayout tilCantidad;
    private com.google.android.material.textfield.TextInputLayout tilPrecio;

    private final ActivityResultLauncher<Void> tomarFotoLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            result -> {
                if (result != null) {
                    fotoBitmap = result;
                    tvEstadoFoto.setText("Foto capturada con éxito");
                }
            });

    // Lanzador para abrir la galería
    private final ActivityResultLauncher<String> seleccionarGaleriaLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        // Android devuelve un 'Uri'. Lo convertimos a 'Bitmap' para que
                        // funcione perfectamente con tu lógica actual de guardado.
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

        // Vinculación de contenedores
        tilNombre = findViewById(R.id.tilNombre);
        tilCantidad = findViewById(R.id.tilCantidad);
        tilPrecio = findViewById(R.id.tilPrecio);

        // Vinculación de campos de texto
        etNombre = findViewById(R.id.etNombre);
        etCantidad = findViewById(R.id.etCantidad);
        etPrecio = findViewById(R.id.etPrecio);

        tvEstadoFoto = findViewById(R.id.tvEstadoFoto);
        Button btnFoto = findViewById(R.id.btnFoto);
        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        // Este es para que mi botón muestre un mensaje con las dos opciones
        btnFoto.setOnClickListener(v -> {
            String[] opciones = {"Tomar con la cámara", "Elegir de la galería"};

            new androidx.appcompat.app.AlertDialog.Builder(AgregarProductoActivity.this)
                    .setTitle("Selecciona una opción")
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            // Si elige la opción 0 (Cámara)
                            tomarFotoLauncher.launch(null);
                        } else if (which == 1) {
                            // Si elige la opción 1 (Galería)
                            // Le pasamos "image/*" para que solo muestre imágenes
                            seleccionarGaleriaLauncher.launch("image/*");
                        }
                    })
                    .show();
        });

        btnCancelar.setOnClickListener(v -> finish());

        btnGuardar.setOnClickListener(v -> {
            // Limpiamos errores previos
            tilNombre.setError(null);
            tilCantidad.setError(null);
            tilPrecio.setError(null);

            String nombre = etNombre.getText().toString().trim();
            String cantidadStr = etCantidad.getText().toString().trim();
            String precioStr = etPrecio.getText().toString().trim();

            boolean esValido = true;

            // Validaciones con setError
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