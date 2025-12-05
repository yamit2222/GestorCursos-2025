package com.proyecto.gestorcurso.controller;
import com.proyecto.gestorcurso.entity.Usuario;
import com.proyecto.gestorcurso.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Controller
public class AuthController {
    private final UsuarioService usuarioService;
    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String Login(){
        return "login";
    }

    @GetMapping("/registro")
    public String registroForm(Model model){
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registroSubmit(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult result){
        if(result.hasErrors()){
            return "registro";
        }
        try{
            usuarioService.registrarUsuarioSeguro(usuario);
        } catch (IllegalArgumentException ex){
            result.reject("error.usuario", ex.getMessage());
            return "registro";
        }
        return "redirect:/login?registroExitoso";

    }

    }



