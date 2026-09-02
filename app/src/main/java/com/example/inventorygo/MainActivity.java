package com.example.inventorygo;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private ArrayList<Producto> listaProductos;
    private ArrayList<Producto> listaOriginal;
    private ProductoAdapter adapter;

    // Lanzador para agregar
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
                        listaProductos.add(nuevoProducto);
                        listaOriginal.add(nuevoProducto);
                        adapter.notifyDataSetChanged();
                        guardarInventario();
                        Snackbar.make(findViewById(android.R.id.content), "Producto agregado exitosamente", Snackbar.LENGTH_SHORT).show();
                    }
                }
            });

    // NUEVO: Lanzador para editar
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

                    int posicion = result.getData().getIntExtra("posicion", -1);

                    if (productoActualizado != null && posicion != -1) {
                        // Buscamos el producto viejo para actualizar ambas listas
                        Producto productoViejo = listaProductos.get(posicion);
                        int posicionOriginal = listaOriginal.indexOf(productoViejo);

                        listaProductos.set(posicion, productoActualizado);
                        if (posicionOriginal != -1) {
                            listaOriginal.set(posicionOriginal, productoActualizado);
                        }

                        adapter.notifyDataSetChanged();
                        guardarInventario();
                        Snackbar.make(findViewById(android.R.id.content), "Producto actualizado correctamente", Snackbar.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cargarInventario();

        ListView listView = findViewById(R.id.listViewProductos);
        Button btnAgregar = findViewById(R.id.btnAgregar);
        EditText etBuscador = findViewById(R.id.etBuscador);

        adapter = new ProductoAdapter(this, listaProductos);
        listView.setAdapter(adapter);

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
                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // NUEVO: Clic normal para abrir los detalles y editar
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Producto productoSeleccionado = listaProductos.get(position);
            Intent intent = new Intent(MainActivity.this, DetalleProductoActivity.class);
            intent.putExtra("producto_editar", productoSeleccionado);
            intent.putExtra("posicion", position);
            editarProductoLauncher.launch(intent);
        });

        // Clic largo para eliminar
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                    .setTitle("Eliminar Producto")
                    .setMessage("¿Estás seguro de que deseas eliminar este producto?")
                    .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                        Producto productoAEliminar = listaProductos.get(position);
                        listaProductos.remove(productoAEliminar);
                        listaOriginal.remove(productoAEliminar);

                        adapter.notifyDataSetChanged();
                        guardarInventario();
                        Snackbar.make(findViewById(android.R.id.content), "Producto eliminado", Snackbar.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            return true;
        });

        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AgregarProductoActivity.class);
            agregarProductoLauncher.launch(intent);
        });
    }

    private void guardarInventario() {
        try {
            java.io.FileOutputStream fos = openFileOutput("inventario.dat", MODE_PRIVATE);
            java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(fos);
            oos.writeObject(listaOriginal);
            oos.close();
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarInventario() {
        try {
            java.io.FileInputStream fis = openFileInput("inventario.dat");
            java.io.ObjectInputStream ois = new java.io.ObjectInputStream(fis);
            listaOriginal = (java.util.ArrayList<Producto>) ois.readObject();
            ois.close();
            fis.close();
        } catch (Exception e) {
            listaOriginal = new java.util.ArrayList<>();
        }

        listaProductos = new java.util.ArrayList<>();
        listaProductos.addAll(listaOriginal);
    }
}