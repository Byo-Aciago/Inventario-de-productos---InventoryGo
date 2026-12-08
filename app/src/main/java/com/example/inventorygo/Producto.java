package com.example.inventorygo;

import java.io.Serializable;

// Clase modelo para representar un producto del inventario
public class Producto implements Serializable {
    private int id;
    private String nombre;
    private String descripcion;
    private int cantidad;
    private double precioUnitario;
    private byte[] imagenBytes;
    private String qrPath;

    // Constructores de la clase modelo
    public Producto(int id, String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.imagenBytes = imagenBytes;
        this.qrPath = qrPath;
    }

    public Producto(int id, String nombre, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this(id, nombre, null, cantidad, precioUnitario, imagenBytes, qrPath);
    }

    public Producto(int id, String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(id, nombre, descripcion, cantidad, precioUnitario, imagenBytes, null);
    }

    public Producto(int id, String nombre, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(id, nombre, null, cantidad, precioUnitario, imagenBytes, null);
    }

    public Producto(String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.imagenBytes = imagenBytes;
        this.qrPath = qrPath;
    }

    public Producto(String nombre, int cantidad, double precioUnitario, byte[] imagenBytes, String qrPath) {
        this(nombre, null, cantidad, precioUnitario, imagenBytes, qrPath);
    }

    public Producto(String nombre, String descripcion, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(nombre, descripcion, cantidad, precioUnitario, imagenBytes, null);
    }

    public Producto(String nombre, int cantidad, double precioUnitario, byte[] imagenBytes) {
        this(nombre, null, cantidad, precioUnitario, imagenBytes, null);
    }

    // Métodos Getters y Setters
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

    // Calcula el valor total en inventario para este producto
    public double getTotal() {
        return cantidad * precioUnitario;
    }
}
