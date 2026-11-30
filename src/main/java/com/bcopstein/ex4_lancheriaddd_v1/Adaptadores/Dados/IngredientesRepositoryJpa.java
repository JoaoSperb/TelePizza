package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.IngredienteDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ReceitaDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.IngredientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;

@Repository
@Transactional(readOnly = true)
public class IngredientesRepositoryJpa implements IngredientesRepository {
    private final EntityManager em;
    public IngredientesRepositoryJpa(EntityManager em) { this.em = em; }

    @Override public List<Ingrediente> recuperaTodos() {
        return em.createQuery("SELECT i FROM IngredienteDb i", IngredienteDb.class)
            .getResultList().stream().map(JpaConversor::ingrediente).toList();
    }

    @Override public List<Ingrediente> recuperaIngredientesReceita(long id) {
        ReceitaDb receita = em.find(ReceitaDb.class, id);
        return receita == null ? List.of() : receita.ingredientes.stream().map(JpaConversor::ingrediente).toList();
    }
}
