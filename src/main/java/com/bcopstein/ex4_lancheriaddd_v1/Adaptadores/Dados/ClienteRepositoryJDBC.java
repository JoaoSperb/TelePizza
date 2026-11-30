package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClienteRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PerfilUsuario;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

@Component
public class ClienteRepositoryJDBC implements ClienteRepository {
    private JdbcTemplate jdbcTemplate;

    @Autowired
    public ClienteRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String SELECT_CLIENTE =
        "SELECT c.cpf, c.nome, c.celular, c.endereco, u.email, u.senha, u.perfil " +
        "FROM clientes c JOIN usuarios u ON c.usuario_email = u.email ";

    @Override
    public Cliente recuperaPorEmail(String email) {
        return recuperaUm("WHERE u.email = ?", email);
    }

    @Override
    public Cliente recuperaPorCpf(String cpf) {
        return recuperaUm("WHERE c.cpf = ?", cpf);
    }

    @Override
    public void cadastra(Cliente cliente) {
        Usuario usuario = cliente.getUsuario();

        jdbcTemplate.update(
            "INSERT INTO usuarios (email, senha, perfil) VALUES (?, ?, ?)",
            usuario.getEmail(),
            usuario.getSenha(),
            usuario.getPerfil().name()
        );

        jdbcTemplate.update(
            "INSERT INTO clientes (cpf, nome, celular, endereco, usuario_email) " +
            "VALUES (?, ?, ?, ?, ?)",
            cliente.getCpf(),
            cliente.getNome(),
            cliente.getCelular(),
            cliente.getEndereco(),
            usuario.getEmail()
        );
    }

    private Cliente recuperaUm(String filtro, String valor) {
        List<Cliente> clientes = jdbcTemplate.query(
            SELECT_CLIENTE + filtro,
            ps -> ps.setString(1, valor),
            (rs, rowNum) -> {
                Usuario usuario = new Usuario(rs.getString("email"), rs.getString("senha"),
                    PerfilUsuario.valueOf(rs.getString("perfil")));
                return new Cliente(rs.getString("cpf"), rs.getString("nome"), rs.getString("celular"),
                    rs.getString("endereco"), rs.getString("email"), usuario);
            });
        return clientes.isEmpty() ? null : clientes.getFirst();
    }
}
