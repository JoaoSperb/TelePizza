package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

// Cada ingrediente de uma receita consome 1 porcao do estoque por unidade do produto
@Service
public class EstoqueService {
    private EstoqueRepository estoqueRepository;
    private ProdutosRepository produtosRepository;

    @Autowired
    public EstoqueService(EstoqueRepository estoqueRepository, ProdutosRepository produtosRepository) {
        this.estoqueRepository = estoqueRepository;
        this.produtosRepository = produtosRepository;
    }

    // Total de porcoes de cada ingrediente necessarias para o pedido inteiro
    public Map<Long, Integer> porcoesNecessarias(List<ItemPedido> itens) {
        Map<Long, Integer> porcoes = new HashMap<>();
        for (ItemPedido item : itens) {
            for (Ingrediente ingrediente : item.getItem().getReceita().getIngredientes()) {
                porcoes.merge(ingrediente.getId(), item.getQuantidade(), Integer::sum);
            }
        }
        return porcoes;
    }

    // Produtos do pedido que usam algum ingrediente cuja demanda total passa do estoque
    public List<Produto> itensNaoAtendidos(List<ItemPedido> itens) {
        Map<Long, Integer> estoque = estoqueRepository.quantidadesPorIngrediente();
        Set<Long> faltantes = porcoesNecessarias(itens).entrySet().stream()
            .filter(e -> e.getValue() > estoque.getOrDefault(e.getKey(), 0))
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet());
        return itens.stream()
            .map(ItemPedido::getItem)
            .filter(produto -> produto.getReceita().getIngredientes().stream()
                .anyMatch(ingrediente -> faltantes.contains(ingrediente.getId())))
            .toList();
    }

    public void baixa(List<ItemPedido> itens) {
        estoqueRepository.baixa(porcoesNecessarias(itens));
    }

    // UC8: desfaz a baixa feita na aprovacao
    public void devolve(List<ItemPedido> itens) {
        estoqueRepository.repoe(porcoesNecessarias(itens));
        produtosRepository.reativaProdutosComEstoque(estoqueRepository.quantidadesPorIngrediente());
    }

    public void repoe(long ingredienteId, int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser positiva");
        if (!estoqueRepository.quantidadesPorIngrediente().containsKey(ingredienteId))
            throw new IllegalArgumentException("Ingrediente sem item de estoque: " + ingredienteId);
        estoqueRepository.repoe(Map.of(ingredienteId, quantidade));
        produtosRepository.reativaProdutosComEstoque(estoqueRepository.quantidadesPorIngrediente());
    }
}
