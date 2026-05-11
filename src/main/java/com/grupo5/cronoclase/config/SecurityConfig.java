package com.grupo5.cronoclase.config;

import com.grupo5.cronoclase.security.JwtAuthFilter;
import com.grupo5.cronoclase.security.UsuarioDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // Habilita @PreAuthorize en controllers
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private UsuarioDetailsService usuarioDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                                 "/v3/api-docs/**", "/scalar/**").permitAll()

                // ── ESTUDIANTE ────────────────────────────────────────────────
                // Solo puede VER sus propias entregas (filtrado en el service)
                .requestMatchers(HttpMethod.GET,  "/api/entrega/**").hasAnyRole("ESTUDIANTE","PROFESOR")
                // Puede crear entregas (subir archivos)
                .requestMatchers(HttpMethod.POST, "/api/entrega").hasAnyRole("ESTUDIANTE","PROFESOR")
                // Puede editar su propio perfil
                .requestMatchers(HttpMethod.PUT,  "/api/estudiante/**").hasAnyRole("ESTUDIANTE","PROFESOR")
                // No puede crear ni eliminar grupos, cursos, evaluaciones
                .requestMatchers(HttpMethod.POST, "/api/grupo/**").hasRole("PROFESOR")
                .requestMatchers(HttpMethod.DELETE,"/api/grupo/**").hasRole("PROFESOR")
                .requestMatchers(HttpMethod.POST, "/api/evaluacion/**").hasRole("PROFESOR")
                .requestMatchers(HttpMethod.DELETE,"/api/evaluacion/**").hasRole("PROFESOR")
                // Solo PROFESOR puede calificar
                .requestMatchers(HttpMethod.PUT,  "/api/entrega/*/calificar").hasRole("PROFESOR")
                .requestMatchers(HttpMethod.POST, "/api/entrega/*/calificar").hasRole("PROFESOR")
                // Matriculaciones — solo PROFESOR
                .requestMatchers(HttpMethod.POST, "/api/matricula/**").hasRole("PROFESOR")
                .requestMatchers(HttpMethod.DELETE,"/api/matricula/**").hasRole("PROFESOR")
                // Gestión de profesores — solo PROFESOR
                .requestMatchers("/api/profesor/**").hasRole("PROFESOR")
                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(usuarioDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
