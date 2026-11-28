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

    @Override
    public Cliente recuperaPorEmail(String email) {
        String sql = "SELECT c.cpf, c.nome, c.celular, c.endereco, u.email, u.senha, u.perfil " +
                     "FROM clientes c JOIN usuarios u ON c.usuario_email = u.email " +
                     "WHERE u.email = ?";
        List<Cliente> clientes = jdbcTemplate.query(
            sql,
            ps -> ps.setString(1, email),
            (rs, rowNum) -> {
                Usuario usuario = new Usuario(rs.getString("email"), rs.getString("senha"),
                    PerfilUsuario.valueOf(rs.getString("perfil")));
                return new Cliente(rs.getString("cpf"), rs.getString("nome"), rs.getString("celular"),
                    rs.getString("endereco"), rs.getString("email"), usuario);
            });
        return clientes.isEmpty() ? null : clientes.getFirst();
    }
}
