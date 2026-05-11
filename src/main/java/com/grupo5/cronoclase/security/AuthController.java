package com.grupo5.cronoclase.security;

import com.grupo5.cronoclase.dto.LoginRequestDTO;
import com.grupo5.cronoclase.dto.LoginResponseDTO;
import com.grupo5.cronoclase.model.entity.Estudiante;
import com.grupo5.cronoclase.model.entity.Profesor;
import com.grupo5.cronoclase.repository.EstudianteRepository;
import com.grupo5.cronoclase.repository.ProfesorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Login y obtención de JWT")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ProfesorRepository profesorRepository;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Operation(summary = "Login — obtiene un token JWT")
    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody LoginRequestDTO request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.contrasena())
            );
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String rol = userDetails.getAuthorities().iterator().next().getAuthority()
                .replace("ROLE_", "");

        // Buscar datos adicionales (nombre, id) según el rol
        String nombre;
        Long userId;

        if ("PROFESOR".equals(rol)) {
            Profesor p = profesorRepository.findByEmail(request.email())
                    .orElseThrow();
            nombre = p.getNombre();
            userId = p.getId();
        } else {
            Estudiante e = estudianteRepository.findByEmail(request.email())
                    .orElseThrow();
            nombre = e.getNombre();
            userId = e.getId();
        }

        String token = jwtUtil.generarToken(userDetails, rol, userId);
        return new LoginResponseDTO(token, request.email(), rol, userId, nombre);
    }
}
