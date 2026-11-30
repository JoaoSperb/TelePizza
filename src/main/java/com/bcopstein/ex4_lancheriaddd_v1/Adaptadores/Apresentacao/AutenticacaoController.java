package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import java.security.Principal;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.EntrarSistemaUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.EntrarSistemaUC.UsuarioAutenticado;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {
    private final EntrarSistemaUC entrar;

    public AutenticacaoController(EntrarSistemaUC entrar) {
        this.entrar = entrar;
    }

    // UC12: envie email e senha no cabecalho Authorization: Basic ...
    @PostMapping("/login")
    public UsuarioAutenticado login(Principal principal) {
        return entrar.run(principal.getName());
    }
}
