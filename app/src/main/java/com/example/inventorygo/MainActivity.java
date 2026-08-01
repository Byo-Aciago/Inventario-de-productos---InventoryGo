package com.example.inventorygo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Producto> listaProductos;
    private ProductoAdapter adapter;

    // Lanzador-Receptor para recibir datos de mi otro Activity
    private final ActivityResultLauncher<Intent> agregarProductoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // Verificación si en la otra pantalla se terminó exitosamente
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                    Producto nuevoProducto;

                    // Compatibilidad según la versión de Android del dispositivo
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        nuevoProducto = result.getData().getSerializableExtra("nuevo_producto", Producto.class);
                    } else {
                        @SuppressWarnings("deprecation")
                        Producto temp = (Producto) result.getData().getSerializableExtra("nuevo_producto");
                        nuevoProducto = temp;
                    }

                    if (nuevoProducto != null) {
                        listaProductos.add(nuevoProducto);
                        adapter.notifyDataSetChanged(); // Actualiza el ListView

                        // Guardado de inventario
                        guardarInventario();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // cargar los datos guardados anteriormente
        cargarInventario();


        // Configurar la lista, el botón y el adaptador
        ListView listView = findViewById(R.id.listViewProductos);
        Button btnAgregar = findViewById(R.id.btnAgregar);

        adapter = new ProductoAdapter(this, listaProductos);
        listView.setAdapter(adapter);

        // Configurar el tap largo para eliminar un producto
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            // Creamos una ventana de alerta para confirmar
            new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                    .setTitle("Eliminar Producto")
                    .setMessage("¿Estás seguro de que deseas eliminar este producto?")
                    .setPositiveButton("Sí, eliminar", (dialog, which) -> {

                        // Se elimina de la lista usando su posición
                        listaProductos.remove(position);

                        // Le avisamos al adaptador que actualice la pantalla
                        adapter.notifyDataSetChanged();

                        // Guardamos los cambios en el almacenamiento interno
                        guardarInventario();

                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

            return true; // Indica que ya terminamos con nuestro tap largo
        });


        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AgregarProductoActivity.class);
            agregarProductoLauncher.launch(intent);
        });
    }

    // Metodos de guardar y cargar

    private void guardarInventario() {
        try {
            // inventario.dat es el archivo oculto de guardado
            java.io.FileOutputStream fos = openFileOutput("inventario.dat", MODE_PRIVATE);
            java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(fos);
            oos.writeObject(listaProductos);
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
            // Se lee el archivo y se convierte de vuelta a Arraylist "Como descomprimir"
            listaProductos = (java.util.ArrayList<Producto>) ois.readObject();
            ois.close();
            fis.close();
        } catch (Exception e) {
            // iniciar lista vacía
            listaProductos = new java.util.ArrayList<>();
        }
    }
}