package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import java.util.List;
import java.util.Map;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

public interface ProdutosRepository {
    Produto recuperaProdutoPorid(long id);
    List<Produto> recuperaProdutosCardapio(long id);
    boolean estaDisponivel(long id);
    void marcaIndisponivel(long id);
    default void reativaProdutosComEstoque(Map<Long, Integer> quantidades) {
        throw new UnsupportedOperationException("reativacao nao implementada");
    }
}
