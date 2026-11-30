package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.UsuarioDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.UsuarioRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

@Repository
@Transactional(readOnly = true)
public class UsuarioRepositoryJpa implements UsuarioRepository {
    private final EntityManager em;
    public UsuarioRepositoryJpa(EntityManager em) { this.em = em; }

    @Override public Usuario recuperaPorEmail(String email) {
        UsuarioDb db = em.find(UsuarioDb.class, email);
        return db == null ? null : JpaConversor.usuario(db);
    }

    @Override public List<Usuario> usuariosRegistrados() {
        return em.createQuery("SELECT u FROM UsuarioDb u", UsuarioDb.class).getResultList().stream()
            .map(JpaConversor::usuario).toList();
    }
}
