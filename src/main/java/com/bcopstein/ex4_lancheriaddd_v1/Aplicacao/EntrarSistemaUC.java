package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.UsuarioService;

@Component
public class EntrarSistemaUC {
    private final UsuarioService usuarios;

    public EntrarSistemaUC(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    public record UsuarioAutenticado(String email, String perfil) {}

    public UsuarioAutenticado run(String emailAutenticado) {
        Usuario usuario = usuarios.recuperaUsuario(emailAutenticado);
        if (usuario == null)
            throw new IllegalStateException("Usuario autenticado nao encontrado");
        return new UsuarioAutenticado(usuario.getEmail(), usuario.getPerfil().name());
    }
}
