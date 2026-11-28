package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

public class PedidoNaoEncontradoException extends RuntimeException {
    public PedidoNaoEncontradoException(long idPedido) {
        super("Pedido nao encontrado: " + idPedido);
    }
}
