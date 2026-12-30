package com.mascotas.api.model.entity;

import java.time.LocalDate;

public class Adopcion {
    private Long id;
    private Mascota mascota;
    private Usuario usuario;
    private LocalDate fechaAdopcion;

    protected Adopcion() {
    }

    public Adopcion(Long id, Mascota mascota, Usuario usuario, LocalDate fechaAdopcion) {
        this.id = id;
        this.mascota = mascota;
        this.usuario = usuario;
        this.fechaAdopcion = fechaAdopcion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Mascota getMascota() { return mascota; }
    public void setMascota(Mascota mascota) { this.mascota = mascota; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public LocalDate getFechaAdopcion() { return fechaAdopcion; }
    public void setFechaAdopcion(LocalDate fechaAdopcion) { this.fechaAdopcion = fechaAdopcion; }
}