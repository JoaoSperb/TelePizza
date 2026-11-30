package com.bcopstein.ex4_lancheriaddd_v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.PedidoDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.CardapioRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClienteRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PoliticaDescontoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

import jakarta.persistence.EntityManager;

/*
 * CT01 Entidades JPA carregam as associacoes entre usuario, cliente, cardapio,
 *      produto, receita e ingredientes do schema.sql + data.sql.
 * CT02 Salvar pedido cria id gerado, itens vinculados e permite reconstruir os
 *      dados mesmo depois de limpar o contexto de persistencia.
 * CT03 Atualizar estoque grava a nova quantidade; devolucao desfaz a baixa.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:jpa_adapters_${random.uuid};DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@Transactional
class JpaAdaptersIntegrationTest {
    @Autowired EntityManager em;
    @Autowired CardapioRepository cardapios;
    @Autowired ClienteRepository clientes;
    @Autowired ProdutosRepository produtos;
    @Autowired PedidoRepository pedidos;
    @Autowired EstoqueRepository estoque;
    @Autowired PoliticaDescontoRepository politicas;

    @Test
    void ct01CarregaAssociacoes() {
        assertEquals(3, cardapios.recuperaCorrente().getProdutos().size());
        assertEquals(4, produtos.recuperaProdutoPorid(1L).getReceita().getIngredientes().size());
        assertEquals("9001", clientes.recuperaPorEmail("huguinho.pato@email.com").getCpf());
        assertEquals("SEM_DESCONTO", politicas.recuperaCodigoCorrente());
    }

    @Test
    void ct02PersisteEReconstroiPedido() {
        Pedido pedido = new Pedido(clientes.recuperaPorCpf("9001"),
            java.util.List.of(new ItemPedido(produtos.recuperaProdutoPorid(1L), 2)),
            "Rua Teste", java.time.LocalDateTime.now());
        pedido.aprova(11000, 0, 1100);
        long id = pedidos.salva(pedido);
        em.flush();
        em.clear();

        assertNotNull(em.find(PedidoDb.class, id));
        Pedido recuperado = pedidos.recuperaPorId(id);
        assertEquals(Pedido.Status.APROVADO, recuperado.getStatus());
        assertEquals(2, recuperado.getItens().getFirst().getQuantidade());
        assertEquals(12100, recuperado.getValorCobrado());
    }

    @Test
    void ct03BaixaEDevolveEstoque() {
        int original = estoque.quantidadesPorIngrediente().get(1L);
        estoque.baixa(Map.of(1L, 2));
        em.flush();
        em.clear();
        assertEquals(original - 2, estoque.quantidadesPorIngrediente().get(1L).intValue());
        estoque.repoe(Map.of(1L, 2));
        em.flush();
        em.clear();
        assertEquals(original, estoque.quantidadesPorIngrediente().get(1L).intValue());
    }
}
