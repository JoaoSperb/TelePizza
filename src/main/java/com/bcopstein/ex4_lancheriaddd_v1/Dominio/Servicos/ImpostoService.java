package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.RegraImposto;

// Recebe a lei ja escolhida; quem le a configuracao (variavel de ambiente) e o adaptador ImpostoConfig
public class ImpostoService {
    private final RegraImposto regraCorrente;

    public ImpostoService(List<RegraImposto> regras, String leiCorrente) {
        Map<String, RegraImposto> porLei = regras.stream()
            .collect(Collectors.toMap(RegraImposto::lei, Function.identity()));
        this.regraCorrente = porLei.get(leiCorrente);
        if (this.regraCorrente == null)
            throw new IllegalArgumentException("Lei de imposto desconhecida: " + leiCorrente);
    }

    public String leiCorrente() {
        return regraCorrente.lei();
    }

    // Retorna o imposto em centavos, arredondado
    public double calculaImposto(int valorItens) {
        return Math.round(regraCorrente.calcula(valorItens));
    }
}
