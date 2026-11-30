package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ReceitaDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ReceitasRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;

@Repository
@Transactional(readOnly = true)
public class ReceitasRepositoryJpa implements ReceitasRepository {
    private final EntityManager em;
    public ReceitasRepositoryJpa(EntityManager em) { this.em = em; }
    @Override public Receita recuperaReceita(long id) {
        ReceitaDb db = em.find(ReceitaDb.class, id);
        return db == null ? null : JpaConversor.receita(db);
    }
}
