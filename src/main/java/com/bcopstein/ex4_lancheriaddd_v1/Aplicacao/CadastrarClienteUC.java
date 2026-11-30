package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.util.Locale;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.CadastraClienteRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClienteRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.UsuarioRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

@Component
public class CadastrarClienteUC {
    private final ClienteRepository clientes;
    private final UsuarioRepository usuarios;
    private final HashSenha senhas;

    public CadastrarClienteUC(
        ClienteRepository clientes,
        UsuarioRepository usuarios,
        HashSenha senhas
    ) {
        this.clientes = clientes;
        this.usuarios = usuarios;
        this.senhas = senhas;
    }

    @Transactional
    public void run(CadastraClienteRequest request) {
        if (request == null ||
            vazio(request.email()) ||
            !request.email().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Email invalido");
        }

        if (vazio(request.senha())) {
            throw new IllegalArgumentException("Senha obrigatoria");
        }

        if (vazio(request.nome()) ||
            vazio(request.cpf()) ||
            vazio(request.celular()) ||
            vazio(request.endereco())) {
            throw new IllegalArgumentException(
                "Nome, CPF, celular e endereco sao obrigatorios"
            );
        }

        if (request.cpf().trim().length() > 15) {
            throw new IllegalArgumentException("CPF excede 15 caracteres");
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String cpf = request.cpf().trim();

        if (usuarios.recuperaPorEmail(email) != null) {
            throw new IllegalStateException("Email ja cadastrado");
        }

        if (clientes.recuperaPorCpf(cpf) != null) {
            throw new IllegalStateException("CPF ja cadastrado");
        }

        Usuario usuario = new Usuario(email, senhas.hash(request.senha()));
        Cliente cliente = new Cliente(
            cpf,
            request.nome().trim(),
            request.celular().trim(),
            request.endereco().trim(),
            email,
            usuario
        );

        clientes.cadastra(cliente);
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}