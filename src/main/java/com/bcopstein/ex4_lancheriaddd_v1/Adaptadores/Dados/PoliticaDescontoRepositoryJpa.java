package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.PoliticaDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PoliticaDescontoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;

@Repository
@Transactional(readOnly = true)
public class PoliticaDescontoRepositoryJpa implements PoliticaDescontoRepository {
    private final EntityManager em;
    public PoliticaDescontoRepositoryJpa(EntityManager em) { this.em = em; }

    @Override public List<PoliticaDesconto> todas() {
        return em.createQuery("SELECT p FROM PoliticaDb p ORDER BY p.codigo", PoliticaDb.class)
            .getResultList().stream().map(p -> new PoliticaDesconto(p.codigo, p.descricao, p.corrente)).toList();
    }

    @Override public boolean existe(String codigo) { return em.find(PoliticaDb.class, codigo) != null; }

    @Override @Transactional public void definirCorrente(String codigo) {
        for (PoliticaDb db : em.createQuery("SELECT p FROM PoliticaDb p", PoliticaDb.class).getResultList())
            db.corrente = db.codigo.equals(codigo);
    }

    @Override public String recuperaCodigoCorrente() {
        List<String> codigos = em.createQuery("SELECT p.codigo FROM PoliticaDb p WHERE p.corrente = true", String.class)
            .setMaxResults(1).getResultList();
        return codigos.isEmpty() ? null : codigos.getFirst();
    }
}
