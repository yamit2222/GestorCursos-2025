package com.proyecto.gestorcurso.repository;
import com.proyecto.gestorcurso.entity.Curso;
import com.proyecto.gestorcurso.entity.Usuario;
import com.proyecto.gestorcurso.entity.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    List<Inscripcion> findByUsuario(Usuario usuario);
    List<Inscripcion> findByCurso(Curso curso);
    Optional<Inscripcion> findByUsuarioAndCurso(Usuario usuario, Curso curso);

    void deleteByUsuarioAndCurso(Usuario usuario, Curso curso);
//añadir esto despues   void deleteByUsuarioAndCurso(Usuario usuario, Curso curso);

}
