package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import org.springframework.stereotype.Component;

// Imposto unico de 10% sobre a soma dos itens (regra atual do enunciado)
@Component
public class ImpostoUnicoLei1 implements RegraImposto {
    public static final String LEI = "LEI-1-2026";

    @Override
    public String lei() {
        return LEI;
    }

    @Override
    public double calcula(int valorItens) {
        return valorItens * 0.10;
    }
}
