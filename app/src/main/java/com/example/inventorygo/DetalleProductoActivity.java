package com.example.inventorygo;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class DetalleProductoActivity extends AppCompatActivity {

    // Componentes de la interfaz de usuario
    private TextInputLayout tilDetalleNombre, tilDetalleDescripcion, tilDetalleCantidad, tilDetallePrecio;
    private TextInputEditText etDetalleNombre, etDetalleDescripcion, etDetalleCantidad, etDetallePrecio;
    private ImageView ivDetalleFoto;

    // Estado del producto en edición
    private byte[] imagenActualBytes = null;
    private int idProductoActual = -1;
    private String qrPathActual = null;

    private final QrCodeApiClient qrApiClient = new QrCodeApiClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto);
        setTitle("Detalle y Edición");

        // Obtiene referencias de las vistas del formulario
        tilDetalleNombre = findViewById(R.id.tilDetalleNombre);
        tilDetalleDescripcion = findViewById(R.id.tilDetalleDescripcion);
        tilDetalleCantidad = findViewById(R.id.tilDetalleCantidad);
        tilDetallePrecio = findViewById(R.id.tilDetallePrecio);

        etDetalleNombre = findViewById(R.id.etDetalleNombre);
        etDetalleDescripcion = findViewById(R.id.etDetalleDescripcion);
        etDetalleCantidad = findViewById(R.id.etDetalleCantidad);
        etDetallePrecio = findViewById(R.id.etDetallePrecio);

        ivDetalleFoto = findViewById(R.id.ivDetalleFoto);
        Button btnGenerarQr = findViewById(R.id.btnGenerarQr);
        Button btnActualizar = findViewById(R.id.btnActualizar);
        Button btnRegresar = findViewById(R.id.btnRegresar);

        // Obtiene referencias de los componentes del contenedor del código QR
        ScrollView scrollViewDetalle = findViewById(R.id.scrollViewDetalle);
        MaterialCardView cardContenedorQr = findViewById(R.id.cardContenedorQr);
        ProgressBar pbCargandoQr = findViewById(R.id.pbCargandoQr);
        ImageView ivQrCode = findViewById(R.id.ivQrCode);
        TextView tvErrorQr = findViewById(R.id.tvErrorQr);
        TextView tvTextoQr = findViewById(R.id.tvTextoQr);

        // Carga los datos del producto pasados a través del Intent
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
            idProductoActual = producto.getId();
            qrPathActual = producto.getQrPath();

            etDetalleNombre.setText(producto.getNombre());
            if (producto.getDescripcion() != null) {
                etDetalleDescripcion.setText(producto.getDescripcion());
            }
            etDetalleCantidad.setText(String.valueOf(producto.getCantidad()));
            etDetallePrecio.setText(String.valueOf(producto.getPrecioUnitario()));

            imagenActualBytes = producto.getImagenBytes();
            if (imagenActualBytes != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(imagenActualBytes, 0, imagenActualBytes.length);
                ivDetalleFoto.setImageBitmap(bitmap);
            }

            // Carga el código QR desde almacenamiento local si ya está generado
            if (qrPathActual != null && !qrPathActual.trim().isEmpty()) {
                Bitmap qrBitmap = QrUtils.cargarBitmapDesdeDisco(qrPathActual);
                if (qrBitmap != null) {
                    cardContenedorQr.setVisibility(View.VISIBLE);
                    pbCargandoQr.setVisibility(View.GONE);
                    ivQrCode.setImageBitmap(qrBitmap);
                    ivQrCode.setVisibility(View.VISIBLE);
                    tvErrorQr.setVisibility(View.GONE);
                    tvTextoQr.setText(QrUtils.generarTextoQr(idProductoActual, producto.getNombre(), producto.getDescripcion(), producto.getCantidad(), producto.getPrecioUnitario()));
                }
            }
        }

        // Genera y previsualiza el código QR consumiendo la API remota
        btnGenerarQr.setOnClickListener(v -> {
            tilDetalleNombre.setError(null);
            String nombre = etDetalleNombre.getText().toString().trim();
            if (nombre.isEmpty()) {
                tilDetalleNombre.setError("Ingresa al menos el nombre del producto para generar el QR");
                return;
            }

            String descripcion = etDetalleDescripcion.getText().toString().trim();
            String cantStr = etDetalleCantidad.getText().toString().trim();
            String precStr = etDetallePrecio.getText().toString().trim();

            int cant = 0;
            double prec = 0.0;

            try {
                if (!cantStr.isEmpty()) cant = Integer.parseInt(cantStr);
            } catch (NumberFormatException ignored) {}

            try {
                if (!precStr.isEmpty()) prec = Double.parseDouble(precStr);
            } catch (NumberFormatException ignored) {}

            String textoQr = QrUtils.generarTextoQr(idProductoActual, nombre, descripcion, cant, prec);
            tvTextoQr.setText(textoQr);

            cardContenedorQr.setVisibility(View.VISIBLE);
            pbCargandoQr.setVisibility(View.VISIBLE);
            ivQrCode.setVisibility(View.GONE);
            tvErrorQr.setVisibility(View.GONE);

            if (scrollViewDetalle != null) {
                scrollViewDetalle.post(() -> scrollViewDetalle.fullScroll(View.FOCUS_DOWN));
            }

            qrApiClient.generarQrCode(textoQr, new QrCodeApiClient.QrCallback() {
                @Override
                public void onSuccess(Bitmap qrBitmap) {
                    pbCargandoQr.setVisibility(View.GONE);
                    ivQrCode.setImageBitmap(qrBitmap);
                    ivQrCode.setVisibility(View.VISIBLE);
                    tvErrorQr.setVisibility(View.GONE);

                    // Guarda la imagen del código QR en el almacenamiento del dispositivo
                    String fileName = "qr_prod_" + (idProductoActual > 0 ? idProductoActual : System.currentTimeMillis()) + ".png";
                    qrPathActual = QrUtils.guardarBitmapQrEnDisco(DetalleProductoActivity.this, qrBitmap, fileName);

                    // Registrar evento de Analytics
                    AnalyticsHelper.logQrGenerado(DetalleProductoActivity.this, idProductoActual, nombre, false);

                    if (scrollViewDetalle != null) {
                        scrollViewDetalle.post(() -> scrollViewDetalle.fullScroll(View.FOCUS_DOWN));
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

        btnRegresar.setOnClickListener(v -> finish());

        // Valida campos y retorna los datos actualizados del producto a la actividad principal
        btnActualizar.setOnClickListener(v -> {
            tilDetalleNombre.setError(null);
            tilDetalleCantidad.setError(null);
            tilDetallePrecio.setError(null);

            String nombre = etDetalleNombre.getText().toString().trim();
            String descripcion = etDetalleDescripcion.getText().toString().trim();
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

            Producto productoActualizado = new Producto(idProductoActual, nombre, descripcion, cantidad, precio, imagenActualBytes, qrPathActual);

            Intent intentResultado = new Intent();
            intentResultado.putExtra("producto_actualizado", productoActualizado);
            setResult(RESULT_OK, intentResultado);
            finish();
        });
    }
}
