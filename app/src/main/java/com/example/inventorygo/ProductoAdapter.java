package com.example.inventorygo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

public class ProductoAdapter extends ArrayAdapter<Producto> {

    public ProductoAdapter(Context context, List<Producto> productos) {
        super(context, 0, productos);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_producto, parent, false);
        }

        Producto producto = getItem(position);

        TextView tvNombre = convertView.findViewById(R.id.tvNombreProducto);
        TextView tvDetalles = convertView.findViewById(R.id.tvDetallesProducto);
        android.widget.ImageView ivFoto = convertView.findViewById(R.id.ivFotoProducto); // Enlazamos la imagen

        if (producto != null) {
            tvNombre.setText(producto.getNombre());
            String detalles = String.format("Q %.2f - %d unidades - Total: Q %.2f",
                    producto.getPrecioUnitario(), producto.getCantidad(), producto.getTotal());
            tvDetalles.setText(detalles);

            // Verificación si trae imagen
            if (producto.getImagenBytes() != null) {
                // Convertimos los bytes de regreso a Bitmap
                android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(
                        producto.getImagenBytes(), 0, producto.getImagenBytes().length);
                ivFoto.setImageBitmap(bitmap);
            } else {
                // Si no hay foto, se queda gris
                ivFoto.setImageDrawable(null);

            }
        }

        return convertView;
    }
}