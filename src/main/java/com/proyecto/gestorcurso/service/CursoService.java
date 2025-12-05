package com.proyecto.gestorcurso.service;

import com.proyecto.gestorcurso.entity.Curso;
import com.proyecto.gestorcurso.repository.CursoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CursoService {
    
    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }


    public List<Curso> listarTodosLosCursos() {
        return cursoRepository.findAll();
    }


    public Optional<Curso> buscarPorId(Long id) {
        return cursoRepository.findById(id);
    }


    public Curso obtenerPorId(Long id) {
        return cursoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Curso no encontrado con ID: " + id));
    }


    public Curso crearCurso(Curso curso) {
        return cursoRepository.save(curso);
    }


    public Curso actualizarCurso(Curso curso) {
        return cursoRepository.save(curso);
    }


    public void eliminarCurso(Long id) {
        cursoRepository.deleteById(id);
    }
}