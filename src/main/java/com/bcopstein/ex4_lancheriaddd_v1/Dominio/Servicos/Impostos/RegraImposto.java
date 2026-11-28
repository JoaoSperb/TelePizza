package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

// Estrategia de calculo de imposto. Cada regra e identificada pelo numero da lei.
public interface RegraImposto {
    String lei();

    // valorItens: soma dos itens do pedido em centavos; retorna o imposto em centavos
    double calcula(int valorItens);
}
