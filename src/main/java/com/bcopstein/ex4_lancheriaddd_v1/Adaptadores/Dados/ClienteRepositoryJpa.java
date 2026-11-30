package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ClienteDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.UsuarioDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClienteRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

@Repository
@Transactional(readOnly = true)
public class ClienteRepositoryJpa implements ClienteRepository {
    private final EntityManager em;
    public ClienteRepositoryJpa(EntityManager em) { this.em = em; }

    @Override public Cliente recuperaPorEmail(String email) {
        return em.createQuery("SELECT c FROM ClienteDb c WHERE c.usuario.email = :email", ClienteDb.class)
            .setParameter("email", email).getResultStream().findFirst()
            .map(JpaConversor::cliente).orElse(null);
    }

    @Override public Cliente recuperaPorCpf(String cpf) {
        ClienteDb db = em.find(ClienteDb.class, cpf);
        return db == null ? null : JpaConversor.cliente(db);
    }

    @Override @Transactional public void cadastra(Cliente cliente) {
        Usuario usuario = cliente.getUsuario();
        UsuarioDb usuarioDb = new UsuarioDb();
        usuarioDb.email = usuario.getEmail();
        usuarioDb.senha = usuario.getSenha();
        usuarioDb.perfil = usuario.getPerfil().name();
        em.persist(usuarioDb);

        ClienteDb clienteDb = new ClienteDb();
        clienteDb.cpf = cliente.getCpf();
        clienteDb.nome = cliente.getNome();
        clienteDb.celular = cliente.getCelular();
        clienteDb.endereco = cliente.getEndereco();
        clienteDb.usuario = usuarioDb;
        em.persist(clienteDb);
    }
}
