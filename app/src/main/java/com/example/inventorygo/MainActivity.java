package com.example.inventorygo;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Producto> listaProductos;
    private ArrayList<Producto> listaOriginal;
    private ProductoAdapter adapter;
    private DatabaseHelper dbHelper;

    // Lanzador de resultados para la creación de un nuevo producto
    private final ActivityResultLauncher<Intent> agregarProductoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Producto nuevoProducto;
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        nuevoProducto = result.getData().getSerializableExtra("nuevo_producto", Producto.class);
                    } else {
                        @SuppressWarnings("deprecation")
                        Producto temp = (Producto) result.getData().getSerializableExtra("nuevo_producto");
                        nuevoProducto = temp;
                    }

                    if (nuevoProducto != null) {
                        // Persiste el nuevo producto en SQLite
                        dbHelper.insertarProducto(nuevoProducto);
                        actualizarListaDesdeDB();
                        Snackbar.make(findViewById(android.R.id.content), "Producto agregado exitosamente", Snackbar.LENGTH_SHORT).show();

                        // Registra evento personalizado en Firebase Analytics
                        AnalyticsHelper.logProductoCreado(this, nuevoProducto.getNombre(),
                                nuevoProducto.getImagenBytes() != null,
                                nuevoProducto.getQrPath() != null);
                    }
                }
            });

    // Lanzador de resultados para la edición de un producto existente
    private final ActivityResultLauncher<Intent> editarProductoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Producto productoActualizado;
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        productoActualizado = result.getData().getSerializableExtra("producto_actualizado", Producto.class);
                    } else {
                        @SuppressWarnings("deprecation")
                        Producto temp = (Producto) result.getData().getSerializableExtra("producto_actualizado");
                        productoActualizado = temp;
                    }

                    if (productoActualizado != null) {
                        // Actualiza el producto existente en SQLite
                        dbHelper.actualizarProducto(productoActualizado);
                        actualizarListaDesdeDB();
                        Snackbar.make(findViewById(android.R.id.content), "Producto actualizado correctamente", Snackbar.LENGTH_SHORT).show();

                        // Registra evento personalizado en Firebase Analytics
                        AnalyticsHelper.logProductoEditado(this, productoActualizado.getId(), productoActualizado.getNombre());
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializa el ayudante de base de datos SQLite
        dbHelper = new DatabaseHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewProductos);
        Button btnAgregar = findViewById(R.id.btnAgregar);
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        EditText etBuscador = findViewById(R.id.etBuscador);

        // Configura el cierre de sesión con Firebase Auth
        btnCerrarSesion.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(MainActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // Configura el RecyclerView y carga los datos desde la base de datos local
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        listaOriginal = dbHelper.obtenerTodosLosProductos();
        listaProductos = new ArrayList<>(listaOriginal);

        // Configura el adaptador con eventos de clic normal y clic prolongado
        adapter = new ProductoAdapter(listaProductos, new ProductoAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Producto producto) {
                Intent intent = new Intent(MainActivity.this, DetalleProductoActivity.class);
                intent.putExtra("producto_editar", producto);
                editarProductoLauncher.launch(intent);
            }

            @Override
            public void onItemLongClick(Producto producto) {
                // Diálogo de confirmación para eliminar un producto
                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Eliminar Producto")
                        .setMessage("¿Estás seguro de que deseas eliminar este producto?")
                        .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                            dbHelper.eliminarProducto(producto.getId());
                            actualizarListaDesdeDB();
                            Snackbar.make(findViewById(android.R.id.content), "Producto eliminado", Snackbar.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);

        // Configura el buscador en tiempo real por coincidencia de nombre
        etBuscador.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                listaProductos.clear();
                String texto = s.toString().toLowerCase();

                if (texto.isEmpty()) {
                    listaProductos.addAll(listaOriginal);
                } else {
                    for (Producto p : listaOriginal) {
                        if (p.getNombre().toLowerCase().contains(texto)) {
                            listaProductos.add(p);
                        }
                    }
                }
                adapter.actualizarLista(listaProductos);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AgregarProductoActivity.class);
            agregarProductoLauncher.launch(intent);
        });
    }

    // Refresca la lista de productos recargando los datos desde SQLite
    private void actualizarListaDesdeDB() {
        listaOriginal = dbHelper.obtenerTodosLosProductos();
        listaProductos.clear();
        listaProductos.addAll(listaOriginal);
        adapter.actualizarLista(listaProductos);
    }
}
