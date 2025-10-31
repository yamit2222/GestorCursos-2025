package com.proyecto.gestorcurso.repository;
import com.proyecto.gestorcurso.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;


public interface CursoRepository extends JpaRepository<Curso, Long>{
    List<Curso> findByInstructor(String instructor);

    List<Curso> findByCapacidadGreaterThan(int capacidad);

    List<Curso> findByNombreContainingIgnoreCase(String nombre);

}
