package com.grupo5.cronoclase.dto;

public record LoginResponseDTO(
    String token,
    String email,
    String rol,
    Long id,
    String nombre
) {}
