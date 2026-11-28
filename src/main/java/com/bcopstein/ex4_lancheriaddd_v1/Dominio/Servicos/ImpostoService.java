package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoUnicoLei1;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.RegraImposto;

// A lei aplicada e escolhida pela variavel de ambiente IMPOSTO_LEI (padrao: LEI-1-2026)
@Service
public class ImpostoService {
    private final RegraImposto regraCorrente;

    @Autowired
    public ImpostoService(List<RegraImposto> regras,
                          @Value("${IMPOSTO_LEI:" + ImpostoUnicoLei1.LEI + "}") String leiCorrente) {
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
