package com.example.inventorygo;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class DetalleProductoActivity extends AppCompatActivity {

    private TextInputLayout tilDetalleNombre, tilDetalleCantidad, tilDetallePrecio;
    private TextInputEditText etDetalleNombre, etDetalleCantidad, etDetallePrecio;
    private ImageView ivDetalleFoto;

    private byte[] imagenActualBytes = null;
    private int idProductoActual = -1; // Para guardar el ID de SQLite

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto);
        setTitle("Detalle y Edición");

        tilDetalleNombre = findViewById(R.id.tilDetalleNombre);
        tilDetalleCantidad = findViewById(R.id.tilDetalleCantidad);
        tilDetallePrecio = findViewById(R.id.tilDetallePrecio);
        etDetalleNombre = findViewById(R.id.etDetalleNombre);
        etDetalleCantidad = findViewById(R.id.etDetalleCantidad);
        etDetallePrecio = findViewById(R.id.etDetallePrecio);
        ivDetalleFoto = findViewById(R.id.ivDetalleFoto);
        Button btnActualizar = findViewById(R.id.btnActualizar);
        Button btnRegresar = findViewById(R.id.btnRegresar);

        Producto producto = null;
        if (getIntent().hasExtra("producto_editar")) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                producto = getIntent().getSerializableExtra("producto_editar", Producto.class);
            } else {
                @SuppressWarnings("deprecation")
                Producto temp = (Producto) getIntent().getSerializableExtra("producto_editar");
                producto = temp;
            }
        }

        if (producto != null) {
            idProductoActual = producto.getId(); // Guardamos el ID
            etDetalleNombre.setText(producto.getNombre());
            etDetalleCantidad.setText(String.valueOf(producto.getCantidad()));
            etDetallePrecio.setText(String.valueOf(producto.getPrecioUnitario()));

            imagenActualBytes = producto.getImagenBytes();
            if (imagenActualBytes != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(imagenActualBytes, 0, imagenActualBytes.length);
                ivDetalleFoto.setImageBitmap(bitmap);
            }
        }

        btnRegresar.setOnClickListener(v -> finish());

        btnActualizar.setOnClickListener(v -> {
            tilDetalleNombre.setError(null);
            tilDetalleCantidad.setError(null);
            tilDetallePrecio.setError(null);

            String nombre = etDetalleNombre.getText().toString().trim();
            String cantidadStr = etDetalleCantidad.getText().toString().trim();
            String precioStr = etDetallePrecio.getText().toString().trim();
            boolean esValido = true;

            if (nombre.isEmpty()) {
                tilDetalleNombre.setError("El nombre es obligatorio");
                esValido = false;
            }
            if (cantidadStr.isEmpty()) {
                tilDetalleCantidad.setError("Ingresa una cantidad");
                esValido = false;
            }
            if (precioStr.isEmpty()) {
                tilDetallePrecio.setError("Ingresa un precio");
                esValido = false;
            }

            if (!esValido) return;

            int cantidad = Integer.parseInt(cantidadStr);
            double precio = Double.parseDouble(precioStr);

            // Creacion del producto usando el constructor con el ID
            Producto productoActualizado = new Producto(idProductoActual, nombre, cantidad, precio, imagenActualBytes);

            Intent intentResultado = new Intent();
            intentResultado.putExtra("producto_actualizado", productoActualizado);
            setResult(RESULT_OK, intentResultado);
            finish();
        });
    }
}