package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public class PedidoNaoCancelavelException extends RuntimeException {
    public PedidoNaoCancelavelException(long idPedido, Pedido.Status status) {
        super("Pedido " + idPedido + " nao pode ser cancelado no status " + status);
    }
}
