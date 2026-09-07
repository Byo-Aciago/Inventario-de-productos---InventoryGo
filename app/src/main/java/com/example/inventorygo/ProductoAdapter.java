package com.example.inventorygo;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private List<Producto> productos;
    private OnItemClickListener listener;

    // Interfaz para manejar los clics desde el MainActivity
    public interface OnItemClickListener {
        void onItemClick(Producto producto);
        void onItemLongClick(Producto producto);
    }

    public ProductoAdapter(List<Producto> productos, OnItemClickListener listener) {
        this.productos = productos;
        this.listener = listener;
    }

    public void actualizarLista(List<Producto> nuevaLista) {
        this.productos = nuevaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productos.get(position);

        holder.tvNombre.setText(producto.getNombre());
        holder.tvCantidad.setText("Cantidad: " + producto.getCantidad());
        holder.tvPrecio.setText(String.format("Q. %.2f", producto.getPrecioUnitario()));

        if (producto.getImagenBytes() != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(producto.getImagenBytes(), 0, producto.getImagenBytes().length);
            holder.ivFoto.setImageBitmap(bitmap);
        } else {
            holder.ivFoto.setImageDrawable(null); // Muestra el fondo gris
        }

        // Configurar los clics
        holder.itemView.setOnClickListener(v -> listener.onItemClick(producto));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(producto);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFoto;
        TextView tvNombre, tvCantidad, tvPrecio;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFoto = itemView.findViewById(R.id.ivFotoProducto);
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidadProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
        }
    }
}