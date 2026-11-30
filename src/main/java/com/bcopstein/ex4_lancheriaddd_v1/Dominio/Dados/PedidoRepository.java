package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import java.time.LocalDateTime;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.MudancaStatus;

public interface PedidoRepository {
    // Persiste o pedido e seus itens; retorna o id gerado
    long salva(Pedido pedido);

    // Retorna null se o pedido nao existir
    Pedido recuperaPorId(long id);

    // Apaga o pedido e seus itens
    void remove(long id);

    // Numero de pedidos do cliente criados a partir de uma data (usado pela
    // politica de fidelidade)
    int quantidadePedidosDesde(String cpfCliente, LocalDateTime inicio);

    // Grava status e data de pagamento de um pedido ja existente (UC9)
    default void atualizaPagamento(Pedido pedido) {
        throw new UnsupportedOperationException("atualizaPagamento nao implementado");
    }

    // Grava status, data de pagamento e data de entrega de um pedido existente
    default void atualizaStatus(Pedido pedido) {
        throw new UnsupportedOperationException("atualizaStatus nao implementado");
    }

    default List<MudancaStatus> historico(long idPedido) {
        return List.of();
    }

    // Pedidos ENTREGUE do cliente com data de entrega entre inicio e fim (UC10)
    default List<Pedido> entreguesDoCliente(String cpfCliente, LocalDateTime inicio, LocalDateTime fim) {
        throw new UnsupportedOperationException("entreguesDoCliente nao implementado");
    }
}
