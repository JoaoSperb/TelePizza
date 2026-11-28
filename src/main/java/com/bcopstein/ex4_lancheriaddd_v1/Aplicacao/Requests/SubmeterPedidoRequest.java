package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests;

import java.util.List;

// enderecoEntrega e opcional: se vier vazio, usa o endereco do cadastro do cliente
public record SubmeterPedidoRequest(List<ItemRequest> itens, String enderecoEntrega) {
    public record ItemRequest(long produtoId, int quantidade) {}
}
