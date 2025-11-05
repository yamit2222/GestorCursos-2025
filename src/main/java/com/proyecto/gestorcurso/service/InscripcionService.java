package com.proyecto.gestorcurso.service;
import  com.proyecto.gestorcurso.entity.Curso;
import com.proyecto.gestorcurso.entity.Inscripcion;
import com.proyecto.gestorcurso.entity.Usuario;
import com.proyecto.gestorcurso.repository.InscripcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDateTime;
@Service
public class InscripcionService {
    private final InscripcionRepository inscripcionRepository;
    public InscripcionService(InscripcionRepository inscripcionRepository) {
        this.inscripcionRepository = inscripcionRepository;
    }

    public List<Inscripcion> listarInscripcionesPorUsuario(Usuario usuario){
        return inscripcionRepository.findByUsuario(usuario);
    }

    public List<Inscripcion> listarInscripcionesPorCurso(Curso curso){
        return inscripcionRepository.findByCurso(curso);
    }

    public long contarInscritosPorCurso(Curso curso){
        return inscripcionRepository.findByCurso(curso).size();
    }

    public boolean estaInscrito(Usuario usuario, Curso curso){
        return inscripcionRepository.findByUsuarioAndCurso(usuario, curso).isPresent();

    }

    public boolean tieneCapacidadDisponible(Curso curso) {
        long inscritos = contarInscritosPorCurso(curso);
        return inscritos < curso.getCapacidad();

    }
    @Transactional
    public Inscripcion inscribirUsuario(Usuario usuario, Curso curso) {
        if (estaInscrito(usuario, curso)) {
            throw new RuntimeException("El usuario ya está inscrito en este curso");
        }

        if(!tieneCapacidadDisponible(curso)){
            throw new RuntimeException("El curso ha alzanzado su capacidad máxima");
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setUsuario(usuario);
        inscripcion.setCurso(curso);
        inscripcion.setFechaInscripcion(LocalDateTime.now());

        return inscripcionRepository.save(inscripcion);
    }

    @Transactional
    public void removerInscripcion(Usuario usuario, Curso curso) {
        if(!estaInscrito(usuario, curso)){
            throw new RuntimeException("El usuario no esta inscrito en este curso");

        }
        inscripcionRepository.deleteByUsuarioAndCurso(usuario, curso);

    }
}
