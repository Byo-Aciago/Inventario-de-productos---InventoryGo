package com.example.inventorygo;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class AgregarProductoActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etCantidad, etPrecio;
    private TextView tvEstadoFoto;
    private Bitmap fotoBitmap = null;

    // Lanzador para la cámara
    private final ActivityResultLauncher<Void> tomarFotoLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            result -> {
                if (result != null) {
                    fotoBitmap = result;
                    tvEstadoFoto.setText("Foto capturada con éxito");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_producto);
        setTitle("Nuevo producto");

        etNombre = findViewById(R.id.etNombre);
        etCantidad = findViewById(R.id.etCantidad);
        etPrecio = findViewById(R.id.etPrecio);
        tvEstadoFoto = findViewById(R.id.tvEstadoFoto);

        Button btnFoto = findViewById(R.id.btnFoto);
        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        btnFoto.setOnClickListener(v -> tomarFotoLauncher.launch(null));

        btnCancelar.setOnClickListener(v -> finish()); // Cierra y regresa

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String cantidadStr = etCantidad.getText().toString().trim();
            String precioStr = etPrecio.getText().toString().trim();

            if (nombre.isEmpty() || cantidadStr.isEmpty() || precioStr.isEmpty()) {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            int cantidad = Integer.parseInt(cantidadStr);
            double precio = Double.parseDouble(precioStr);

            // Convertiendo abyte mi bitmap
            byte[] imagenBytes = null;
            if (fotoBitmap != null) {
                java.io.ByteArrayOutputStream stream = new java.io.ByteArrayOutputStream();
                // Miniatura en png compresion
                fotoBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                imagenBytes = stream.toByteArray();
            }

            // Pasar la imagen al producto
            Producto nuevoProducto = new Producto(nombre, cantidad, precio, imagenBytes);

            Intent intentResultado = new Intent();
            intentResultado.putExtra("nuevo_producto", nuevoProducto);
            setResult(RESULT_OK, intentResultado);
            finish();
        });
    }
}