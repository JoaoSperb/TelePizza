package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

public interface PagamentoService {
    // Retorna true se o pagamento foi aprovado
    boolean pagar(long idPedido, double valor);
}