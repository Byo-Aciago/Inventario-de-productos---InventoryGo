package com.example.inventorygo;

import java.io.Serializable;

public class Producto implements Serializable {
    private String nombre;
    private int cantidad;
    private double precioUnitario;
    private byte[] imagenBytes; // Imagen en arreglo de bytes

    // Constructor para recibir imagen
    public Producto(String nombre, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.imagenBytes = imagenBytes;
    }

    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public byte[] getImagenBytes() { return imagenBytes; }



    public double getTotal() {
        return cantidad * precioUnitario;
    }
}
