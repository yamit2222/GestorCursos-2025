package com.proyecto.gestorcurso.controller;
import com.proyecto.gestorcurso.entity.Curso;
import com.proyecto.gestorcurso.entity.Usuario;
import com.proyecto.gestorcurso.service.CursoService;
import com.proyecto.gestorcurso.service.InscripcionService;
import com.proyecto.gestorcurso.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CursoController {
    private final CursoService cursoService;
    private final InscripcionService inscripcionService;
    private final UsuarioService usuarioService;
    public CursoController(CursoService cursoService, InscripcionService inscripcionService, UsuarioService usuarioService) {
        this.cursoService = cursoService;
        this.inscripcionService = inscripcionService;
        this.usuarioService = usuarioService;
    }
    @GetMapping({"/cursos", "/"})
    public String listarCursos(Model model){
        List<Curso> cursos= cursoService.listarTodosLosCursos();
        Map<Long, Long> inscritosPorCurso = new HashMap<>();

        for (Curso curso: cursos){
            long cantidadInscritos = inscripcionService.contarInscritosPorCurso(curso);
            inscritosPorCurso.put(curso.getId(), cantidadInscritos);
        }
        model.addAttribute("cursos", cursos);
        model.addAttribute("inscritosPorCurso", inscritosPorCurso);
        return "cursos";
    }

    @GetMapping("/cursos/nuevo")
    public String nuevoCursoForm(Model model){
        model.addAttribute("curso", new Curso());
        return "curso_form";
    }
    @PostMapping("/cursos")
    public String crearCurso(@Valid @ModelAttribute("curso") Curso curso, BindingResult result){
        if(result.hasErrors()){
            return "curso_form";
        }
        cursoService.crearCurso(curso);
        return "redirect:/cursos";
    }

    @GetMapping("/cursos/{id}")
    public String verCurso(@PathVariable long id, Model model){
        Curso curso = cursoService.obtenerPorId(id);
        model.addAttribute("curso", curso);
        model.addAttribute("inscripciones", inscripcionService.listarInscripcionesPorCurso(curso));
        return "curso_detalle";
    }
    @GetMapping("/cursos/{id}/editar")
    public String editarCurso(@PathVariable long id, Model model){
        model.addAttribute("curso", cursoService.obtenerPorId(id));
        return "curso_form";
    }

    @PostMapping("/cursos/{id}")
    public String actualizarCurso(@PathVariable Long id, @Valid @ModelAttribute("curso") Curso curso, BindingResult result){
        if(result.hasErrors()){
            return "curso_form";
        }
        curso.setId(id);
        cursoService.actualizarCurso(curso);
        return "redirect:/cursos";
    }

    @PostMapping("/cursos/{id}/eliminar")
    public String eliminarCurso(@PathVariable long id, RedirectAttributes redirectAttributes){
        try{
            cursoService.eliminarCurso(id);
            redirectAttributes.addFlashAttribute("mensaje", "Curso eliminado");

        }catch(Exception e){
            redirectAttributes.addFlashAttribute("error", "Error al eliminar Curso: " + e.getMessage());
        }
        return "redirect:/cursos";
    }

    @PostMapping("/cursos/{id}/inscribirse")
    public String inscribirEnCurso(@PathVariable long id, Authentication auth, RedirectAttributes redirectAttributes){
        try{
            System.out.println("Intentando inscribir usuario: " + auth.getName());
            Usuario usuario = usuarioService.obtenerPorUsername(auth.getName());
            System.out.println("Usuario encontrado: " + usuario.getId() + " - " + usuario.getUsername());

            Curso curso = cursoService.obtenerPorId(id);
            System.out.println("Curso encontrado: " + curso.getId() + "-" + curso.getNombre());

            inscripcionService.inscribirUsuario(usuario, curso);
            redirectAttributes.addFlashAttribute("mensaje", "Te has inscrito exitosamente en el curso");
        } catch(RuntimeException e){
            System.out.println("Error al inscribir usuario: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }catch (Exception e){
            System.out.println("Error inesperado: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "error inesperado: " +e.getMessage());
        }
        return "redirect:/cursos";
    }





}

