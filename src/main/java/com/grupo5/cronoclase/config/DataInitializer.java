package com.grupo5.cronoclase.config;

import com.grupo5.cronoclase.model.entity.*;
import com.grupo5.cronoclase.model.enums.*;
import com.grupo5.cronoclase.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private ProfesorRepository profesorRepository;

    @Autowired
    private EvaluacionRepository evaluacionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional // Asegura que todo se guarde antes de terminar
    public void run(String... args) throws Exception {
        
        // Si ya hay profesores, no hacemos nada para no duplicar
        if (profesorRepository.count() > 0) {
            return;
        }

        System.out.println(">>> Iniciando siembra de datos de prueba...");

        // 1. Crear Profesor
        Profesor prof = Profesor.builder()
                .nombre("Profesor de Prueba")
                .email("profesor@cronoclase.com")
                .documentoID("12345678")
                .contrasena(passwordEncoder.encode("admin123"))
                .activo(true)
                .rol(Rol.PROFESOR)
                .build();
        prof = profesorRepository.save(prof);
        System.out.println(">>> Profesor creado con ID: " + prof.getId() + " y email: " + prof.getEmail());

        // 2. Crear Curso
        Curso curso = Curso.builder()
                .nombre("Desarrollo Web con Spring Boot")
                .build();
        curso = cursoRepository.save(curso);

        // 3. Crear Grupo
        Grupo grupo = Grupo.builder()
                .nombre("Grupo 01 - Nocturno")
                .dia(DiaSemana.LUNES)
                .jornada(Jornada.NOCHE)
                .capacidad(30)
                .curso(curso)
                .profesor(prof)
                .build();
        grupo = grupoRepository.save(grupo);
        System.out.println(">>> Grupo creado con ID: " + grupo.getId());

        // 4. Crear Evaluación
        Evaluacion ev = Evaluacion.builder()
                .titulo("Proyecto Final - Backend")
                .tipo(TipoEvaluacion.PROYECTO)
                .porcentaje(40.0)
                .fechaEntrega(LocalDate.now().plusDays(7))
                .grupo(grupo)
                .build();
        evaluacionRepository.save(ev);

        System.out.println(">>> ¡Datos de prueba sembrados exitosamente!");
    }
}
