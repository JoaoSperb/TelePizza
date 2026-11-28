package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters;

import java.util.List;

// Valores em centavos, como nos precos do cardapio. id e null quando o pedido e negado.
public record PedidoPresenter(
        Long id,
        String status,
        String enderecoEntrega,
        List<ItemPresenter> itens,
        double valor,
        double desconto,
        double impostos,
        double valorCobrado,
        List<ItemIndisponivelPresenter> itensIndisponiveis) {

    public record ItemPresenter(long produtoId, String descricao, int precoUnitario, int quantidade) {}

    public record ItemIndisponivelPresenter(long produtoId, String descricao) {}
}
