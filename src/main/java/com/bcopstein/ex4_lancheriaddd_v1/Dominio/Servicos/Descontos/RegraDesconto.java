package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

// Estrategia de desconto. O codigo deve existir na tabela politicas_desconto.
public interface RegraDesconto {
    String codigo();

    // Retorna o desconto em centavos sobre a soma dos itens do pedido
    double calcula(Pedido pedido);
}
