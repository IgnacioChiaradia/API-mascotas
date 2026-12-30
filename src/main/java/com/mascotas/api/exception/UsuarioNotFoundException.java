package com.mascotas.api.exception;

public class UsuarioNotFoundException extends RuntimeException {

  private final Long usuarioId;

  public UsuarioNotFoundException(Long usuarioId) {
    super("No se encontró el usuario solicitado");
    this.usuarioId = usuarioId;
  }

  public Long getUsuarioId() {
    return usuarioId;
  }
}
