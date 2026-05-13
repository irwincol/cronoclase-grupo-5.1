package com.grupo5.cronoclase.repository;

import com.grupo5.cronoclase.model.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository




public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long>{

    List<Evaluacion> findByGrupoId(Long grupoId);
    List<Evaluacion> findByGrupoNombre(String grupoNombre);

    @org.springframework.data.jpa.repository.Query("SELECT SUM(e.porcentaje) FROM Evaluacion e WHERE e.grupo.id = :grupoId")
    Double sumPorcentajeByGrupoId(Long grupoId);

    @org.springframework.data.jpa.repository.Query("SELECT e FROM Evaluacion e WHERE e.grupo.profesor.id = :profesorId")
    List<Evaluacion> findByProfesorId(Long profesorId);

    @org.springframework.data.jpa.repository.Query("SELECT e FROM Evaluacion e WHERE e.grupo.id IN (SELECT m.grupo.id FROM Matricula m WHERE m.estudiante.id = :estudianteId)")
    List<Evaluacion> findByEstudianteId(Long estudianteId);
}
