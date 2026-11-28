package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import org.springframework.stereotype.Component;

// Imposto progressivo: 10% ate R$ 100,00 e 15% sobre o que passar disso
@Component
public class ImpostoProgressivoLei2 implements RegraImposto {
    public static final String LEI = "LEI-2-2026";
    public static final int FAIXA_CENTAVOS = 10000;

    @Override
    public String lei() {
        return LEI;
    }

    @Override
    public double calcula(int valorItens) {
        int ateFaixa = Math.min(valorItens, FAIXA_CENTAVOS);
        int acimaFaixa = Math.max(valorItens - FAIXA_CENTAVOS, 0);
        return ateFaixa * 0.10 + acimaFaixa * 0.15;
    }
}
