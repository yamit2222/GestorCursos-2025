package com.proyecto.gestorcurso.controller;

import com.proyecto.gestorcurso.entity.Curso;
import com.proyecto.gestorcurso.entity.Usuario;
import com.proyecto.gestorcurso.service.CursoService;
import com.proyecto.gestorcurso.service.InscripcionService;
import com.proyecto.gestorcurso.service.UsuarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService cursoService;
    private final UsuarioService usuarioService;
    private final InscripcionService inscripcionService;

    public CursoController(CursoService cursoService, UsuarioService usuarioService, InscripcionService inscripcionService) {
        this.cursoService = cursoService;
        this.usuarioService = usuarioService;
        this.inscripcionService = inscripcionService;
    }    @GetMapping
    public String listarCursos(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Obtener datos a través de los servicios
        Usuario usuario = usuarioService.obtenerPorUsername(userDetails.getUsername());

        // Obtener lista de IDs de cursos inscritos para comparación eficiente
        java.util.List<Long> cursosInscritosIds = inscripcionService.listarInscripcionesPorUsuario(usuario)
                .stream()
                .map(insc -> insc.getCurso().getId())
                .collect(java.util.stream.Collectors.toList());

        model.addAttribute("cursos", cursoService.listarTodosLosCursos());
        model.addAttribute("usuario", usuario);
        model.addAttribute("cursosInscritosIds", cursosInscritosIds);

        return "cursos";
    }

    @GetMapping("/nuevo")
    public String nuevoCursoForm(Model model) {
        model.addAttribute("curso", new Curso());
        return "curso_form";
    }    @PostMapping("/nuevo")
    public String crearCurso(@Valid @ModelAttribute Curso curso,
                             BindingResult result,
                             org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
                             Model model) {
        if (result.hasErrors()) {
            return "curso_form";
        }

        try {
            // La lógica de guardado está en el servicio
            cursoService.crearCurso(curso);
            redirectAttributes.addFlashAttribute("success", "Curso creado exitosamente: " + curso.getNombre());
            return "redirect:/cursos";
        } catch (Exception e) {
            model.addAttribute("error", "Error al crear el curso. Intente nuevamente.");
            return "curso_form";
        }
    }    @GetMapping("/{id}")
    public String detalleCurso(@PathVariable Long id,
                               Model model,
                               org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        // Buscar curso a través del servicio
        return cursoService.buscarPorId(id)
                .map(curso -> {
                    model.addAttribute("curso", curso);
                    model.addAttribute("inscripciones", inscripcionService.listarInscripcionesPorCurso(curso));
                    return "curso_detalle";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Curso no encontrado");
                    return "redirect:/cursos";
                });
    }    @GetMapping("/{id}/editar")
    public String editarCursoForm(@PathVariable Long id,
                                  Model model,
                                  org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            Curso curso = cursoService.obtenerPorId(id);
            model.addAttribute("curso", curso);
            return "curso_form";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Curso no encontrado");
            return "redirect:/cursos";
        }
    }    @PostMapping("/{id}/editar")
    public String actualizarCurso(@PathVariable Long id,
                                  @Valid @ModelAttribute Curso curso,
                                  BindingResult result,
                                  org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
                                  Model model) {
        if (result.hasErrors()) {
            return "curso_form";
        }

        try {
            curso.setId(id);
            cursoService.actualizarCurso(curso);
            redirectAttributes.addFlashAttribute("success", "Curso actualizado exitosamente: " + curso.getNombre());
            return "redirect:/cursos";
        } catch (Exception e) {
            model.addAttribute("error", "Error al actualizar el curso. Intente nuevamente.");
            return "curso_form";
        }
    }@PostMapping("/{id}/inscribir")
    public String inscribirUsuario(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails,
                                   org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            // Obtener entidades a través de los servicios
            Usuario usuario = usuarioService.obtenerPorUsername(userDetails.getUsername());
            Curso curso = cursoService.obtenerPorId(id);

            // La lógica de inscripción (validaciones incluidas) está en el servicio
            inscripcionService.inscribirUsuario(usuario, curso);
            redirectAttributes.addFlashAttribute("success", "Te has inscrito exitosamente en el curso: " + curso.getNombre());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/cursos";
    }

    @PostMapping("/{id}/remover")
    public String removerInscripcion(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails,
                                     org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            // Obtener entidades a través de los servicios
            Usuario usuario = usuarioService.obtenerPorUsername(userDetails.getUsername());
            Curso curso = cursoService.obtenerPorId(id);

            // La lógica de remoción está en el servicio
            inscripcionService.removerInscripcion(usuario, curso);
            redirectAttributes.addFlashAttribute("success", "Has cancelado tu inscripción del curso: " + curso.getNombre());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/cursos";
    }    @PostMapping("/{id}/eliminar")
    public String eliminarCurso(@PathVariable Long id,
                                org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            Curso curso = cursoService.obtenerPorId(id);
            String nombreCurso = curso.getNombre();
            cursoService.eliminarCurso(id);
            redirectAttributes.addFlashAttribute("success", "Curso eliminado exitosamente: " + nombreCurso);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el curso: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error inesperado al eliminar el curso");
        }
        return "redirect:/cursos";
    }
}

