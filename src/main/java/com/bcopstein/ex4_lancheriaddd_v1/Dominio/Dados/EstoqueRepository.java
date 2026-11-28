package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import java.util.Map;

public interface EstoqueRepository {
    // Quantidade em estoque de cada ingrediente (chave: id do ingrediente)
    Map<Long, Integer> quantidadesPorIngrediente();

    // Retira do estoque as porcoes indicadas (chave: id do ingrediente)
    void baixa(Map<Long, Integer> porcoesPorIngrediente);

    // Devolve ao estoque as porcoes indicadas (chave: id do ingrediente)
    void repoe(Map<Long, Integer> porcoesPorIngrediente);
}
