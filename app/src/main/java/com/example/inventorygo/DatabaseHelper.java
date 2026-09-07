package com.example.inventorygo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "InventarioDB";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_PRODUCTOS = "productos";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PRODUCTOS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT, " +
                "cantidad INTEGER, " +
                "precio REAL, " +
                "imagen BLOB)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTOS);
        onCreate(db);
    }

    //  CRUD

    // Create
    public long insertarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", producto.getNombre());
        values.put("cantidad", producto.getCantidad());
        values.put("precio", producto.getPrecioUnitario());
        values.put("imagen", producto.getImagenBytes());
        long id = db.insert(TABLE_PRODUCTOS, null, values);
        db.close();
        return id;
    }

    // Read
    public ArrayList<Producto> obtenerTodosLosProductos() {
        ArrayList<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUCTOS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                int cantidad = cursor.getInt(2);
                double precio = cursor.getDouble(3);
                byte[] imagen = cursor.getBlob(4);

                lista.add(new Producto(id, nombre, cantidad, precio, imagen));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    // Update
    public void actualizarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", producto.getNombre());
        values.put("cantidad", producto.getCantidad());
        values.put("precio", producto.getPrecioUnitario());
        values.put("imagen", producto.getImagenBytes());

        db.update(TABLE_PRODUCTOS, values, "id = ?", new String[]{String.valueOf(producto.getId())});
        db.close();
    }

    // Delete
    public void eliminarProducto(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTOS, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}