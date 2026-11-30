package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.EstoqueDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;

@Repository
@Transactional(readOnly = true)
public class EstoqueRepositoryJpa implements EstoqueRepository {
    private final EntityManager em;
    public EstoqueRepositoryJpa(EntityManager em) { this.em = em; }

    @Override public Map<Long, Integer> quantidadesPorIngrediente() {
        Map<Long, Integer> total = new HashMap<>();
        for (EstoqueDb db : em.createQuery("SELECT e FROM EstoqueDb e", EstoqueDb.class).getResultList()) {
            Long id = Hibernate.unproxy(db.ingrediente, JpaModel.IngredienteDb.class).id;
            total.merge(id, db.quantidade, Integer::sum);
        }
        return total;
    }

    @Override @Transactional public void baixa(Map<Long, Integer> porcoes) { ajusta(porcoes, -1); }
    @Override @Transactional public void repoe(Map<Long, Integer> porcoes) { ajusta(porcoes, 1); }

    private void ajusta(Map<Long, Integer> porcoes, int sinal) {
        for (Map.Entry<Long, Integer> item : porcoes.entrySet()) {
            for (EstoqueDb db : em.createQuery("SELECT e FROM EstoqueDb e WHERE e.ingrediente.id = :id", EstoqueDb.class)
                .setParameter("id", item.getKey()).getResultList()) {
                db.quantidade += sinal * item.getValue();
            }
        }
    }
}
