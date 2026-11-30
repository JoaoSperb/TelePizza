package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.CardapioDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.CardapioRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.CabecalhoCardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Repository
@Transactional(readOnly = true)
public class CardapioRepositoryJpa implements CardapioRepository {
    private final EntityManager em;
    private final ProdutosRepository produtos;
    
    public CardapioRepositoryJpa(EntityManager em, ProdutosRepository produtos) {
        this.em = em;
        this.produtos = produtos;
    }

    @Override 
    public List<CabecalhoCardapio> cardapiosDisponiveis() {
        return em.createQuery("SELECT c FROM CardapioDb c ORDER BY c.id", CardapioDb.class)
            .getResultList().stream().map(c -> new CabecalhoCardapio(c.id, c.titulo, c.corrente)).toList();
    }

    @Override 
    public Cardapio recuperaPorId(long id) {
        CardapioDb c = em.find(CardapioDb.class, id);
        return c == null ? null : new Cardapio(new CabecalhoCardapio(c.id, c.titulo, c.corrente),
            produtos.recuperaProdutosCardapio(id));
    }

    @Override 
    public List<Produto> indicacoesDoChef() {
        Produto sugestao = produtos.recuperaProdutoPorid(2L);
        return sugestao == null ? List.of() : List.of(sugestao);
    }

    @Override 
    public Cardapio recuperaCorrente() {
        List<Long> ids = em.createQuery("SELECT c.id FROM CardapioDb c WHERE c.corrente = true", Long.class)
            .setMaxResults(1).getResultList();
        return ids.isEmpty() ? null : recuperaPorId(ids.getFirst());
    }

    @Override @Transactional 
    public void definirCorrente(long id) {
        for (CardapioDb db : em.createQuery("SELECT c FROM CardapioDb c", CardapioDb.class).getResultList())
            db.corrente = db.id == id;
    }
}
