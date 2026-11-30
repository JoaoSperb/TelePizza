package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.CardapioDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ProdutoDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Repository
@Transactional(readOnly = true)
public class ProdutosRepositoryJpa implements ProdutosRepository {
    private final EntityManager em;
    public ProdutosRepositoryJpa(EntityManager em) { this.em = em; }

    @Override public Produto recuperaProdutoPorid(long id) {
        ProdutoDb db = em.find(ProdutoDb.class, id);
        return db == null ? null : JpaConversor.produto(db);
    }

    @Override public List<Produto> recuperaProdutosCardapio(long id) {
        CardapioDb cardapio = em.find(CardapioDb.class, id);
        return cardapio == null ? List.of() : cardapio.produtos.stream().map(JpaConversor::produto).toList();
    }

    @Override public boolean estaDisponivel(long id) {
        ProdutoDb db = em.find(ProdutoDb.class, id);
        return db != null && db.disponivel;
    }

    @Override @Transactional public void marcaIndisponivel(long id) {
        ProdutoDb db = em.find(ProdutoDb.class, id);
        if (db != null) db.disponivel = false;
    }
}
