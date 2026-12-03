package com.example.inventorygo;

import java.io.Serializable;

public class Producto implements Serializable {
    private int id; // Identificador para SQLite
    private String nombre;
    private String descripcion; // Descripción del producto
    private int cantidad;
    private double precioUnitario;
    private byte[] imagenBytes; // Imagen en arreglo de bytes
    private String qrPath; // Ruta del archivo QR guardado en almacenamiento interno

    // Constructor completo con descripción y QR path
    public Producto(int id, String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.imagenBytes = imagenBytes;
        this.qrPath = qrPath;
    }

    // Constructor con ID y sin descripción
    public Producto(int id, String nombre, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this(id, nombre, null, cantidad, precioUnitario, imagenBytes, qrPath);
    }

    // Constructor completo sin QR path
    public Producto(int id, String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(id, nombre, descripcion, cantidad, precioUnitario, imagenBytes, null);
    }

    // Constructor con ID sin descripción ni QR path
    public Producto(int id, String nombre, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(id, nombre, null, cantidad, precioUnitario, imagenBytes, null);
    }

    // Constructor sin ID con descripción y QR path
    public Producto(String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.imagenBytes = imagenBytes;
        this.qrPath = qrPath;
    }

    // Constructor sin ID sin descripción con QR path
    public Producto(String nombre, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this(nombre, null, cantidad, precioUnitario, imagenBytes, qrPath);
    }

    // Constructor sin ID con descripción sin QR path
    public Producto(String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(nombre, descripcion, cantidad, precioUnitario, imagenBytes, null);
    }

    // Constructor sin ID, sin descripción y sin QR path
    public Producto(String nombre, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(nombre, null, cantidad, precioUnitario, imagenBytes, null);
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public byte[] getImagenBytes() { return imagenBytes; }
    public void setImagenBytes(byte[] imagenBytes) { this.imagenBytes = imagenBytes; }

    public String getQrPath() { return qrPath; }
    public void setQrPath(String qrPath) { this.qrPath = qrPath; }

    public double getTotal() {
        return cantidad * precioUnitario;
    }
}
