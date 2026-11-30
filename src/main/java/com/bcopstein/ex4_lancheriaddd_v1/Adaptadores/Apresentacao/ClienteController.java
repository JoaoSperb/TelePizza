package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.CadastrarClienteUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.CadastraClienteRequest;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final CadastrarClienteUC cadastrar;

    public ClienteController(CadastrarClienteUC cadastrar) {
        this.cadastrar = cadastrar;
    }

    public record ClienteCadastrado(String email, String nome, String cpf) {
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody CadastraClienteRequest request) {
        try {
            cadastrar.run(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                new ClienteCadastrado(
                    request.email().trim().toLowerCase(Locale.ROOT),
                    request.nome().trim(),
                    request.cpf().trim()
                )
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException | DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Email ou CPF ja cadastrado");
        }
    }
}