package com.example.tarea_hilos_movil.Models;

public class Conductor {
    private String nombre;
    private String auto;
    private String placa;
    private String estado;
    private String numero;
    private Integer imagen;

    public Conductor(String nombre, String auto, String placa, String estado, String numero, Integer imagen) {
        this.nombre = nombre;
        this.auto = auto;
        this.placa = placa;
        this.estado = estado;
        this.numero = numero;
        this.imagen= imagen;
    }
    public void setImagen(Integer imagen) {
        this.imagen = imagen;
    }

    public Integer getImagen(){
        return imagen;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getAuto() {
        return auto;
    }

    public void setAuto(String auto) {
        this.auto = auto;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }
}
