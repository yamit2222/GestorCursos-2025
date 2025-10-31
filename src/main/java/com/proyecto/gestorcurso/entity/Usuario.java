package com.proyecto.gestorcurso.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Entity
@Table(name = "usuario")
@Getter @Setter
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Column(unique = true)
    private String username;

    @NotBlank(message= "La contraseña sea obligatoria")
    private String password;

    @Email (message = "Correo invalido")
    @NotBlank(message = "el correo es obligatorio")
    @Column(unique = true)
    private String email;

    @ManyToMany(mappedBy = "usuarios")
    private Set<Curso> cursosInscritos;
}


