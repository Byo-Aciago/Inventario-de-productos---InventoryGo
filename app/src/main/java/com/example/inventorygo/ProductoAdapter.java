package com.example.inventorygo;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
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

        // 1. Obtener el producto actual
        Producto producto = getItem(position);

        // 2. Vincular los componentes usando los IDs exactos del XML
        ImageView ivFoto = convertView.findViewById(R.id.ivFotoProducto);
        TextView tvNombre = convertView.findViewById(R.id.tvNombreProducto);
        TextView tvCantidad = convertView.findViewById(R.id.tvCantidadProducto);
        TextView tvPrecio = convertView.findViewById(R.id.tvPrecioProducto);

        // 3. Asignar los textos
        if (producto != null) {
            tvNombre.setText(producto.getNombre());
            tvCantidad.setText("Cantidad: " + producto.getCantidad());
            tvPrecio.setText(String.format("Q. %.2f", producto.getPrecioUnitario()));

            // 4. Cargar la foto o dejar el fondo gris claro
            if (producto.getImagenBytes() != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        producto.getImagenBytes(), 0, producto.getImagenBytes().length);
                ivFoto.setImageBitmap(bitmap);
            } else {
                ivFoto.setImageDrawable(null); // Muestra el fondo gris #E0E0E0
            }
        }

        return convertView;
    }
}