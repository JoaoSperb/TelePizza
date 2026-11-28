package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

// aprovado == false: itensIndisponiveis lista os produtos que nao podem ser atendidos
public record ResultadoSubmissao(Pedido pedido, boolean aprovado, List<Produto> itensIndisponiveis) {
}
