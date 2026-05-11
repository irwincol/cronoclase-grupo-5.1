package com.grupo5.cronoclase.security;

import com.grupo5.cronoclase.model.entity.Estudiante;
import com.grupo5.cronoclase.model.entity.Profesor;
import com.grupo5.cronoclase.repository.EstudianteRepository;
import com.grupo5.cronoclase.repository.ProfesorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Busca usuarios (Profesores o Estudiantes) por email para que Spring Security
 * pueda autenticarlos. El email es único en ambas tablas.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    @Autowired
    private ProfesorRepository profesorRepository;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Buscar primero entre profesores
        Optional<Profesor> profesor = profesorRepository.findByEmail(email);
        if (profesor.isPresent()) {
            Profesor p = profesor.get();
            return User.builder()
                    .username(p.getEmail())
                    .password(p.getContrasena())
                    .authorities(List.of(new SimpleGrantedAuthority("ROLE_PROFESOR")))
                    .build();
        }

        // Luego entre estudiantes
        Optional<Estudiante> estudiante = estudianteRepository.findByEmail(email);
        if (estudiante.isPresent()) {
            Estudiante e = estudiante.get();
            return User.builder()
                    .username(e.getEmail())
                    .password(e.getContrasena())
                    .authorities(List.of(new SimpleGrantedAuthority("ROLE_ESTUDIANTE")))
                    .build();
        }

        throw new UsernameNotFoundException("Usuario no encontrado con email: " + email);
    }
}
