package com.example.inventorygo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;


public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "InventarioDB";
    private static final int DATABASE_VERSION = 3;
    private static final String TABLE_PRODUCTOS = "productos";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Crea la estructura inicial de la tabla de productos
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PRODUCTOS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT, " +
                "cantidad INTEGER, " +
                "precio REAL, " +
                "imagen BLOB, " +
                "qr_path TEXT, " +
                "descripcion TEXT)";
        db.execSQL(createTable);
    }

    // Aplica las migraciones de esquema al actualizar la versión de la base de datos
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_PRODUCTOS + " ADD COLUMN qr_path TEXT");
            } catch (Exception ignored) {}
        }
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_PRODUCTOS + " ADD COLUMN descripcion TEXT");
            } catch (Exception ignored) {}
        }
    }

    // --- CRUD ---

    // Inserta un registro de nuevo producto en SQLite
    public long insertarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", producto.getNombre());
        values.put("cantidad", producto.getCantidad());
        values.put("precio", producto.getPrecioUnitario());
        values.put("imagen", producto.getImagenBytes());
        values.put("qr_path", producto.getQrPath());
        values.put("descripcion", producto.getDescripcion());
        long id = db.insert(TABLE_PRODUCTOS, null, values);
        db.close();
        return id;
    }

    // Recupera la lista completa de productos almacenados
    public ArrayList<Producto> obtenerTodosLosProductos() {
        ArrayList<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTOS, null);

        if (cursor.moveToFirst()) {
            int idxQrPath = cursor.getColumnIndex("qr_path");
            int idxDescripcion = cursor.getColumnIndex("descripcion");
            do {
                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                int cantidad = cursor.getInt(2);
                double precio = cursor.getDouble(3);
                byte[] imagen = cursor.getBlob(4);
                String qrPath = (idxQrPath != -1) ? cursor.getString(idxQrPath) : null;
                String descripcion = (idxDescripcion != -1) ? cursor.getString(idxDescripcion) : null;

                lista.add(new Producto(id, nombre, descripcion, cantidad, precio, imagen, qrPath));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    // Actualiza la información de un producto registrado
    public void actualizarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", producto.getNombre());
        values.put("cantidad", producto.getCantidad());
        values.put("precio", producto.getPrecioUnitario());
        values.put("imagen", producto.getImagenBytes());
        values.put("qr_path", producto.getQrPath());
        values.put("descripcion", producto.getDescripcion());

        db.update(TABLE_PRODUCTOS, values, "id = ?", new String[]{String.valueOf(producto.getId())});
        db.close();
    }

    // Elimina un producto por su identificador único
    public void eliminarProducto(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTOS, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
