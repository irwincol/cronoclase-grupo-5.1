package com.grupo5.cronoclase.dto;

public record EstudianteCreateDTO(
    String nombre,
    String email,
    String documentoID,
    String contrasena
) {}
