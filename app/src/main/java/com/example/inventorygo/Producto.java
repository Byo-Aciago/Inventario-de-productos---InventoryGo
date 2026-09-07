package com.example.inventorygo;

import java.io.Serializable;

public class Producto implements Serializable {
    private int id; // Identificador para SQLite
    private String nombre;
    private int cantidad;
    private double precioUnitario;
    private byte[] imagenBytes; // Imagen en arreglo de bytes

    // Constructor completo
    public Producto(int id, String nombre, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this.id = id;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.imagenBytes = imagenBytes;
    }

    // Constructor sin ID
    public Producto(String nombre, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.imagenBytes = imagenBytes;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public byte[] getImagenBytes() { return imagenBytes; }

    public double getTotal() {
        return cantidad * precioUnitario;
    }
}